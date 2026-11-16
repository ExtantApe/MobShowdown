package com.extantape.mobshowdown;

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
    void theShippedConfigReadsCleanAndRequiresMayor() throws Exception {
        YamlConfiguration c = YamlConfiguration.loadConfiguration(new InputStreamReader(
                SettingsTest.class.getResourceAsStream("/config.yml"), StandardCharsets.UTF_8));
        Settings.Result r = Settings.read(c);
        assertTrue(r.problems().isEmpty(), r.problems().toString());
        assertTrue(r.settings().requireMayor());
        assertEquals(5, r.settings().posseSize());
        assertEquals(0, r.settings().evenLevel());
        assertEquals("mobshowdown_arena", r.settings().arenaWorld());
        assertEquals("", r.settings().battleSound());
    }

    @Test
    void anEmptyConfigUsesSafeDefaults() throws Exception {
        Settings s = read("").settings();
        assertTrue(s.requireMayor(), "fail closed without Mayor");
        assertEquals(5, s.posseSize());
    }

    @Test
    void outOfRangeValuesFallBackAndAreReported() throws Exception {
        Settings.Result r = read("posse-size: 9\neven-level: 101\nanswer-seconds: 1\nrequire-mayor: maybe\narena-world: \"../world\"\n");
        assertEquals(5, r.settings().posseSize());
        assertEquals(0, r.settings().evenLevel());
        assertEquals(30, r.settings().answerSeconds());
        assertTrue(r.settings().requireMayor());
        assertEquals("mobshowdown_arena", r.settings().arenaWorld());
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
    void evenLevelPutsEveryCritterAtThatLevel() throws Exception {
        Settings s = read("even-level: 20").settings();
        assertEquals(20, s.levelFor(3));
        assertEquals(20, s.levelFor(90));
        assertEquals(42, read("").settings().levelFor(42));
    }
}
