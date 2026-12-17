package com.uniquearms;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;

public class WitheringBladeItem extends SwordItem {
    // Незеритовый меч: 3 + 4 (тир) + 1 (рука) = 8 урона.
    // Здесь 9 + 4 + 1 = 14 урона (на 6 больше). Скорость атаки как у незеритового меча.
    private static final int DAMAGE_MODIFIER = 9;
    private static final int WITHER_TICKS = 100; // 5 секунд
    private static final int WITHER_LEVEL = 0;   // 0 = Иссушение I

    public WitheringBladeItem(Properties properties) {
        super(Tiers.NETHERITE, DAMAGE_MODIFIER, -2.4F, properties);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        boolean result = super.hurtEnemy(stack, target, attacker);
        target.addEffect(new MobEffectInstance(MobEffects.WITHER, WITHER_TICKS, WITHER_LEVEL), attacker);
        return result;
    }
}
