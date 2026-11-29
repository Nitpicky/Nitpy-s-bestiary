package com.nitpicky.bestiary.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nitpicky.bestiary.entity.BestiaryCreature;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.Mth;

/**
 * Shared hit-reaction language for every bestiary creature:
 *  - hitstop: the model's animation clock freezes for a few ticks and the model shakes (see BestiaryCreature#animAge)
 *  - a white flash instead of vanilla's red tint
 *  - a pulsing pale glow while Broken
 * Subclasses can hide the model (e.g. underground) and change the shadow.
 */
public abstract class CreatureRenderer<T extends BestiaryCreature, M extends EntityModel<T>> extends MobRenderer<T, M> {
    private final float baseShadow;

    protected CreatureRenderer(EntityRendererProvider.Context ctx, M model, float shadow) {
        super(ctx, model, shadow);
        this.baseShadow = shadow;
    }

    /** True to skip drawing the model this frame. */
    protected boolean hidden(T entity) { return false; }

    protected float shadowFor(T entity) { return baseShadow; }

    @Override
    public void render(T entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        if (hidden(entity)) return;
        this.shadowRadius = shadowFor(entity);
        int hurt = entity.hurtTime;
        entity.renderHurtTime = hurt;
        entity.hurtTime = 0; // no red tint: our flash is white (see getWhiteOverlayProgress)
        try {
            super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
        } finally {
            entity.hurtTime = hurt;
        }
    }

    @Override
    protected float getWhiteOverlayProgress(T entity, float partialTicks) {
        if (entity.clientHitstop > 0) return 0.85f;
        if (entity.isBroken()) return 0.2f + 0.12f * Mth.sin((entity.tickCount + partialTicks) * 0.8f);
        return 0f;
    }
}
