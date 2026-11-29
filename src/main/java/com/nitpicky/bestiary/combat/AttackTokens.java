package com.nitpicky.bestiary.combat;

import com.nitpicky.bestiary.BestiaryConfig;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

/**
 * The turn system. Every creature fighting a target registers itself each tick ("engaged").
 * Only token holders may attack. The number of tokens scales with how many creatures are engaged:
 * ceil(engaged / creaturesPerToken), capped by maxTokens. Pack cooldowns live here too.
 * Server thread only.
 */
public final class AttackTokens {
    private static final Map<UUID, TargetTokens> TARGETS = new HashMap<>();

    private static final class TargetTokens {
        final Map<Integer, Long> engaged = new HashMap<>();
        final Map<Integer, Long> holders = new HashMap<>();
        final Map<String, Long> cooldowns = new HashMap<>();
        long gapUntil;
    }

    private AttackTokens() {}

    private static TargetTokens of(LivingEntity target) {
        return TARGETS.computeIfAbsent(target.getUUID(), k -> new TargetTokens());
    }

    public static void engage(LivingEntity target, Mob mob, long now) {
        of(target).engaged.put(mob.getId(), now);
    }

    public static int capacity(LivingEntity target, long now) {
        TargetTokens tt = of(target);
        tt.engaged.values().removeIf(t -> now - t > 40);
        int per = BestiaryConfig.CREATURES_PER_TOKEN.get();
        int cap = (int) Math.ceil(tt.engaged.size() / (double) per);
        return Math.max(1, Math.min(BestiaryConfig.MAX_TOKENS.get(), cap));
    }

    public static boolean tryAcquire(LivingEntity target, Mob mob, long now) {
        TargetTokens tt = of(target);
        tt.holders.values().removeIf(t -> now - t > 300); // safety net for holders that vanished
        if (tt.holders.containsKey(mob.getId())) return true;
        if (now < tt.gapUntil) return false;
        if (tt.holders.size() >= capacity(target, now)) return false;
        tt.holders.put(mob.getId(), now);
        return true;
    }

    public static void release(LivingEntity target, Mob mob, long now) {
        TargetTokens tt = of(target);
        if (tt.holders.remove(mob.getId()) != null) {
            tt.gapUntil = now + BestiaryConfig.TOKEN_GAP_TICKS.get();
        }
    }

    public static boolean onCooldown(LivingEntity target, String key, long now) {
        Long until = of(target).cooldowns.get(key);
        return until != null && now < until;
    }

    public static void setCooldown(LivingEntity target, String key, long until) {
        of(target).cooldowns.put(key, until);
    }

    public static void clear() {
        TARGETS.clear();
    }
}
