package com.nitpicky.bestiary;

import com.mojang.logging.LogUtils;
import com.nitpicky.bestiary.combat.AttackTokens;
import com.nitpicky.bestiary.entity.carrat.Carrat;
import com.nitpicky.bestiary.registry.ModEntities;
import com.nitpicky.bestiary.registry.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import org.slf4j.Logger;

/**
 * Nitpy's Bestiary: creatures that fight with telegraphed attack patterns instead of contact damage.
 *
 * Shared framework (reuse it for every new creature):
 *  - entity/BestiaryCreature: base class (body type, weapon-property damage, Break, synced action for animations)
 *  - combat/*: phased attacks, weighted attack choice, attack tokens (turn system), the combat goal
 *  - api/*: weapon properties (Slash / Stab / Strike), body types, hit levels
 *  - client/CreatureRenderer: shared hit reaction (hitstop + white flash, no red tint) and Break glow
 */
@Mod(Bestiary.MODID)
public class Bestiary {
    public static final String MODID = "bestiary";
    public static final Logger LOGGER = LogUtils.getLogger();

    public Bestiary(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, BestiaryConfig.SPEC);
        ModEntities.ENTITIES.register(modBus);
        ModItems.ITEMS.register(modBus);

        modBus.addListener((EntityAttributeCreationEvent e) -> e.put(ModEntities.CARRAT.get(), Carrat.createAttributes().build()));
        modBus.addListener((RegisterSpawnPlacementsEvent e) -> e.register(ModEntities.CARRAT.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Carrat::checkCarratSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE));
        modBus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey() == CreativeModeTabs.SPAWN_EGGS) e.accept(ModItems.CARRAT_SPAWN_EGG.get());
        });
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> AttackTokens.clear());
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
