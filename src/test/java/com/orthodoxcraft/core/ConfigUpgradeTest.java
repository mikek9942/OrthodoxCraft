package com.orthodoxcraft.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.orthodoxcraft.CapturedLog;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

class ConfigUpgradeTest {

    private static YamlConfiguration bundled() {
        var in = Objects.requireNonNull(ConfigUpgradeTest.class.getResourceAsStream("/config.yml"));
        return YamlConfiguration.loadConfiguration(new InputStreamReader(in, StandardCharsets.UTF_8));
    }

    @Test
    void bundledConfigIsTheCurrentVersion() {
        assertEquals(ConfigUpgrade.CURRENT_VERSION, ConfigUpgrade.version(bundled()));
        assertEquals(List.of(), ConfigUpgrade.missingKeys(bundled(), bundled()));
    }

    @Test
    void listsKeysMissingFromAnOldFile() {
        var old = bundled();
        old.set("config-version", null);
        old.set("virtue.feast-daily-gain-cap", null);
        old.set("features", null);
        var missing = ConfigUpgrade.missingKeys(bundled(), old);
        assertTrue(missing.contains("config-version"), missing.toString());
        assertTrue(missing.contains("virtue.feast-daily-gain-cap"), missing.toString());
        assertTrue(missing.contains("features.prayer"), missing.toString());
        assertTrue(missing.stream().noneMatch(k -> k.equals("features") || k.equals("virtue")), missing.toString());
    }

    @Test
    void ignoresBukkitsInJarDefaults() {
        var server = new YamlConfiguration();
        server.setDefaults(bundled()); // what JavaPlugin.getConfig() does
        assertTrue(ConfigUpgrade.missingKeys(bundled(), server).contains("timezone"));
        assertEquals(0, ConfigUpgrade.version(server));
    }

    @Test
    void warnsOnceForMissingKeysAndOnceForAnOldVersion() {
        var old = bundled();
        old.set("config-version", null);
        old.set("timezone", null);
        old.set("cooldowns.confess", null);
        var log = new CapturedLog();
        assertEquals(0, ConfigUpgrade.check(bundled(), old, log.logger));
        List<String> warnings = log.messages();
        assertEquals(2, warnings.size(), warnings.toString());
        assertTrue(warnings.getFirst().contains("timezone, cooldowns.confess"), warnings.getFirst());
        assertTrue(warnings.get(1).contains("version 0"), warnings.get(1));
    }

    @Test
    void anUpToDateFileIsQuiet() {
        var log = new CapturedLog();
        assertEquals(ConfigUpgrade.CURRENT_VERSION, ConfigUpgrade.check(bundled(), bundled(), log.logger));
        assertEquals(List.of(), log.messages());
    }
}
