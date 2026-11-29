package com.nitpicky.bestiary.combat;

/**
 * How an attack is chosen.
 *
 * @param id           unique within the creature
 * @param weight       base weight: rarity (0 disables)
 * @param minRange     preferred distance band to the target, in blocks
 * @param maxRange     the creature walks into this band before attacking
 * @param hpBias       positive = favoured at high HP, negative = favoured at low HP
 * @param packCooldown ticks during which no creature of the same type may use it on the same target
 */
public record AttackSpec(String id, float weight, float minRange, float maxRange, float hpBias, int packCooldown) {}
