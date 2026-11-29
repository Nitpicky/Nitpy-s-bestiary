package com.nitpicky.bestiary.combat;

import com.nitpicky.bestiary.BestiaryConfig;
import com.nitpicky.bestiary.api.HitLevel;
import com.nitpicky.bestiary.entity.BestiaryCreature;
import java.util.EnumSet;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;

/**
 * Shared fight loop for every bestiary creature that has a target:
 *  - no token: hold a post on a ring around the target, watching, and dart to a new post every couple of seconds
 *  - token: pick an attack (weighted), walk into its range band, then run its phases
 *  - hits can interrupt wind-ups (see {@link #onHit})
 */
public class CreatureCombatGoal extends Goal {
    protected final BestiaryCreature mob;
    protected final List<PhasedAttack> attacks;

    @Nullable private AttackRun run;
    @Nullable private PhasedAttack chosen;
    @Nullable private LivingEntity tokenTarget;
    @Nullable private String lastAttack;
    private boolean holding;
    private int holdTicks;
    private int cooldown;
    private int stagger;
    private float postAngle;
    private int postTicks;

    public CreatureCombatGoal(BestiaryCreature mob, List<PhasedAttack> attacks) {
        this.mob = mob;
        this.attacks = attacks;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        LivingEntity t = mob.getTarget();
        return t != null && t.isAlive() && mob.canFight();
    }

    @Override
    public boolean canContinueToUse() {
        return canUse();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        LivingEntity t = mob.getTarget();
        if (t != null) postAngle = (float) Mth.atan2(mob.getZ() - t.getZ(), mob.getX() - t.getX());
        postTicks = 0;
        cooldown = 10 + mob.getRandom().nextInt(20);
    }

    @Override
    public void stop() {
        if (run != null) {
            run.end(mob);
            run = null;
        }
        releaseToken();
        chosen = null;
        mob.setAction(mob.idleAction());
        mob.getNavigation().stop();
    }

    public boolean invulnerable() {
        return run != null && run.invulnerable();
    }

    public boolean attacking() {
        return run != null;
    }

    @Override
    public void tick() {
        LivingEntity target = mob.getTarget();
        if (target == null) return;
        long now = mob.level().getGameTime();
        AttackTokens.engage(target, mob, now);

        if (run != null) {
            boolean done = run.tick(mob, target);
            if (run != null && run.kind() == Phase.Kind.RECOVER) releaseToken();
            if (done) {
                run = null;
                releaseToken();
                cooldown = BestiaryConfig.PERSONAL_COOLDOWN_TICKS.get();
                mob.setAction(mob.idleAction());
            }
            return;
        }
        if (stagger > 0) {
            stagger--;
            mob.getNavigation().stop();
            return;
        }
        if (cooldown > 0) cooldown--;

        if (holding) {
            holdTicks++;
            if (mob.isBroken() || holdTicks > 100) {
                releaseToken();
                chosen = null;
                return;
            }
            if (chosen == null) chosen = AttackChooser.choose(mob, attacks, target, lastAttack, now);
            if (chosen == null) {
                releaseToken();
                return;
            }
            approachAndAttack(target, now);
            return;
        }

        if (cooldown <= 0 && !mob.isBroken() && mob.distanceTo(target) < mob.waitRadius() + 5
                && AttackTokens.tryAcquire(target, mob, now)) {
            holding = true;
            tokenTarget = target;
            holdTicks = 0;
            chosen = AttackChooser.choose(mob, attacks, target, lastAttack, now);
            if (chosen == null) releaseToken();
            return;
        }
        waitAround(target);
    }

    private void approachAndAttack(LivingEntity target, long now) {
        AttackSpec s = chosen.spec();
        double d = mob.distanceTo(target);
        mob.setAction(mob.idleAction());
        if (d > s.maxRange()) {
            mob.getNavigation().moveTo(target, mob.chaseSpeed());
        } else if (d < s.minRange()) {
            Vec3 away = DefaultRandomPos.getPosAway(mob, 4, 2, target.position());
            if (away != null) mob.getNavigation().moveTo(away.x, away.y, away.z, mob.chaseSpeed());
        } else {
            CombatUtil.halt(mob);
            run = new AttackRun(chosen);
            lastAttack = s.id();
            if (s.packCooldown() > 0) AttackTokens.setCooldown(target, AttackChooser.cooldownKey(mob, s), now + s.packCooldown());
            chosen = null;
            run.begin(mob, target);
            return;
        }
        mob.getLookControl().setLookAt(target, 30f, 30f);
    }

    /** Stop-and-go waiting: watch from a post, dart to a new post now and then. */
    private void waitAround(LivingEntity target) {
        if (--postTicks <= 0) {
            postAngle += (mob.getRandom().nextFloat() - 0.5f) * 1.6f;
            postTicks = 32 + mob.getRandom().nextInt(36);
        }
        double r = mob.waitRadius();
        double px = target.getX() + Mth.cos(postAngle) * r;
        double pz = target.getZ() + Mth.sin(postAngle) * r;
        double dx = px - mob.getX(), dz = pz - mob.getZ();
        if (dx * dx + dz * dz > 1.0) {
            mob.setAction(mob.idleAction());
            mob.getNavigation().moveTo(px, target.getY(), pz, mob.chaseSpeed());
        } else {
            mob.getNavigation().stop();
            mob.getLookControl().setLookAt(target, 30f, 30f);
            mob.setAction(mob.watchAction());
        }
    }

    /**
     * Called by {@link BestiaryCreature} after it takes a weapon hit.
     * Effective hits and Break always cancel a wind-up; normal hits do if the config says so.
     * While Broken (or the hit that breaks it) any attack phase is cancelled.
     */
    public void onHit(HitLevel level, boolean justBroke) {
        if (run != null) {
            boolean windup = run.kind() == Phase.Kind.WINDUP;
            boolean cancel = mob.isBroken() || justBroke
                    || (windup && (level == HitLevel.EFFECTIVE || BestiaryConfig.NORMAL_HITS_INTERRUPT.get()));
            if (cancel && !run.invulnerable()) {
                run.end(mob);
                run = null;
                releaseToken();
                cooldown = BestiaryConfig.PERSONAL_COOLDOWN_TICKS.get();
                stagger = 8 + level.ordinal() * 4;
                mob.setAction(mob.idleAction());
            }
        } else {
            stagger = Math.max(stagger, 5 + level.ordinal() * 3);
        }
    }

    private void releaseToken() {
        if (holding && tokenTarget != null) AttackTokens.release(tokenTarget, mob, mob.level().getGameTime());
        holding = false;
        tokenTarget = null;
    }
}
