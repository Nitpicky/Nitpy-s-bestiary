package com.nitpicky.bestiary.entity.carrat;

import static com.nitpicky.bestiary.BestiaryConfig.telegraph;

import com.nitpicky.bestiary.api.WeaponProperty;
import com.nitpicky.bestiary.combat.AttackSpec;
import com.nitpicky.bestiary.combat.CombatUtil;
import com.nitpicky.bestiary.combat.Phase;
import com.nitpicky.bestiary.combat.PhasedAttack;
import java.util.List;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The Carrat's three attacks. Weights follow the agreed pattern:
 * Pounce = melee / closing in, favoured at high HP; Dirt kick = ranged, favoured at low HP;
 * Drill burrow = rarest, with a pack-wide cooldown. All are Stab.
 */
public final class CarratAttacks {
    private CarratAttacks() {}

    public static final PhasedAttack POUNCE = new PhasedAttack(
            new AttackSpec("pounce", 6f, 1.6f, 4.4f, 1.2f, 0),
            List.of(
                    // butt-wiggle wind-up, tracking the target; lands where the target stood when it committed
                    Phase.windup("crouch", Carrat.POUNCE_WINDUP, () -> telegraph(12),
                            (m, t, c) -> CombatUtil.halt(m),
                            (m, t, c, i) -> {
                                CombatUtil.face(m, t.getX(), t.getZ(), 0f);
                                Vec3 d = t.position().subtract(m.position()).multiply(1, 0, 1);
                                double len = Math.min(d.length(), 5.0);
                                c.aim = len < 1e-3 ? m.position() : m.position().add(d.normalize().scale(len));
                                return false;
                            }),
                    Phase.active("leap", Carrat.POUNCE_LEAP, () -> 22,
                            (m, t, c) -> {
                                Vec3 d = c.aim.subtract(m.position()).multiply(1, 0, 1);
                                Vec3 h = d.length() < 1e-3 ? Vec3.ZERO : d.normalize().scale(d.length() / 7.0);
                                m.setDeltaMovement(h.x, 0.45, h.z);
                                m.hasImpulse = true;
                                m.playSound(SoundEvents.RABBIT_JUMP, 1f, 0.8f);
                            },
                            (m, t, c, i) -> {
                                if (!c.hit && m.getBoundingBox().inflate(0.35).intersects(t.getBoundingBox())) {
                                    c.hit = true;
                                    m.strike(t, 4f, WeaponProperty.STAB);
                                }
                                return i > 3 && m.onGround();
                            }),
                    // face-plant: a punish window
                    Phase.recover("faceplant", Carrat.POUNCE_RECOVER, () -> 14,
                            (m, t, c) -> CombatUtil.dirt(m, 8, 0.3, 0.1),
                            (m, t, c, i) -> { CombatUtil.halt(m); return false; })
            ));

    public static final PhasedAttack DIRT_KICK = new PhasedAttack(
            new AttackSpec("dirt_kick", 4f, 3.5f, 8f, -1.4f, 0),
            List.of(
                    // turns its back and scrapes; aims three clods around the target
                    Phase.windup("scrape", Carrat.KICK_WINDUP, () -> telegraph(12),
                            (m, t, c) -> CombatUtil.halt(m),
                            (m, t, c, i) -> {
                                CombatUtil.turnToward(m, t.getX(), t.getZ(), 180f, 30f);
                                if (i % 2 == 0) {
                                    Vec3 back = Vec3.directionFromRotation(0, m.getYRot()).scale(-0.5);
                                    CombatUtil.dirt(m, m.getX() + back.x, m.getY() + 0.1, m.getZ() + back.z, 2, 0.15, 0.1);
                                }
                                c.aim = t.position();
                                return false;
                            }),
                    Phase.active("kick", Carrat.KICK_FIRE, () -> 5,
                            (m, t, c) -> {
                                Vec3 dir = c.aim.subtract(m.position()).multiply(1, 0, 1);
                                Vec3 side = dir.length() < 1e-3 ? new Vec3(1, 0, 0) : new Vec3(-dir.z, 0, dir.x).normalize();
                                for (int k = -1; k <= 1; k++) {
                                    Vec3 aim = c.aim.add(side.scale(k * 1.5));
                                    DirtClod clod = new DirtClod(m.level(), m);
                                    clod.setPos(m.getX(), m.getY() + 0.35, m.getZ());
                                    double dx = aim.x - clod.getX(), dz = aim.z - clod.getZ();
                                    double dy = aim.y + 0.3 - clod.getY();
                                    double dist = Math.sqrt(dx * dx + dz * dz);
                                    clod.shoot(dx, dy + dist * 0.25, dz, 1.05f, 2.5f);
                                    m.level().addFreshEntity(clod);
                                }
                                m.playSound(SoundEvents.ROOTED_DIRT_BREAK, 1f, 1.3f);
                            }, null),
                    Phase.recover("turn back", Carrat.KICK_RECOVER, () -> 10, null,
                            (m, t, c, i) -> { CombatUtil.turnToward(m, t.getX(), t.getZ(), 0f, 25f); return false; })
            ));

