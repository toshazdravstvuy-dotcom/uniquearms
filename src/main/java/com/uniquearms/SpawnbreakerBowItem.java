package com.uniquearms;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.ForgeEventFactory;

public class SpawnbreakerBowItem extends BowItem {
    /** Сколько очков опыта тратится на выстрел, если в инвентаре нет стрел. */
    public static final int XP_COST = 5;
    /** Прибавка к урону (при полном натяжении): случайно от 5 до 7. */
    public static final double BONUS_MIN = 5.0;
    public static final double BONUS_MAX = 7.0;

    public SpawnbreakerBowItem(Properties properties) {
        super(properties); // без maxDamage => прочности нет, лук не ломается
    }

    // ---- Нельзя зачаровать ----
    @Override public boolean isEnchantable(ItemStack stack) { return false; }
    @Override public int getEnchantmentValue() { return 0; }
    @Override public boolean isBookEnchantable(ItemStack stack, ItemStack book) { return false; }
    @Override public boolean canApplyAtEnchantingTable(ItemStack stack, Enchantment enchantment) { return false; }

    // ---- Натягивание ----
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack bow = player.getItemInHand(hand);
        boolean hasAmmo = !player.getProjectile(bow).isEmpty();
        boolean canShoot = hasAmmo || player.getAbilities().instabuild || player.totalExperience >= XP_COST;

        InteractionResultHolder<ItemStack> event = ForgeEventFactory.onArrowNock(bow, level, player, hand, canShoot);
        if (event != null) return event;

        if (!canShoot) return InteractionResultHolder.fail(bow);
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(bow);
    }

    // ---- Выстрел ----
    @Override
    public void releaseUsing(ItemStack bow, Level level, LivingEntity entity, int timeLeft) {
        if (!(entity instanceof Player player)) return;

        boolean creative = player.getAbilities().instabuild;
        ItemStack ammo = player.getProjectile(bow);
        boolean payWithXp = ammo.isEmpty() && !creative;

        if (payWithXp && player.totalExperience < XP_COST) return;

        int charge = this.getUseDuration(bow) - timeLeft;
        charge = ForgeEventFactory.onArrowLoose(bow, level, player, charge, true);
        if (charge < 0) return;

        float power = getPowerForTime(charge);
        if (power < 0.1F) return;

        if (!level.isClientSide) {
            ArrowItem arrowItem = ammo.getItem() instanceof ArrowItem a ? a : (ArrowItem) Items.ARROW;
            ItemStack arrowStack = ammo.isEmpty() ? new ItemStack(Items.ARROW) : ammo;
            AbstractArrow arrow = arrowItem.createArrow(level, arrowStack, player);
            arrow = customArrow(arrow);
            arrow.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, power * 3.0F, 1.0F);
            if (power == 1.0F) arrow.setCritArrow(true);

            // Урон стрелы = скорость * baseDamage. При полном натяжении скорость ≈ 3,
            // поэтому делим бонус на 3, чтобы получить +5..+7 урона.
            double bonus = BONUS_MIN + level.random.nextDouble() * (BONUS_MAX - BONUS_MIN);
            arrow.setBaseDamage(arrow.getBaseDamage() + bonus / 3.0);

            if (payWithXp) {
                arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
                player.giveExperiencePoints(-XP_COST);
            } else if (creative) {
                arrow.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
            }
            level.addFreshEntity(arrow);
        }

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 1.0F,
                1.0F / (level.getRandom().nextFloat() * 0.4F + 1.2F) + power * 0.5F);

        if (!payWithXp && !creative && !ammo.isEmpty()) {
            ammo.shrink(1);
            if (ammo.isEmpty()) player.getInventory().removeItem(ammo);
        }
        player.awardStat(Stats.ITEM_USED.get(this));
    }
}
