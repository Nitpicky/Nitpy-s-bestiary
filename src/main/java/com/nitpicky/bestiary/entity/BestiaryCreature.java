package com.nitpicky.bestiary.entity;

import com.nitpicky.bestiary.BestiaryConfig;
import com.nitpicky.bestiary.api.BodyType;
import com.nitpicky.bestiary.api.HitLevel;
import com.nitpicky.bestiary.api.WeaponProperty;
import com.nitpicky.bestiary.combat.CreatureCombatGoal;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Base class for every bestiary creature.
 *
 * Gives you, for free:
 *  - weapon-property damage: hits with the body type's weakness are effective, and prime Break
 *  - Break: for a while every hit lands at minimum resistance and the creature can't take an attack token
 *  - a synced "action" id: set it from server logic, the client model reads it (plus time since it changed)
 *  - {@link #strike}: the only way creatures deal damage (no contact damage), with the airborne-Stab rule
 *  - a {@link CreatureCombatGoal} slot: register one in registerGoals with your attack list
 */
public abstract class BestiaryCreature extends PathfinderMob {
    private static final EntityDataAccessor<Integer> DATA_ACTION = SynchedEntityData.defineId(BestiaryCreature.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_BROKEN = SynchedEntityData.defineId(BestiaryCreature.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_HIT_LEVEL = SynchedEntityData.defineId(BestiaryCreature.class, EntityDataSerializers.INT);

    @Nullable protected CreatureCombatGoal combatGoal;
    private int breakGauge;
    private int brokenTicks;

    // client-side animation bookkeeping
    public int clientActionStart;
    public int clientHitstop;
    public int renderHurtTime;
    private int lastHurtTimeSeen;
    private float frozenAge = -1f;

    protected BestiaryCreature(EntityType<? extends BestiaryCreature> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ACTION, 0);
        builder.define(DATA_BROKEN, false);
        builder.define(DATA_HIT_LEVEL, 0);
    }

    // ---- per-creature hooks ----

    public abstract BodyType bodyType();

    /** Action id used for normal locomotion. */
    public int idleAction() { return 0; }

    /** Action id used while waiting for an attack token at a post. */
    public int watchAction() { return idleAction(); }

    public double chaseSpeed() { return 1.2; }

    /** Radius of the waiting ring around the target. */
    public double waitRadius() { return 4.0; }

    /** False while the creature is busy with non-combat behaviour (buried, digging...). */
    public boolean canFight() { return true; }

    /** Called after a hit lands (server). */
    protected void onCreatureHurt(DamageSource source, HitLevel level, boolean justBroke) {}

    // ---- action sync ----

    public int getAction() { return entityData.get(DATA_ACTION); }

    public void setAction(int action) { entityData.set(DATA_ACTION, action); }

    public boolean isBroken() { return entityData.get(DATA_BROKEN); }

    public HitLevel lastHitLevel() { return HitLevel.values()[Math.min(entityData.get(DATA_HIT_LEVEL), HitLevel.values().length - 1)]; }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA_ACTION.equals(key)) clientActionStart = tickCount;
    }

    /** Animation clock that freezes during hitstop. */
    public float animAge(float ageInTicks) {
        if (clientHitstop > 0) {
            if (frozenAge < 0) frozenAge = ageInTicks;
            return frozenAge;
        }
        frozenAge = -1f;
        return ageInTicks;
    }

    /** Seconds since the current action started. */
    public float actionSeconds(float age) {
        return Math.max(0f, (age - clientActionStart) / 20f);
    }

    // ---- damage ----

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        if (combatGoal != null && combatGoal.invulnerable() && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return true;
        return super.isInvulnerableTo(source);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide || isInvulnerableTo(source)) return super.hurt(source, amount);
        WeaponProperty prop = WeaponProperty.of(source);
        boolean broken = isBroken();
        boolean weak = prop != WeaponProperty.NONE && prop == bodyType().weakness;
        HitLevel level = broken ? HitLevel.BREAK : weak ? HitLevel.EFFECTIVE : HitLevel.NORMAL;
        float mult = broken ? BestiaryConfig.BREAK_MULTIPLIER.get().floatValue()
                : weak ? BestiaryConfig.EFFECTIVE_MULTIPLIER.get().floatValue() : 1f;
        if (prop == WeaponProperty.NONE) mult = 1f;
        boolean result = super.hurt(source, amount * mult);
        if (!result) return false;
        boolean justBroke = false;
        if (weak && !broken) {
            breakGauge++;
            if (breakGauge >= BestiaryConfig.EFFECTIVE_HITS_TO_BREAK.get()) {
                breakGauge = 0;
                brokenTicks = BestiaryConfig.BREAK_TICKS.get();
                entityData.set(DATA_BROKEN, true);
                justBroke = true;
            }
        }
        entityData.set(DATA_HIT_LEVEL, justBroke ? HitLevel.BREAK.ordinal() : level.ordinal());
        if (prop != WeaponProperty.NONE && combatGoal != null) combatGoal.onHit(level, justBroke);
        onCreatureHurt(source, level, justBroke);
        return true;
    }

    /**
     * Deal damage from one of this creature's attacks. Stab attacks are effective on airborne players
     * (they count as Aerial). Returns whether the hit landed.
     */
    public boolean strike(LivingEntity target, float damage, WeaponProperty property) {
        float d = damage;
        if (property == WeaponProperty.STAB && BestiaryConfig.AIRBORNE_WEAK_TO_STAB.get() && target instanceof Player p
                && !p.onGround() && !p.isInWater() && !p.onClimbable() && !p.isPassenger()) {
            d *= BestiaryConfig.AIRBORNE_STAB_MULTIPLIER.get().floatValue();
        }
        return target.hurt(damageSources().mobAttack(this), d);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide) {
            if (hurtTime > lastHurtTimeSeen) clientHitstop = 2 + lastHitLevel().ordinal();
            else if (clientHitstop > 0) clientHitstop--;
            lastHurtTimeSeen = hurtTime;
            if (isBroken() && random.nextInt(3) == 0) {
                level().addParticle(ParticleTypes.CRIT, getRandomX(0.5), getY() + getBbHeight() + 0.2, getRandomZ(0.5), 0, 0.05, 0);
            }
        } else if (brokenTicks > 0 && --brokenTicks == 0) {
            entityData.set(DATA_BROKEN, false);
        }
    }
}
