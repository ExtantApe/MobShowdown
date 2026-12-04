package com.extantape.mobbits.api;

import java.util.UUID;

/**
 * One Mobbit, read-only. {@code species} is Mobbits' id ("iron_golem"), {@code entityType} the Minecraft entity
 * ("IRON_GOLEM"). {@code resting} is true while it's tuckered out. {@code fights} is false for a Mobbit that never
 * fights (the allay).
 */
public record MobbitInfo(UUID id, String species, String entityType, String name, int level, boolean resting, boolean fights) {}
