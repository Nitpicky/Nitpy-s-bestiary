package com.nitpicky.bestiary.entity.carrat;

import com.nitpicky.bestiary.api.BodyType;
import com.nitpicky.bestiary.api.HitLevel;
import com.nitpicky.bestiary.combat.CombatUtil;
import com.nitpicky.bestiary.combat.CreatureCombatGoal;
import com.nitpicky.bestiary.entity.BestiaryCreature;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;

/**
 * Carrat: a carrot-rat that rests head-first in the dirt with its leafy tail sticking out.
 *  - Day: ignores players. Hit one and the whole nearby pack pops out and flees, calms down,
 *    then each one finds a new spot and digs back in.
 *  - Night: wakes when a player comes near (alerting its pack) and hunts in a pack, using attack turns.
 *  - Soft body (Slash is effective). All its attacks are Stab.
 */
public class Carrat extends BestiaryCreature {
    // synced action ids (the client model switches on these)
    public static final int IDLE = 0, BURIED = 1, UNBURROW = 2, DIG = 3, WATCH = 5;
    public static final int POUNCE_WINDUP = 10, POUNCE_LEAP = 11, POUNCE_RECOVER = 12;
    public static final int KICK_WINDUP = 20, KICK_FIRE = 21, KICK_RECOVER = 22;
    public static final int DRILL_WINDUP = 30, DRILL_BORE = 31, DRILL_TRAVEL = 32, DRILL_RUMBLE = 33,
            DRILL_ERUPT = 34, DRILL_FALL = 35, DRILL_STUCK = 36, DRILL_POP = 37;

    public static final int UNBURROW_TICKS = 18, DIG_TICKS = 28, FLEE_TICKS = 50, CALM_TICKS = 60;
    public static final double AGGRO_RADIUS = 11, ALERT_RADIUS = 9, HUNT_RANGE = 24;

    private static final EntityDataAccessor<Integer> DATA_ANGLE_SEED = SynchedEntityData.defineId(Carrat.class, EntityDataSerializers.INT);

    private boolean buried = true;
    private int stateTicks;
    private int wakeDelay = -1;
    private boolean wakeToFlee;
    private int fleeTicks;
    private int calmTicks;
    @Nullable private Vec3 fleeFrom;
    @Nullable private Vec3 spot;

