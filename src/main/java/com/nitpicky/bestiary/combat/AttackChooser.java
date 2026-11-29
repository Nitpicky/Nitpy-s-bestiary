package com.nitpicky.bestiary.combat;

import com.nitpicky.bestiary.BestiaryConfig;
import com.nitpicky.bestiary.entity.BestiaryCreature;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;

/**
 * Picks an attack by weight, so patterns depend on context instead of being uniform random:
 * weight = base weight (rarity) x range fit x HP preference x repeat penalty, and 0 while on pack cooldown.
 */
public final class AttackChooser {
    private AttackChooser() {}

    public static String cooldownKey(BestiaryCreature mob, AttackSpec spec) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()) + "/" + spec.id();
    }

    @Nullable
    public static PhasedAttack choose(BestiaryCreature mob, List<PhasedAttack> attacks, LivingEntity target,
                                      @Nullable String lastAttack, long now) {
        float hp = mob.getMaxHealth() > 0 ? mob.getHealth() / mob.getMaxHealth() : 1f;
        double d = mob.distanceTo(target);
        double[] w = new double[attacks.size()];
        double total = 0;
        for (int i = 0; i < attacks.size(); i++) {
            AttackSpec s = attacks.get(i).spec();
            double out = d < s.minRange() ? s.minRange() - d : d > s.maxRange() ? d - s.maxRange() : 0;
            double weight = s.weight() * Math.exp(-out / 1.5) * Math.exp(s.hpBias() * (hp - 0.5) * 2);
            if (s.id().equals(lastAttack)) weight *= BestiaryConfig.REPEAT_ATTACK_WEIGHT.get();
            if (s.packCooldown() > 0 && AttackTokens.onCooldown(target, cooldownKey(mob, s), now)) weight = 0;
            w[i] = Math.max(0, weight);
            total += w[i];
        }
        if (total <= 0) return null;
        double r = mob.getRandom().nextDouble() * total;
        for (int i = 0; i < attacks.size(); i++) {
            r -= w[i];
            if (r <= 0 && w[i] > 0) return attacks.get(i);
        }
        return attacks.get(attacks.size() - 1);
    }
}
