package com.extantape.mobbitmoshpit.hook;

import com.extantape.posse.api.ReachService;
import java.util.function.BiPredicate;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

/** Posse's chat rules for challenges. Only touched when Posse is installed, so its classes are there. */
public final class PosseReach {
    private PosseReach() {}

    /** Null when Posse doesn't offer its service. */
    public static BiPredicate<Player, Player> load() {
        ReachService s = Bukkit.getServicesManager().load(ReachService.class);
        if (s == null) return null;
        return (a, b) -> {
            try {
                return s.mayReach(a, b);
            } catch (RuntimeException e) {
                return false; // an answer Posse can't give is a no
            }
        };
    }
}
