package com.extantape.mobbitmoshpit;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.configuration.ConfigurationSection;

/** config.yml, checked. A value out of range falls back to its default and is reported. */
public record Settings(boolean requirePosse, int posseSize, int evenLevel, int answerSeconds, int pickSeconds,
                       int countdownSeconds, int rainCheckSeconds, String arenaWorld,
                       String introSound, String battleSound, String winSound, String loseSound) {

    public record Result(Settings settings, List<String> problems) {}

    public static Result read(ConfigurationSection c) {
        List<String> problems = new ArrayList<>();
        boolean posse = !(c.get("require-posse") instanceof Boolean b) || b;
        if (c.contains("require-posse") && !(c.get("require-posse") instanceof Boolean)) problems.add("require-posse must be true or false; using true.");
        String world = c.getString("arena-world", "mobbitmoshpit_arena");
        if (world == null || !world.matches("[a-z0-9_]{1,40}")) {
            problems.add("arena-world must be lowercase letters, digits and _; using mobbitmoshpit_arena.");
            world = "mobbitmoshpit_arena";
        }
        return new Result(new Settings(posse,
                number(c, "posse-size", 5, 1, 5, problems),
                number(c, "even-level", 0, 0, 100, problems),
                number(c, "answer-seconds", 30, 5, 120, problems),
                number(c, "pick-seconds", 30, 5, 120, problems),
                number(c, "countdown-seconds", 3, 1, 10, problems),
                number(c, "rain-check-cooldown-seconds", 60, 0, 3600, problems),
                world,
                sound(c, "music.intro", problems), sound(c, "music.battle", problems),
                sound(c, "music.win", problems), sound(c, "music.lose", problems)), List.copyOf(problems));
    }

    private static int number(ConfigurationSection c, String key, int fallback, int min, int max, List<String> problems) {
        if (!c.contains(key)) return fallback;
        if (c.get(key) instanceof Integer n && n >= min && n <= max) return n;
        problems.add(key + " must be a whole number from " + min + " to " + max + "; using " + fallback + ".");
        return fallback;
    }

    private static String sound(ConfigurationSection c, String key, List<String> problems) {
        String s = c.getString(key, "");
        if (s == null || s.isBlank()) return "";
        s = s.trim();
        if (!s.matches("[a-z0-9_.-]+:[a-z0-9_./-]+")) {
            problems.add(key + " must be a sound key such as mypack:battle; leaving it silent.");
            return "";
        }
        if (s.startsWith("minecraft:")) {
            problems.add(key + " can't be a vanilla sound, since MobbitMoshpit never replaces one; leaving it silent.");
            return "";
        }
        return s;
    }

    /** The level a Mobbit fights at in a match. */
    public int levelFor(int own) {
        return evenLevel > 0 ? evenLevel : own;
    }
}
