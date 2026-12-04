package com.extantape.mobbitmoshpit;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

/**
 * D461 and D463 (2026-12-04): MobShowdown is MobbitMoshpit and MobSquad is Mobbits, and the naming rule (D194) leaves no
 * old name behind in a command, permission, folder, class or player line. The owner also had a match called a moshpit
 * in player text, so showdown is gone too.
 */
class NamesTest {
    private static final Pattern OLD = Pattern.compile("(?i)mob ?squad|mob ?moshpit|critter|bunkhouse|pokemob");

    @Test
    void noCodeOrResourceKeepsAnOldName() throws Exception {
        List<String> found = new ArrayList<>();
        for (String root : List.of("src/main", "stub")) {
            try (Stream<Path> files = Files.walk(Path.of(root))) {
                for (Path f : files.filter(Files::isRegularFile).filter(f -> !f.toString().contains("/build/")).toList()) {
                    if (OLD.matcher(f.toString()).find()) found.add(f + " (its path)");
                    List<String> lines = Files.readAllLines(f);
                    for (int i = 0; i < lines.size(); i++)
                        if (OLD.matcher(lines.get(i)).find()) found.add(f.getFileName() + ":" + (i + 1) + " " + lines.get(i).strip());
                }
            }
        }
        assertEquals(List.of(), found);
    }

    @Test
    void thePluginIsMobbitMoshpitAndNeedsMobbits() throws Exception {
        YamlConfiguration y = new YamlConfiguration();
        y.options().pathSeparator('/'); // permission names have dots in them
        y.loadFromString(Files.readString(Path.of("src/main/resources/paper-plugin.yml")));
        assertEquals("MobbitMoshpit", y.getString("name"));
        assertEquals("com.extantape.mobbitmoshpit.MobbitMoshpitPlugin", y.getString("main"));
        assertTrue(y.getBoolean("dependencies/server/Mobbits/required"), "Mobbits is required");
        assertEquals(List.of("mobbitmoshpit.admin", "mobbitmoshpit.challenge"),
            y.getConfigurationSection("permissions").getKeys(false).stream().sorted().toList());
    }
}
