package com.uniquearms;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Iterator;

/** Лук не выпадает при смерти: забираем его из дропа и возвращаем при возрождении. */
@Mod.EventBusSubscriber(modid = UniqueArms.MODID)
public class KeepBowHandler {
    private static final String KEY = "uniquearms_saved_bows";

    @SubscribeEvent
    public static void onDrops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        ListTag saved = new ListTag();
        Iterator<ItemEntity> it = event.getDrops().iterator();
        while (it.hasNext()) {
            ItemStack stack = it.next().getItem();
            if (stack.is(ModItems.SPAWNBREAKER_BOW.get())) {
                saved.add(stack.save(new CompoundTag()));
                it.remove();
            }
        }
        if (saved.isEmpty()) return;

        CompoundTag root = player.getPersistentData();
        CompoundTag persisted = root.getCompound(Player.PERSISTED_NBT_TAG);
        ListTag all = persisted.getList(KEY, Tag.TAG_COMPOUND);
        all.addAll(saved);
        persisted.put(KEY, all);
        root.put(Player.PERSISTED_NBT_TAG, persisted);
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        if (!event.isWasDeath()) return;
        Player oldPlayer = event.getOriginal();
        Player newPlayer = event.getEntity();

        CompoundTag oldPersisted = oldPlayer.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        CompoundTag persisted = oldPersisted.copy();
        newPlayer.getPersistentData().put(Player.PERSISTED_NBT_TAG, persisted);

        ListTag saved = persisted.getList(KEY, Tag.TAG_COMPOUND);
        for (int i = 0; i < saved.size(); i++) {
            ItemStack stack = ItemStack.of(saved.getCompound(i));
            if (!stack.isEmpty() && !newPlayer.getInventory().add(stack)) {
                newPlayer.drop(stack, false);
            }
        }
        persisted.remove(KEY);
    }
}
