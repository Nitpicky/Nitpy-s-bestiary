package com.nitpicky.bestiary.client;

import net.minecraft.util.Mth;

/** Tiny animation math helpers shared by creature models. */
public final class Anim {
    public static final float DEG = Mth.DEG_TO_RAD;
    public static final float TAU = Mth.TWO_PI;

    private Anim() {}

    public static float clamp01(float x) { return Mth.clamp(x, 0f, 1f); }

    /** Smoothstep. */
    public static float ease(float t) {
        t = clamp01(t);
        return t * t * (3f - 2f * t);
    }

    public static float lerp(float a, float b, float t) { return a + (b - a) * t; }

    public static float sin(float x) { return Mth.sin(x); }

    public static float cos(float x) { return Mth.cos(x); }
}
