package com.nitpicky.bestiary.combat;

import com.nitpicky.bestiary.entity.BestiaryCreature;
import net.minecraft.world.entity.LivingEntity;

/** One execution of a {@link PhasedAttack}. */
public final class AttackRun {
    public final PhasedAttack attack;
    public final AttackContext ctx = new AttackContext();
    private int index;
    private int t;
    private int phaseTicks;

    public AttackRun(PhasedAttack attack) {
        this.attack = attack;
    }

    public Phase phase() {
        return attack.phases().get(index);
    }

    public void begin(BestiaryCreature mob, LivingEntity target) {
        enter(mob, target, 0);
    }

    private void enter(BestiaryCreature mob, LivingEntity target, int i) {
        index = i;
        t = 0;
        Phase p = phase();
        phaseTicks = Math.max(1, p.ticks().getAsInt());
        mob.setAction(p.action());
        if (p.onStart() != null) p.onStart().start(mob, target, ctx);
    }

    /** @return true when the whole attack has finished */
    public boolean tick(BestiaryCreature mob, LivingEntity target) {
        Phase p = phase();
        boolean early = p.onTick() != null && p.onTick().tick(mob, target, ctx, t);
        t++;
        if (early || t >= phaseTicks) {
            if (index + 1 >= attack.phases().size()) {
                end(mob);
                return true;
            }
            enter(mob, target, index + 1);
        }
        return false;
    }

    /** Called when the attack ends or is cancelled. */
    public void end(BestiaryCreature mob) {
        if (attack.onEnd() != null) attack.onEnd().accept(mob);
    }

    public Phase.Kind kind() {
        return phase().kind();
    }

    public boolean invulnerable() {
        return phase().invulnerable();
    }
}
