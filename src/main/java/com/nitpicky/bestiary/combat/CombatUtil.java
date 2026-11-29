package com.nitpicky.bestiary.combat;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Small helpers shared by attack phases. Particles are vanilla block particles only. */
public final class CombatUtil {
    private CombatUtil() {}

    /** Stop walking and stop the move control from steering. */
    public static void halt(Mob mob) {
        mob.getNavigation().stop();
        mob.getMoveControl().setWantedPosition(mob.getX(), mob.getY(), mob.getZ(), 0.0);
        mob.setZza(0);
        mob.setXxa(0);
    }

    public static float yawTo(Entity from, double x, double z) {
        return (float) (Mth.atan2(z - from.getZ(), x - from.getX()) * Mth.RAD_TO_DEG) - 90f;
    }

    /** Snap the whole body to face a point (plus an offset in degrees, e.g. 180 to turn its back). */
    public static void face(Mob mob, double x, double z, float offset) {
        float yaw = yawTo(mob, x, z) + offset;
        mob.setYRot(yaw);
        mob.yBodyRot = yaw;
        mob.yHeadRot = yaw;
    }

    /** Turn toward a point by at most maxStep degrees per call. */
    public static void turnToward(Mob mob, double x, double z, float offset, float maxStep) {
        float want = yawTo(mob, x, z) + offset;
        float yaw = mob.getYRot() + Mth.clamp(Mth.wrapDegrees(want - mob.getYRot()), -maxStep, maxStep);
        mob.setYRot(yaw);
        mob.yBodyRot = yaw;
        mob.yHeadRot = yaw;
    }

    /** The block under the creature, for dirt-coloured particles. */
    public static BlockState groundState(Entity e) {
        BlockState s = e.level().getBlockState(e.blockPosition().below());
        return s.isAir() ? Blocks.DIRT.defaultBlockState() : s;
    }

    public static void dirt(Entity e, double x, double y, double z, int count, double spread, double speed) {
        if (e.level() instanceof ServerLevel server) {
            server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, groundState(e)), x, y, z, count, spread, spread * 0.5, spread, speed);
        }
    }

    public static void dirt(Entity e, int count, double spread, double speed) {
        dirt(e, e.getX(), e.getY() + 0.1, e.getZ(), count, spread, speed);
    }
}
