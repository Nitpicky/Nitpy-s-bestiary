package com.nitpicky.bestiary.combat;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.phys.Vec3;

/** Scratch space for one run of an attack (aim point, hit flag, ...). */
public final class AttackContext {
    public Vec3 aim = Vec3.ZERO;
    public final List<Vec3> points = new ArrayList<>();
    public boolean hit;
    public int counter;
}
