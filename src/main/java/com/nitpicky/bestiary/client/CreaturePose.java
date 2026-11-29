package com.nitpicky.bestiary.client;

/**
 * Pose targets in "world" terms (pitch > 0 = nose up, lift in pixels, legs > 0 = swing forward).
 * Models fill one of these per frame and convert it to ModelPart rotations once.
 */
public final class CreaturePose {
    public float lift, pitch, roll, yaw, squash = 1f, stretch = 1f;
    public float headPitch, headYaw, ear = 0.25f, tailPitch = -0.15f, tailYaw, tailSpin;
    public final float[] legs = new float[4];
    public float shakeX, shakeZ;
}
