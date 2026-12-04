package com.extantape.mobbitmoshpit.world;

import java.io.File;
import java.io.IOException;
import java.util.UUID;
import java.util.logging.Logger;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

/**
 * Where each player was before a match: the exact block and facing, and their game mode. It's written to disk before
 * they leave, so a disconnect or a crash still sends them home on their next join. It's deleted only once they're back.
 */
public final class Origins {
    private final File folder;
    private final Logger log;

    public Origins(File folder, Logger log) {
        this.folder = folder;
        this.log = log;
        folder.mkdirs();
    }

    private File file(UUID id) {
        return new File(folder, id + ".yml");
    }

    /** Saves where the player is. False if it couldn't be written, and then the match must not start. */
    public boolean save(Player p) {
        Location l = p.getLocation();
        YamlConfiguration y = new YamlConfiguration();
        y.set("world", l.getWorld().getName());
        y.set("x", l.getX());
        y.set("y", l.getY());
        y.set("z", l.getZ());
        y.set("yaw", (double) l.getYaw());
        y.set("pitch", (double) l.getPitch());
        y.set("gamemode", p.getGameMode().name());
        try {
            File tmp = new File(folder, p.getUniqueId() + ".yml.tmp");
            y.save(tmp);
            java.nio.file.Files.move(tmp.toPath(), file(p.getUniqueId()).toPath(),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING, java.nio.file.StandardCopyOption.ATOMIC_MOVE);
            return true;
        } catch (IOException e) {
            log.warning("Couldn't save where " + p.getName() + " was, so the match didn't start: " + e.getMessage());
            return false;
        }
    }

    public boolean has(UUID id) {
        return file(id).isFile();
    }

    /**
     * Sends the player back where they were, or to the nearest safe block if that spot isn't safe any more, and puts
     * their game mode back. Deletes the record only after the teleport worked. False when there was nothing to do.
     */
    public boolean sendHome(Player p) {
        File f = file(p.getUniqueId());
        if (!f.isFile()) return false;
        YamlConfiguration y = YamlConfiguration.loadConfiguration(f);
        World w = Bukkit.getWorld(y.getString("world", ""));
        Location to;
        if (w == null) {
            log.warning(p.getName() + "'s world " + y.getString("world") + " isn't loaded, so they go to the main world's spawn.");
            to = Bukkit.getWorlds().get(0).getSpawnLocation();
        } else {
            to = new Location(w, y.getDouble("x"), y.getDouble("y"), y.getDouble("z"), (float) y.getDouble("yaw"), (float) y.getDouble("pitch"));
            Location safe = safeNear(to);
            to = safe != null ? safe : w.getSpawnLocation();
        }
        GameMode mode;
        try {
            mode = GameMode.valueOf(y.getString("gamemode", "SURVIVAL"));
        } catch (IllegalArgumentException e) {
            mode = GameMode.SURVIVAL;
        }
        p.setFallDistance(0);
        if (!p.teleport(to)) {
            log.warning("Couldn't send " + p.getName() + " home yet; trying again on their next join.");
            return false;
        }
        p.setGameMode(mode);
        p.setFallDistance(0);
        if (!f.delete()) log.warning("Couldn't delete " + f.getName() + " after sending " + p.getName() + " home.");
        return true;
    }

    /** The spot itself when it's safe, otherwise the nearest safe block within 8, searching outward. Null if none. */
    static Location safeNear(Location l) {
        if (safe(l.getBlock())) return l;
        World w = l.getWorld();
        int bx = l.getBlockX(), by = l.getBlockY(), bz = l.getBlockZ();
        for (int r = 1; r <= 8; r++) {
            for (int dy = -r; dy <= r; dy++)
                for (int dx = -r; dx <= r; dx++)
                    for (int dz = -r; dz <= r; dz++) {
                        if (Math.max(Math.abs(dx), Math.max(Math.abs(dy), Math.abs(dz))) != r) continue;
                        int y = by + dy;
                        if (y <= w.getMinHeight() || y >= w.getMaxHeight() - 1) continue;
                        Block b = w.getBlockAt(bx + dx, y, bz + dz);
                        if (safe(b)) return b.getLocation().add(0.5, 0, 0.5).setDirection(l.getDirection());
                    }
        }
        return null;
    }

    /** Feet and head in something passable and harmless, standing on something solid that isn't harmful. */
    static boolean safe(Block feet) {
        Block head = feet.getRelative(0, 1, 0), floor = feet.getRelative(0, -1, 0);
        return passable(feet) && passable(head) && floor.getType().isSolid() && !harmful(floor.getType());
    }

    private static boolean passable(Block b) {
        Material m = b.getType();
        return b.isPassable() && !harmful(m) && m != Material.WATER;
    }

    private static boolean harmful(Material m) {
        return switch (m) {
            case LAVA, FIRE, SOUL_FIRE, MAGMA_BLOCK, CAMPFIRE, SOUL_CAMPFIRE, CACTUS, SWEET_BERRY_BUSH, WITHER_ROSE, POWDER_SNOW, POINTED_DRIPSTONE -> true;
            default -> false;
        };
    }
}
