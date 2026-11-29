package com.nitpicky.bestiary;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Server config shared by every bestiary creature. Values come from the Carrat preview tunings. */
public final class BestiaryConfig {
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.DoubleValue EFFECTIVE_MULTIPLIER;
    public static final ModConfigSpec.IntValue EFFECTIVE_HITS_TO_BREAK;
    public static final ModConfigSpec.DoubleValue BREAK_MULTIPLIER;
    public static final ModConfigSpec.IntValue BREAK_TICKS;
    public static final ModConfigSpec.BooleanValue AIRBORNE_WEAK_TO_STAB;
    public static final ModConfigSpec.DoubleValue AIRBORNE_STAB_MULTIPLIER;

    public static final ModConfigSpec.IntValue CREATURES_PER_TOKEN;
    public static final ModConfigSpec.IntValue MAX_TOKENS;
    public static final ModConfigSpec.IntValue TOKEN_GAP_TICKS;
    public static final ModConfigSpec.IntValue PERSONAL_COOLDOWN_TICKS;
    public static final ModConfigSpec.DoubleValue TELEGRAPH_MULTIPLIER;
    public static final ModConfigSpec.BooleanValue NORMAL_HITS_INTERRUPT;
    public static final ModConfigSpec.DoubleValue REPEAT_ATTACK_WEIGHT;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.comment("Weapon properties: Slash beats Soft, Strike beats Armored, Stab beats Aerial.").push("weaponProperties");
        EFFECTIVE_MULTIPLIER = b.comment("Damage multiplier for a hit with the property the creature is weak to")
                .defineInRange("effectiveMultiplier", 1.5, 1.0, 10.0);
        EFFECTIVE_HITS_TO_BREAK = b.comment("Effective hits needed to Break a creature")
                .defineInRange("effectiveHitsToBreak", 2, 1, 20);
        BREAK_MULTIPLIER = b.comment("Damage multiplier for any hit while the creature is Broken")
                .defineInRange("breakMultiplier", 3.0, 1.0, 10.0);
        BREAK_TICKS = b.comment("How long Break lasts, in ticks").defineInRange("breakTicks", 80, 1, 1200);
        AIRBORNE_WEAK_TO_STAB = b.comment("Players count as Aerial while airborne, so creature Stab attacks are effective on them")
                .define("airborneWeakToStab", true);
        AIRBORNE_STAB_MULTIPLIER = b.defineInRange("airborneStabMultiplier", 1.5, 1.0, 10.0);
        b.pop();

        b.comment("Attack turns: only token holders may attack a player; the rest wait their turn.").push("tokens");
        CREATURES_PER_TOKEN = b.comment("One attacker per this many creatures engaged on the same player")
                .defineInRange("creaturesPerToken", 3, 1, 20);
        MAX_TOKENS = b.comment("Most attackers on one player at once").defineInRange("maxTokens", 3, 1, 20);
        TOKEN_GAP_TICKS = b.comment("Breathing room after an attack before the next token is handed out")
                .defineInRange("tokenGapTicks", 10, 0, 200);
        PERSONAL_COOLDOWN_TICKS = b.comment("A creature waits at least this long between its own attacks")
                .defineInRange("personalCooldownTicks", 50, 0, 600);
        b.pop();

        b.push("attacks");
        TELEGRAPH_MULTIPLIER = b.comment("Multiplies every wind-up (telegraph) duration")
                .defineInRange("telegraphMultiplier", 1.0, 0.25, 4.0);
        NORMAL_HITS_INTERRUPT = b.comment("Normal hits during a wind-up cancel the attack (effective hits and Break always do)")
                .define("normalHitsInterrupt", true);
        REPEAT_ATTACK_WEIGHT = b.comment("Weight multiplier for using the same attack twice in a row (lower = more variety)")
                .defineInRange("repeatAttackWeight", 0.35, 0.0, 1.0);
        b.pop();
        SPEC = b.build();
    }

    private BestiaryConfig() {}

    /** Scales a nominal wind-up length by the telegraph multiplier. */
    public static int telegraph(int ticks) {
        return Math.max(1, (int) Math.round(ticks * TELEGRAPH_MULTIPLIER.get()));
    }
}
