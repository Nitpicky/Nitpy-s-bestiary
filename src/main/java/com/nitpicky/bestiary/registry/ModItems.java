package com.nitpicky.bestiary.registry;

import com.nitpicky.bestiary.Bestiary;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Bestiary.MODID);

    public static final DeferredItem<DeferredSpawnEggItem> CARRAT_SPAWN_EGG = ITEMS.register("carrat_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.CARRAT, 0xE07B24, 0x3F8F3A, new Item.Properties()));

    private ModItems() {}
}