    public static final PhasedAttack DRILL_BURROW = new PhasedAttack(
            new AttackSpec("drill_burrow", 1f, 2.5f, 12f, 0f, 300),
            List.of(
                    // rears back, then tips nose-down over the spot and starts to spin
                    Phase.windup("rear", Carrat.DRILL_WINDUP, () -> telegraph(18),
                            (m, t, c) -> CombatUtil.halt(m),
                            (m, t, c, i) -> {
                                if (i < 8) CombatUtil.face(m, t.getX(), t.getZ(), 0f);
                                return false;
                            }),
                    // spinning like a drill bit, it bores into the dirt
                    Phase.active("bore", Carrat.DRILL_BORE, () -> 15,
                            (m, t, c) -> m.playSound(SoundEvents.ROOTED_DIRT_BREAK, 1f, 0.8f),
                            (m, t, c, i) -> {
                                CombatUtil.halt(m);
                                CombatUtil.dirt(m, 4, 0.35, 0.15);
                                return false;
                            }).asInvulnerable(),
                    // tunnels after the target: only a trail of dirt shows where it is
                    Phase.active("tunnel", Carrat.DRILL_TRAVEL, () -> 40, null,
                            (m, t, c, i) -> {
                                if (i % 5 == 0) m.getNavigation().moveTo(t, 1.5);
                                CombatUtil.dirt(m, 3, 0.25, 0.05);
                                if (i % 8 == 0) m.playSound(SoundEvents.ROOTED_DIRT_HIT, 0.6f, 0.8f);
                                return m.distanceTo(t) < 1.2f;
                            }).asInvulnerable(),
                    // stops and rumbles: the telegraph
                    Phase.active("rumble", Carrat.DRILL_RUMBLE, () -> telegraph(14),
                            (m, t, c) -> CombatUtil.halt(m),
                            (m, t, c, i) -> {
                                CombatUtil.dirt(m, 2 + i / 2, 0.3 + i * 0.02, 0.1 + i * 0.01);
                                if (i % 4 == 0) m.playSound(SoundEvents.ROOTED_DIRT_HIT, 0.8f, 0.6f + i * 0.04f);
                                return false;
                            }).asInvulnerable(),
                    // bursts straight up, nose first, still spinning
                    Phase.active("erupt", Carrat.DRILL_ERUPT, () -> 8,
                            (m, t, c) -> {
                                m.setDeltaMovement(0, 0.6, 0);
                                m.hasImpulse = true;
                                CombatUtil.dirt(m, 30, 0.5, 0.3);
                                m.playSound(SoundEvents.ROOTED_DIRT_BREAK, 1.2f, 0.7f);
                            },
                            (m, t, c, i) -> {
                                if (i < 5 && !c.hit) {
                                    AABB box = new AABB(m.getX() - 1.3, m.getY() - 0.2, m.getZ() - 1.3, m.getX() + 1.3, m.getY() + 3.0, m.getZ() + 1.3);
                                    if (box.intersects(t.getBoundingBox())) {
                                        c.hit = true;
                                        m.strike(t, 6f, WeaponProperty.STAB);
                                    }
                                }
                                return false;
                            }),
                    // topples and drops nose-first back into its hole
                    Phase.active("fall", Carrat.DRILL_FALL, () -> 30, null,
                            (m, t, c, i) -> i > 2 && m.onGround()),
                    // stuck head-first, kicking: free hits
                    Phase.recover("stuck", Carrat.DRILL_STUCK, () -> 26,
                            (m, t, c) -> CombatUtil.dirt(m, 14, 0.35, 0.15),
                            (m, t, c, i) -> {
                                CombatUtil.halt(m);
                                if (i % 3 == 0) CombatUtil.dirt(m, 1, 0.2, 0.05);
                                return false;
                            }),
                    Phase.recover("pop out", Carrat.DRILL_POP, () -> 9,
                            (m, t, c) -> CombatUtil.dirt(m, 14, 0.35, 0.15), null)
            ));

    public static final List<PhasedAttack> ALL = List.of(POUNCE, DIRT_KICK, DRILL_BURROW);

    @SuppressWarnings("unused")
    private static boolean alive(LivingEntity t) {
        return t.isAlive();
    }
}
