package com.extantape.mobbitmoshpit;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class SettingsTest {
    private static Settings.Result read(String yaml) throws Exception {
        YamlConfiguration c = new YamlConfiguration();
        c.loadFromString(yaml);
        return Settings.read(c);
    }

    @Test
    void theShippedConfigReadsCleanAndRequiresPosse() throws Exception {
        YamlConfiguration c = YamlConfiguration.loadConfiguration(new InputStreamReader(
                SettingsTest.class.getResourceAsStream("/config.yml"), StandardCharsets.UTF_8));
        Settings.Result r = Settings.read(c);
        assertTrue(r.problems().isEmpty(), r.problems().toString());
        assertTrue(r.settings().requirePosse());
        assertEquals(5, r.settings().posseSize());
        assertEquals(0, r.settings().evenLevel());
        assertEquals("mobbitmoshpit_arena", r.settings().arenaWorld());
        assertEquals("", r.settings().battleSound());
    }

    @Test
    void anEmptyConfigUsesSafeDefaults() throws Exception {
        Settings s = read("").settings();
        assertTrue(s.requirePosse(), "fail closed without Posse");
        assertEquals(5, s.posseSize());
    }

    @Test
    void theOldMayorKeyIsNotReadSoChallengesStayOffWithoutPosse() throws Exception {
        // D196: an old config with require-mayor: false gets the default, true, and so cannot open challenges to everyone.
        Settings s = read("require-mayor: false\n").settings();
        assertTrue(s.requirePosse());
        assertFalse(read("require-posse: false\n").settings().requirePosse(), "the new key does work");
    }

    @Test
    void outOfRangeValuesFallBackAndAreReported() throws Exception {
        Settings.Result r = read("posse-size: 9\neven-level: 101\nanswer-seconds: 1\nrequire-posse: maybe\narena-world: \"../world\"\n");
        assertEquals(5, r.settings().posseSize());
        assertEquals(0, r.settings().evenLevel());
        assertEquals(30, r.settings().answerSeconds());
        assertTrue(r.settings().requirePosse());
        assertEquals("mobbitmoshpit_arena", r.settings().arenaWorld());
        assertEquals(5, r.problems().size(), r.problems().toString());
    }

    @Test
    void aVanillaSoundIsRefusedSoNothingIsReplaced() throws Exception {
        Settings.Result r = read("music:\n  battle: minecraft:music.game\n  win: mypack:win\n  lose: \"not a key\"\n");
        assertEquals("", r.settings().battleSound());
        assertEquals("mypack:win", r.settings().winSound());
        assertEquals("", r.settings().loseSound());
        assertEquals(2, r.problems().size());
    }

    @Test
    void evenLevelPutsEveryMobbitAtThatLevel() throws Exception {
        Settings s = read("even-level: 20").settings();
        assertEquals(20, s.levelFor(3));
        assertEquals(20, s.levelFor(90));
        assertEquals(42, read("").settings().levelFor(42));
    }
}
