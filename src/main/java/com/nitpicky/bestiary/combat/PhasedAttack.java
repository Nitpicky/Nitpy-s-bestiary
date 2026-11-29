package com.nitpicky.bestiary.combat;

import com.nitpicky.bestiary.entity.BestiaryCreature;
import java.util.List;
import java.util.function.Consumer;
import javax.annotation.Nullable;

/** An attack pattern: how it is chosen ({@link AttackSpec}) and what it does ({@link Phase}s). */
public record PhasedAttack(AttackSpec spec, List<Phase> phases, @Nullable Consumer<BestiaryCreature> onEnd) {
    public PhasedAttack(AttackSpec spec, List<Phase> phases) {
        this(spec, phases, null);
    }
}
