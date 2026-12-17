package com.uniquearms;

import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, UniqueArms.MODID);

    public static final RegistryObject<Item> SPAWNBREAKER_BOW = ITEMS.register("spawnbreaker_bow",
            () -> new SpawnbreakerBowItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> WITHERING_BLADE = ITEMS.register("withering_blade",
            () -> new WitheringBladeItem(new Item.Properties().fireResistant()));
}
