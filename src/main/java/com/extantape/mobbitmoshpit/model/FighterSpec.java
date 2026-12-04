package com.extantape.mobbitmoshpit.model;

import java.util.UUID;

/**
 * One Mobbit as it fights in a match: at its match level, with full health. {@code reach} is how close it has to be
 * to land a hit, and {@code cooldownMs} how often it can.
 */
public record FighterSpec(UUID mobbit, String species, String entityType, String name, int level,
                          double maxHealth, double damage, double speedScale, double reach, long cooldownMs) {

    /** How each species fights in the ring: close up, except the skeleton, which shoots, and the creeper's slow blast. */
    public static double reachFor(String species) {
        return switch (species) {
            case "skeleton" -> 12;
            case "creeper" -> 3.5;
            case "iron_golem" -> 3;
            default -> 2.5;
        };
    }

    public static long cooldownFor(String species) {
        return switch (species) {
            case "skeleton" -> 1500;
            case "creeper" -> 2500;
            case "iron_golem" -> 1500;
            default -> 1000;
        };
    }
}
