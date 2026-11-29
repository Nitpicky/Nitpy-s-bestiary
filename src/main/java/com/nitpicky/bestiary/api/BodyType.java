package com.nitpicky.bestiary.api;

/** What a creature is made of, and so which weapon property is effective against it. */
public enum BodyType {
    /** Flesh, plants, slime... Slash is effective. */
    SOFT(WeaponProperty.SLASH),
    /** Real armor, shells, tattoos... Strike is effective. */
    ARMORED(WeaponProperty.STRIKE),
    /** Flying or airborne. Stab is effective. */
    AERIAL(WeaponProperty.STAB);

    public final WeaponProperty weakness;

    BodyType(WeaponProperty weakness) {
        this.weakness = weakness;
    }
}
