package com.extantape.mobshowdown.model;

import java.util.List;
import java.util.UUID;

/**
 * One player's side of a match: the critters they picked, in order. One fights at a time; when it's tuckered out the
 * next jumps in, and the side that runs out loses. Health here is the match's own and is thrown away after it, so a
 * critter's real state never changes.
 */
public final class Side {
    public final UUID player;
    private final List<FighterSpec> posse;
    private int index;
    private double health;

    public Side(UUID player, List<FighterSpec> posse) {
        if (posse.isEmpty()) throw new IllegalArgumentException("a side needs at least one critter");
        this.player = player;
        this.posse = List.copyOf(posse);
        this.health = this.posse.get(0).maxHealth();
    }

    public FighterSpec current() {
        return lost() ? null : posse.get(index);
    }

    public double health() {
        return health;
    }

    /** Takes a hit. True when the current critter is tuckered out by it. */
    public boolean hit(double damage) {
        if (lost() || damage <= 0) return false;
        health = Math.max(0, health - damage);
        return health == 0;
    }

    /** The next critter jumps in, fully healed. False when there's nobody left, which loses the match. */
    public boolean next() {
        index++;
        if (lost()) return false;
        health = posse.get(index).maxHealth();
        return true;
    }

    public boolean lost() {
        return index >= posse.size();
    }

    public int left() {
        return Math.max(0, posse.size() - index);
    }

    public List<FighterSpec> posse() {
        return posse;
    }
}
