package com.nitpicky.bestiary.api;

/** The three resistance levels a hit can land on. Drives damage and the size of the hit reaction. */
public enum HitLevel {
    /** Not the creature's weakness. */
    NORMAL,
    /** The creature's weakness: more damage, and it primes Break. */
    EFFECTIVE,
    /** The creature is Broken: resistance at its minimum for every property. */
    BREAK
}
