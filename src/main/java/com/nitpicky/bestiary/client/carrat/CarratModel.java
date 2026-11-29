package com.nitpicky.bestiary.client.carrat;

import static com.nitpicky.bestiary.client.Anim.*;

import com.nitpicky.bestiary.Bestiary;
import com.nitpicky.bestiary.client.CreaturePose;
import com.nitpicky.bestiary.entity.carrat.Carrat;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Nitpipi's Carrat Blockbench model (blockbench/Carrat.bbmodel), with the poses from the preview page.
 * "root" pitches/lifts the whole body around its middle; "spin" rolls it around its long axis (the drill).
 */
public class CarratModel extends HierarchicalModel<Carrat> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Bestiary.id("carrat"), "main");

    private final ModelPart root, spin, head, ear1, ear2, tail, fl1, fl2, bl1, bl2;
    private final ModelPart modelRoot;

    public CarratModel(ModelPart modelRoot) {
        this.modelRoot = modelRoot;
        this.root = modelRoot.getChild("root");
        this.spin = root.getChild("spin");
        ModelPart body = spin.getChild("body");
        this.head = body.getChild("head");
        this.ear1 = head.getChild("ear1");
        this.ear2 = head.getChild("ear2");
        this.tail = body.getChild("tail");
        this.fl1 = spin.getChild("fl1");
        this.fl2 = spin.getChild("fl2");
        this.bl1 = spin.getChild("bl1");
        this.bl2 = spin.getChild("bl2");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 20.0F, -2.0F));
        PartDefinition spin = root.addOrReplaceChild("spin", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition body = spin.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.5F, -3.0F, -1.0F, 5.0F, 5.0F, 6.0F)
                .texOffs(22, 0).addBox(-2.0F, -2.25F, -5.5F, 4.0F, 4.0F, 5.0F), PartPose.offset(0.0F, 0.0F, 2.0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(22, 9).addBox(-2.0F, -1.5F, -3.0F, 4.0F, 3.0F, 3.0F)
                .texOffs(8, 27).addBox(-1.0F, -0.75F, -4.5F, 2.0F, 2.0F, 2.0F)
                .texOffs(23, 3).addBox(1.25F, -1.0F, -2.5F, 1.0F, 1.0F, 1.0F)
                .texOffs(16, 4).addBox(-2.25F, -1.0F, -2.5F, 1.0F, 1.0F, 1.0F)
                .texOffs(29, 15).addBox(1.0F, -1.5F, -4.0F, 2.0F, 3.0F, 0.0F)
                .texOffs(28, 27).addBox(-3.0F, -1.5F, -4.0F, 2.0F, 3.0F, 0.0F)
                .texOffs(0, 4).addBox(-0.5F, -0.5F, -5.0F, 1.0F, 1.0F, 1.0F), PartPose.offset(0.0F, 0.0F, -5.5F));
        PartDefinition ear1 = head.addOrReplaceChild("ear1", CubeListBuilder.create(), PartPose.offset(1.5F, -0.75F, -0.5F));
        ear1.addOrReplaceChild("ear_1", CubeListBuilder.create().texOffs(14, 27).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 2.0F, 0.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 1.0F, -0.1393F, -0.4149F, 0.3348F));
        PartDefinition ear2 = head.addOrReplaceChild("ear2", CubeListBuilder.create(), PartPose.offset(-1.5F, -0.75F, -0.5F));
        ear2.addOrReplaceChild("ear_2", CubeListBuilder.create().texOffs(5, 27).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 2.0F, 0.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 1.0F, -0.1347F, 0.3213F, -0.4607F));
        PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create(), PartPose.offset(0.0F, -0.5F, 5.0F));
        tail.addOrReplaceChild("tail_1", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, -4.0F, -5.5F, 0.0F, 8.0F, 11.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 5.5F, -0.0F, -0.0F, 0.7854F));
        tail.addOrReplaceChild("tail_2", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, -4.0F, -5.5F, 0.0F, 8.0F, 11.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 5.5F, -0.0F, -0.0F, -0.7854F));
        PartDefinition bl1 = spin.addOrReplaceChild("bl1", CubeListBuilder.create()
                .texOffs(22, 21).addBox(-1.0F, -0.5F, -1.5F, 2.0F, 3.0F, 3.0F)
                .texOffs(16, 0).addBox(-0.5F, 2.5F, -3.0F, 1.0F, 1.0F, 3.0F), PartPose.offset(2.5F, 0.5F, 6.0F));
        PartDefinition bl2 = spin.addOrReplaceChild("bl2", CubeListBuilder.create()
                .texOffs(22, 15).addBox(-1.0F, -0.5F, -1.5F, 2.0F, 3.0F, 3.0F)
                .texOffs(0, 27).addBox(-0.5F, 2.5F, -3.0F, 1.0F, 1.0F, 3.0F), PartPose.offset(-2.5F, 0.5F, 6.0F));
        PartDefinition fl1 = spin.addOrReplaceChild("fl1", CubeListBuilder.create()
                .texOffs(16, 27).addBox(-0.5F, -0.5F, -1.0F, 1.0F, 2.0F, 2.0F)
                .texOffs(22, 27).addBox(-0.5F, 1.5F, -2.0F, 1.0F, 1.0F, 2.0F), PartPose.offset(2.5F, 1.5F, -1.25F));
        PartDefinition fl2 = spin.addOrReplaceChild("fl2", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-0.5F, -0.5F, -1.0F, 1.0F, 2.0F, 2.0F)
                .texOffs(21, 0).addBox(-0.5F, 1.5F, -2.0F, 1.0F, 1.0F, 2.0F), PartPose.offset(-2.5F, 1.5F, -1.25F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public ModelPart root() {
        return modelRoot;
    }

    @Override
    public void setupAnim(Carrat e, float limbSwing, float limbAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        modelRoot.getAllParts().forEach(ModelPart::resetPose);
        float age = e.animAge(ageInTicks);
        float t = e.actionSeconds(age);
        float sec = age / 20f;
        float ph = (e.getId() % 17) * 0.7f;
        CreaturePose p = new CreaturePose();
        float bury = -e.buryPitchDeg() * DEG;

        switch (e.getAction()) {
            case Carrat.BURIED -> buried(p, e, sec, ph, bury);
            case Carrat.UNBURROW -> unburrow(p, e, t, bury);
            case Carrat.DIG -> dig(p, t, bury);
            case Carrat.WATCH -> {
                boolean sniff = sin(sec * 1.3f + ph) > 0.3f;
                p.lift = -0.7f; p.squash = 0.9f; p.stretch = 0.96f; p.ear = 0.1f; p.tailPitch = 0.05f;
                p.headPitch = 0.1f + (sniff ? sin(sec * 26f) * 0.05f : 0f);
                p.tailYaw = sin(sec * 2f + ph) * 0.15f;
            }
            case Carrat.POUNCE_WINDUP -> {
                float k = clamp01(t / 0.6f);
                p.lift = -1f; p.pitch = -0.12f; p.squash = lerp(1f, 0.78f, ease(k * 2f));
                p.yaw = sin(t * lerp(14f, 34f, k)) * 0.22f * ease(k * 1.5f); p.roll = p.yaw * 0.5f;
                p.ear = 0.4f; p.tailPitch = -0.5f; p.headPitch = -0.1f;
                p.legs[0] = -0.5f; p.legs[1] = -0.5f; p.legs[2] = 0.6f; p.legs[3] = 0.6f;
            }
            case Carrat.POUNCE_LEAP -> {
                float k = clamp01(t / 0.45f);
                p.pitch = lerp(0.55f, -0.45f, k); p.squash = 1.12f; p.stretch = 1.15f; p.ear = 0.42f;
                p.legs[0] = -1.2f; p.legs[1] = -1.2f; p.legs[2] = 1.2f; p.legs[3] = 1.2f;
            }
            case Carrat.POUNCE_RECOVER -> {
                float k = clamp01(t / 0.7f);
                p.pitch = lerp(-0.5f, 0f, ease(k)); p.lift = -0.5f; p.roll = sin(t * 13f) * 0.16f * (1 - k);
                p.headYaw = sin(t * 9f) * 0.3f * (1 - k); p.ear = -0.2f; p.squash = lerp(0.75f, 1f, ease(k));
            }
            case Carrat.KICK_WINDUP -> {
                float s = sin(t * 30f);
                p.pitch = -0.35f; p.lift = 0.5f; p.legs[2] = s * 1.2f; p.legs[3] = -s * 1.2f;
                p.tailPitch = -0.6f; p.ear = 0.4f; p.headPitch = 0.3f;
            }
            case Carrat.KICK_FIRE -> {
                p.pitch = -0.45f; p.legs[0] = -0.3f; p.legs[1] = -0.3f; p.legs[2] = 1.4f; p.legs[3] = 1.4f; p.tailPitch = -0.8f;
            }
            case Carrat.KICK_RECOVER -> { p.pitch = lerp(-0.4f, 0f, ease(t / 0.5f)); p.ear = 0.3f; }
            case Carrat.DRILL_WINDUP -> {
                float k = clamp01(t / 0.9f), q = ease((k - 0.35f) / 0.65f);
                p.tailSpin = 0f;
                p.roll = q * q * q * 10f;
                p.pitch = k < 0.35f ? lerp(0f, 25f * DEG, ease(k / 0.35f)) : lerp(25f * DEG, -90f * DEG, q);
                p.lift = lerp(0f, 4.5f, q); p.ear = 0.3f;
                p.legs[0] = -0.6f; p.legs[1] = -0.6f; p.legs[2] = 0.9f; p.legs[3] = 0.9f;
            }
            case Carrat.DRILL_BORE -> {
                float k = clamp01(t / 0.75f);
                p.roll = 10f + t * 48f; p.pitch = -90f * DEG; p.lift = lerp(4.5f, -23f, ease(k)); p.ear = 0.3f;
                for (int i = 0; i < 4; i++) p.legs[i] = (i < 2 ? -1.1f : 1.2f) + sin(t * 40f + i) * 0.2f;
            }
            case Carrat.DRILL_ERUPT -> {
                float k = clamp01(t / 0.15f);
                p.roll = t * 40f; p.pitch = 90f * DEG; p.lift = lerp(-20f, 0f, ease(k)); p.squash = 1.15f; p.ear = 0.42f;
                p.legs[0] = -1.2f; p.legs[1] = -1.2f; p.legs[2] = 1.2f; p.legs[3] = 1.2f;
            }
            case Carrat.DRILL_FALL -> {
                float k = clamp01(t / 0.4f);
                p.roll = lerp(t * 20f, 0f, ease(k)); p.pitch = lerp(90f * DEG, -78f * DEG, ease(k));
                p.lift = lerp(0f, -5f, ease(k)); p.ear = 0.4f;
                p.legs[0] = 0.6f; p.legs[1] = 0.6f; p.legs[2] = -0.8f; p.legs[3] = -0.8f;
            }
            case Carrat.DRILL_STUCK -> {
                float s = sin(t * 34f);
                p.pitch = -78f * DEG + sin(t * 13f) * 0.06f; p.lift = -5f + clamp01(t / 1.3f) * 1.5f; p.roll = sin(t * 19f) * 0.12f;
                p.legs[2] = 0.4f + s * 1.5f; p.legs[3] = 0.4f - s * 1.5f; p.tailYaw = sin(t * 21f) * 0.5f; p.tailPitch = 0.1f + sin(t * 29f) * 0.25f;
                p.ear = -0.4f;
            }
            case Carrat.DRILL_POP -> popOut(p, clamp01(t / 0.45f), -78f * DEG);
            default -> locomotion(p, limbSwing, limbAmount, sec, ph);
        }

        // hurt recoil after the hitstop freeze
        int hurt = e.renderHurtTime;
        if (hurt > 0 && e.clientHitstop <= 0 && e.getAction() != Carrat.BURIED) {
            float str = 0.6f + e.lastHitLevel().ordinal() * 0.5f, k = hurt / 10f;
            p.pitch += 0.4f * str * k; p.ear = 0.42f; p.headPitch += 0.4f * str * k; p.tailPitch -= 0.6f * str * k;
            p.roll += sin(age * 2.5f) * 0.1f * str * k;
        }
        if (e.clientHitstop > 0) {
            p.shakeX = sin(ageInTicks * 41f) * 0.6f;
            p.shakeZ = cos(ageInTicks * 37f) * 0.6f;
        }
        if (e.isBroken()) {
            p.ear = Math.min(p.ear, -0.1f);
            p.roll += sin(age * 0.4f) * 0.07f;
            p.headYaw += sin(age * 0.25f) * 0.25f;
        }
        if (e.getAction() == Carrat.IDLE || e.getAction() == Carrat.WATCH) {
            p.headYaw -= netHeadYaw * DEG * 0.6f;
            p.headPitch += -headPitch * DEG * 0.4f;
        }
        apply(p);
    }

    private static void buried(CreaturePose p, Carrat e, float sec, float ph, float bury) {
        p.lift = -4f; p.pitch = bury; p.roll = e.buryRollRad(); p.ear = -0.4f;
        p.tailPitch = 0.2f + sin(sec * 1.7f + ph) * 0.12f; p.tailYaw = sin(sec * 1.1f + ph) * 0.2f;
        p.legs[2] = 0.35f; p.legs[3] = 0.35f;
        p.squash = 1f + sin(sec * 2.2f + ph) * 0.03f;
        float w = (sec + ph * 3f) % 11f; // a small, rare foot waggle
        if (w < 0.32f) {
            float s = sin(w * 26f);
            p.roll += s * 0.04f; p.legs[2] = 0.35f + s * 0.3f; p.legs[3] = 0.35f - s * 0.3f;
        }
    }

    private static void unburrow(CreaturePose p, Carrat e, float t, float bury) {
        float s1 = 0.55f;
        if (t < s1) { // frantic back-feet struggle
            float q = t / s1, s = sin(t * 36f);
            p.lift = -4f + ease(q) * 1.2f; p.pitch = bury + sin(t * 17f) * 0.06f; p.roll = e.buryRollRad() + sin(t * 23f) * 0.12f * q;
            p.legs[2] = 0.4f + s * 1.5f; p.legs[3] = 0.4f - s * 1.5f;
            p.tailYaw = sin(t * 21f) * 0.5f; p.tailPitch = 0.1f + sin(t * 29f) * 0.25f; p.ear = -0.4f;
            p.squash = 1f + sin(t * 40f) * 0.05f;
        } else {
            popOut(p, clamp01((t - s1) / 0.35f), bury);
        }
    }

    private static void popOut(CreaturePose p, float k, float from) {
        p.lift = lerp(-2.8f, 0f, ease(k * 1.5f)) + sin(k * Mth.PI) * 9f;
        p.pitch = lerp(from, 15f * DEG, ease(k)); p.ear = 0.42f; p.squash = k < 0.2f ? 0.8f : 1.12f;
        p.legs[0] = 0.9f; p.legs[1] = -0.9f; p.legs[2] = -0.9f; p.legs[3] = 0.9f;
    }

    private static void dig(CreaturePose p, float t, float bury) {
        float k = t / 1.4f;
        if (k < 0.62f) {
            float s = sin(t * 32f);
            p.pitch = -20f * DEG; p.lift = -0.5f; p.headPitch = -0.3f; p.legs[0] = s * 1.1f; p.legs[1] = -s * 1.1f; p.ear = 0.4f;
        } else {
            float q = (k - 0.62f) / 0.38f, s = sin(t * 30f);
            p.pitch = lerp(-20f * DEG, bury, ease(q * 1.4f)); p.lift = lerp(-0.5f, -4f, ease(q));
            p.legs[2] = s * 0.9f; p.legs[3] = -s * 0.9f; p.ear = -0.4f;
        }
    }

    /** Rat-like: a low scurry when slow, a half-bound when fast. */
    private static void locomotion(CreaturePose p, float limbSwing, float amount, float sec, float ph) {
        float a = Mth.clamp(amount, 0f, 1f);
        if (a < 0.05f) { // idle: sniff and look around
            p.headPitch = sin(sec * 3.1f + ph) * 0.08f + (sin(sec * 1.7f + ph) > 0.6f ? sin(sec * 26f) * 0.05f : 0f);
            p.headYaw = sin(sec * 0.9f + ph) * 0.3f;
            p.tailYaw = sin(sec * 1.4f + ph) * 0.15f;
            return;
        }
        if (a < 0.55f) {
            float ph2 = limbSwing * 2.6f, s = sin(ph2);
            p.legs[0] = s * 0.45f * a * 2f; p.legs[1] = -p.legs[0]; p.legs[2] = -p.legs[0]; p.legs[3] = p.legs[0];
            p.lift = -0.5f + Math.abs(cos(ph2)) * 0.2f; p.roll = s * 0.035f; p.yaw = s * 0.04f; p.headPitch = sin(ph2 * 2f) * 0.05f;
        } else {
            float ph2 = limbSwing * 1.3f;
            float hind = sin(ph2), f1 = sin(ph2 + 0.42f * TAU), f2 = sin(ph2 + 0.52f * TAU);
            p.legs[0] = f1; p.legs[1] = f2; p.legs[2] = hind * 1.15f; p.legs[3] = hind * 1.15f;
            p.stretch = 1f + 0.13f * sin(ph2 + 0.25f * TAU);
            p.lift = Math.max(0f, sin(ph2 + 0.05f * TAU)) * 1.6f * a;
            p.pitch = cos(ph2 + 0.05f * TAU) * 0.12f; p.headPitch = -cos(ph2) * 0.08f;
        }
        p.ear = Math.max(p.ear, 0.3f); p.tailPitch = 0.15f;
    }

    /** World-sense pose -> model space (model y points down, x is mirrored: x/y rotations flip sign). */
    private void apply(CreaturePose p) {
        root.y += -p.lift;
        root.x += p.shakeX;
        root.z += p.shakeZ;
        root.xRot = -p.pitch;
        root.yRot = -p.yaw;
        spin.zRot = p.roll;
        float sq = p.squash, inv = 1f / Mth.sqrt(sq);
        spin.xScale = inv;
        spin.yScale = sq;
        spin.zScale = p.stretch * inv;
        head.xRot = -p.headPitch;
        head.yRot = -p.headYaw;
        // clamp so the ears never fold into the head or torso
        float ear = Mth.clamp(p.ear, -0.55f, 0.42f - Math.max(0f, p.headPitch));
        ear1.xRot = -ear;
        ear2.xRot = -ear;
        tail.xRot = -p.tailPitch;
        tail.yRot = -p.tailYaw;
        tail.zRot = p.tailSpin;
        fl1.xRot = -p.legs[0];
        fl2.xRot = -p.legs[1];
        bl1.xRot = -p.legs[2];
        bl2.xRot = -p.legs[3];
    }
}
