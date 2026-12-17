package com.uniquearms;

import net.minecraft.advancements.Advancement;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = UniqueArms.MODID)
public class SpawnerBreakHandler {
    private static final String KEY = "uniquearms_spawners_broken";
    private static final int GOAL = 100;
    private static final ResourceLocation ADVANCEMENT = new ResourceLocation(UniqueArms.MODID, "spawnbreaker");

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;
        if (!event.getState().is(Blocks.SPAWNER)) return;

        // Счётчик хранится в данных игрока и переживает смерть.
        CompoundTag root = player.getPersistentData();
        CompoundTag persisted = root.getCompound(Player.PERSISTED_NBT_TAG);
        int count = persisted.getInt(KEY) + 1;
        persisted.putInt(KEY, count);
        root.put(Player.PERSISTED_NBT_TAG, persisted);

        if (count == GOAL) {
            Advancement adv = player.server.getAdvancements().getAdvancement(ADVANCEMENT);
            if (adv != null) {
                player.getAdvancements().award(adv, "destroy_100_spawners");
            }
        }
    }
}