    public Carrat(EntityType<? extends Carrat> type, Level level) {
        super(type, level);
        setAction(BURIED);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 16.0)
                .add(Attributes.MOVEMENT_SPEED, 0.27)
                .add(Attributes.FOLLOW_RANGE, HUNT_RANGE)
                .add(Attributes.STEP_HEIGHT, 1.0);
    }

    public static boolean checkCarratSpawnRules(EntityType<Carrat> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                BlockPos pos, RandomSource random) {
        return level.getBlockState(pos.below()).is(BlockTags.DIRT) && Mob.checkMobSpawnRules(type, level, spawnType, pos, random);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ANGLE_SEED, 0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        combatGoal = new CreatureCombatGoal(this, CarratAttacks.ALL);
        goalSelector.addGoal(1, combatGoal);
    }

    @Override public BodyType bodyType() { return BodyType.SOFT; }
    @Override public int idleAction() { return IDLE; }
    @Override public int watchAction() { return WATCH; }
    @Override public double chaseSpeed() { return 1.35; }
    @Override public double waitRadius() { return getHealth() < getMaxHealth() * 0.5f ? 6.0 : 4.0; }

    @Override
    public boolean canFight() {
        int a = getAction();
        return !buried && a != UNBURROW && a != DIG;
    }

    public boolean isBuried() { return buried; }

    /** Per-dig random angle so buried Carrats don't all look the same. */
    public int angleSeed() { return entityData.get(DATA_ANGLE_SEED); }

    @Override
    public boolean isPushable() { return !buried && super.isPushable(); }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        boolean night = level().isNight();
        stateTicks++;
        if (wakeDelay > 0 && --wakeDelay == 0) {
            wakeDelay = -1;
            enter(UNBURROW);
            playSound(SoundEvents.ROOTED_DIRT_BREAK, 0.8f, 1.2f);
        }

        if (buried) {
            CombatUtil.halt(this);
            setDeltaMovement(0, getDeltaMovement().y, 0);
            if (getAction() == UNBURROW) {
                if (stateTicks % 2 == 0) CombatUtil.dirt(this, 2, 0.25, 0.08);
                if (stateTicks >= UNBURROW_TICKS) {
                    buried = false;
                    CombatUtil.dirt(this, 16, 0.35, 0.15);
                    enter(IDLE);
                    if (wakeToFlee) startFleeing();
                }
            } else if (night && wakeDelay < 0) {
                Player p = level().getNearestPlayer(TargetingConditions.forCombat().range(AGGRO_RADIUS), this);
                if (p != null) alertPack(false);
            }
            return;
        }

        if (getAction() == DIG) {
            CombatUtil.halt(this);
            if (stateTicks % 2 == 0) CombatUtil.dirt(this, 2, 0.2, 0.08);
            if (stateTicks >= DIG_TICKS) {
                buried = true;
                entityData.set(DATA_ANGLE_SEED, random.nextInt());
                enter(BURIED);
            }
            return;
        }

        // hunting
        if (night) {
            LivingEntity t = getTarget();
            if (t == null || !t.isAlive() || distanceTo(t) > HUNT_RANGE) {
                setTarget(level().getNearestPlayer(TargetingConditions.forCombat().range(HUNT_RANGE), this));
            }
        } else if (getTarget() != null) {
            setTarget(null);
        }
        if (getTarget() != null) {
            calmTicks = 0;
            spot = null;
            return;
        }

        if (fleeTicks > 0) {
            fleeTicks--;
            if (fleeFrom != null && (stateTicks % 10 == 0 || getNavigation().isDone())) {
                Vec3 away = DefaultRandomPos.getPosAway(this, 10, 5, fleeFrom);
                if (away != null) getNavigation().moveTo(away.x, away.y, away.z, 1.7);
            }
            return;
        }

        // calm down, find a new spot, dig in
        if (++calmTicks < CALM_TICKS) {
            if (calmTicks == 1) getNavigation().stop();
            return;
        }
        if (spot == null) {
            spot = findSpot();
            if (spot == null) {
                calmTicks = CALM_TICKS - 20;
                return;
            }
            getNavigation().moveTo(spot.x, spot.y, spot.z, 0.8);
        }
        // stop-and-go: brief sniffing pauses on the way
        if (stateTicks % 44 == 0) getNavigation().stop();
        if (stateTicks % 44 == 12 && distanceToSqr(spot) > 0.5) getNavigation().moveTo(spot.x, spot.y, spot.z, 0.8);
        if (distanceToSqr(spot) < 0.7 || (getNavigation().isDone() && stateTicks % 44 > 12)) {
            if (level().getBlockState(blockPosition().below()).is(BlockTags.DIRT)) {
                getNavigation().stop();
                spot = null;
                calmTicks = 0;
                enter(DIG);
                playSound(SoundEvents.ROOTED_DIRT_HIT, 0.7f, 1.0f);
            } else {
                spot = null;
            }
        }
    }

    @Nullable
    private Vec3 findSpot() {
        for (int i = 0; i < 10; i++) {
            Vec3 p = LandRandomPos.getPos(this, 10, 4);
            if (p == null) continue;
            if (position().distanceTo(p) < 5) continue;
            BlockPos below = BlockPos.containing(p).below();
            if (level().getBlockState(below).is(BlockTags.DIRT)) return p;
        }
        return null;
    }

    private void enter(int action) {
        setAction(action);
        stateTicks = 0;
    }

    private void startFleeing() {
        fleeTicks = FLEE_TICKS;
        calmTicks = 0;
        spot = null;
        wakeToFlee = false;
    }

    /** Wake (or scare) this Carrat after {@code delay} ticks. */
    public void wake(boolean flee, int delay, @Nullable Vec3 from) {
        if (from != null) fleeFrom = from;
        if (buried) {
            if (getAction() == BURIED && wakeDelay < 0) {
                wakeToFlee = flee;
                wakeDelay = Math.max(1, delay);
            }
        } else if (flee) {
            if (getAction() == DIG) enter(IDLE);
            startFleeing();
        }
    }

    private void alertPack(boolean flee) {
        wake(flee, 1, fleeFrom);
        for (Carrat c : level().getEntitiesOfClass(Carrat.class, getBoundingBox().inflate(ALERT_RADIUS))) {
            if (c != this) c.wake(flee, 3 + random.nextInt(12), fleeFrom);
        }
    }

    @Override
    protected void onCreatureHurt(DamageSource source, HitLevel level, boolean justBroke) {
        if (!(source.getEntity() instanceof LivingEntity attacker)) return;
        fleeFrom = attacker.position();
        if (level().isNight()) {
            if (buried) alertPack(false);
            if (attacker instanceof Player p && !p.isCreative() && !p.isSpectator()) setTarget(attacker);
        } else {
            alertPack(true);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Buried", buried);
        tag.putInt("AngleSeed", angleSeed());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Buried")) buried = tag.getBoolean("Buried");
        entityData.set(DATA_ANGLE_SEED, tag.getInt("AngleSeed"));
        setAction(buried ? BURIED : IDLE);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.RABBIT_HURT; }

    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.RABBIT_DEATH; }

    /** Pitch (degrees, nose down) and roll for the current buried spot, from the synced seed. */
    public float buryPitchDeg() {
        int s = angleSeed() == 0 ? getId() * 7919 : angleSeed();
        return 48f + ((s >>> 4) & 1023) / 1023f * 40f;
    }

    public float buryRollRad() {
        int s = angleSeed() == 0 ? getId() * 7919 : angleSeed();
        return (((s >>> 16) & 1023) / 1023f - 0.5f) * 0.6f;
    }

    public static float clampDeg(float v) { return Mth.wrapDegrees(v); }
}
