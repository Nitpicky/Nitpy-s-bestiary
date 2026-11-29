package com.nitpicky.bestiary.client.carrat;

import com.nitpicky.bestiary.Bestiary;
import com.nitpicky.bestiary.client.CreatureRenderer;
import com.nitpicky.bestiary.entity.carrat.Carrat;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class CarratRenderer extends CreatureRenderer<Carrat, CarratModel> {
    private static final ResourceLocation TEXTURE = Bestiary.id("textures/entity/carrat.png");

    public CarratRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new CarratModel(ctx.bakeLayer(CarratModel.LAYER)), 0.3f);
    }

    @Override
    public ResourceLocation getTextureLocation(Carrat entity) {
        return TEXTURE;
    }

    @Override
    protected boolean hidden(Carrat e) {
        int a = e.getAction();
        return a == Carrat.DRILL_TRAVEL || a == Carrat.DRILL_RUMBLE;
    }

    @Override
    protected float shadowFor(Carrat e) {
        int a = e.getAction();
        return a == Carrat.BURIED || a == Carrat.DRILL_BORE || a == Carrat.DRILL_STUCK ? 0f : 0.3f;
    }
}
