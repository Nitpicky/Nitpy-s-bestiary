package com.nitpicky.bestiary.registry;

import com.nitpicky.bestiary.Bestiary;
import com.nitpicky.bestiary.entity.carrat.Carrat;
import com.nitpicky.bestiary.entity.carrat.DirtClod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, Bestiary.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<Carrat>> CARRAT = ENTITIES.register("carrat",
            () -> EntityType.Builder.of(Carrat::new, MobCategory.CREATURE).sized(0.6f, 0.5f).clientTrackingRange(10).build("carrat"));

    public static final DeferredHolder<EntityType<?>, EntityType<DirtClod>> DIRT_CLOD = ENTITIES.register("dirt_clod",
            () -> EntityType.Builder.<DirtClod>of(DirtClod::new, MobCategory.MISC).sized(0.25f, 0.25f)
                    .clientTrackingRange(4).updateInterval(10).build("dirt_clod"));

    private ModEntities() {}
}
