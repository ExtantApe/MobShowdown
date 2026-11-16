package com.extantape.mobshowdown.hook;

import com.extantape.mayor.api.ReachService;
import java.util.function.BiPredicate;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

/** Mayor's chat rules for challenges. Only touched when Mayor is installed, so its classes are there. */
public final class MayorReach {
    private MayorReach() {}

    /** Null when Mayor doesn't offer its service. */
    public static BiPredicate<Player, Player> load() {
        ReachService s = Bukkit.getServicesManager().load(ReachService.class);
        if (s == null) return null;
        return (a, b) -> {
            try {
                return s.mayReach(a, b);
            } catch (RuntimeException e) {
                return false; // an answer Mayor can't give is a no
            }
        };
    }
}
