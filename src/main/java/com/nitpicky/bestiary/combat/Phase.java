package com.nitpicky.bestiary.combat;

import com.nitpicky.bestiary.entity.BestiaryCreature;
import java.util.function.IntSupplier;
import javax.annotation.Nullable;
import net.minecraft.world.entity.LivingEntity;

/**
 * One step of an attack. Each phase sets the creature's synced action so the client plays the matching animation.
 *
 * WINDUP phases are the telegraph and can be interrupted. The attack token is handed back as soon as the
 * first RECOVER phase starts, so the next creature can line up while this one is still exposed.
 */
public record Phase(String name, int action, Kind kind, IntSupplier ticks, boolean invulnerable,
                    @Nullable Start onStart, @Nullable Tick onTick) {

    public enum Kind { WINDUP, ACTIVE, RECOVER }

    @FunctionalInterface
    public interface Start {
        void start(BestiaryCreature mob, LivingEntity target, AttackContext ctx);
    }

    /** Return true to end the phase early. {@code t} counts ticks since the phase started. */
    @FunctionalInterface
    public interface Tick {
        boolean tick(BestiaryCreature mob, LivingEntity target, AttackContext ctx, int t);
    }

    public static Phase windup(String name, int action, IntSupplier ticks, @Nullable Start start, @Nullable Tick tick) {
        return new Phase(name, action, Kind.WINDUP, ticks, false, start, tick);
    }

    public static Phase active(String name, int action, IntSupplier ticks, @Nullable Start start, @Nullable Tick tick) {
        return new Phase(name, action, Kind.ACTIVE, ticks, false, start, tick);
    }

    public static Phase recover(String name, int action, IntSupplier ticks, @Nullable Start start, @Nullable Tick tick) {
        return new Phase(name, action, Kind.RECOVER, ticks, false, start, tick);
    }

    /** Same phase, but the creature can't be hurt during it (underground, etc.). */
    public Phase asInvulnerable() {
        return new Phase(name, action, kind, ticks, true, onStart, onTick);
    }
}
