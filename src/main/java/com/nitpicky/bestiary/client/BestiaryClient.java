package com.nitpicky.bestiary.client;

import com.nitpicky.bestiary.Bestiary;
import com.nitpicky.bestiary.client.carrat.CarratModel;
import com.nitpicky.bestiary.client.carrat.CarratRenderer;
import com.nitpicky.bestiary.registry.ModEntities;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = Bestiary.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class BestiaryClient {
    private BestiaryClient() {}

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(CarratModel.LAYER, CarratModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.CARRAT.get(), CarratRenderer::new);
        event.registerEntityRenderer(ModEntities.DIRT_CLOD.get(), ThrownItemRenderer::new);
    }
}
