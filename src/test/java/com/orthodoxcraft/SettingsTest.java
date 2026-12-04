package com.orthodoxcraft;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.orthodoxcraft.core.ConfigReader;
import com.orthodoxcraft.core.Cooldown;
import com.orthodoxcraft.core.Feature;
import com.orthodoxcraft.virtue.Deed;
import com.orthodoxcraft.virtue.VirtueBalance;
import com.orthodoxcraft.virtue.VirtueRules;
import com.orthodoxcraft.virtue.VirtueSettings;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;

class SettingsTest {

    private static final Logger LOG = Logger.getLogger("test");

    @BeforeAll
    static void server() {
        MockBukkit.mock();
    }

    @AfterAll
    static void teardown() {
        MockBukkit.unmock();
    }

    /** The config.yml shipped in the jar. */
    static YamlConfiguration bundled() {
        var in = Objects.requireNonNull(SettingsTest.class.getResourceAsStream("/config.yml"));
        return YamlConfiguration.loadConfiguration(new InputStreamReader(in, StandardCharsets.UTF_8));
    }

    @Test
    void codeDefaultsEqualTheBundledConfig() {
        Settings empty = Settings.load(new YamlConfiguration(), LOG);
        Settings shipped = Settings.load(bundled(), LOG);
        // Field by field first, for a readable failure.
        assertEquals(shipped.zone(), empty.zone(), "timezone");
        assertEquals(shipped.features(), empty.features(), "features");
        for (Cooldown c : Cooldown.values()) assertEquals(shipped.cooldown(c), empty.cooldown(c), c.key());
        for (Deed d : Deed.values())
            assertEquals(shipped.virtue().points(d), empty.virtue().points(d), d.key());
        assertEquals(shipped.virtue().balance(), empty.virtue().balance(), "virtue balance");
        assertEquals(shipped.virtue().titles(), empty.virtue().titles(), "titles");
        assertEquals(shipped.virtue(), empty.virtue());
        assertEquals(shipped.fasting(), empty.fasting());
        assertEquals(shipped.chat(), empty.chat());
        assertEquals(shipped.devotion(), empty.devotion());
        assertEquals(shipped, empty);
    }

    @Test
    void everyBundledKeyIsRead() {
        var reader = new ConfigReader(new YamlConfiguration(), LOG);
        Settings.load(reader);
        var config = bundled();
        for (String key : config.getKeys(true)) {
            if (config.isConfigurationSection(key) || key.equals("config-version")) continue;
            assertTrue(reader.readPaths().contains(key), "config.yml key not read by Settings: " + key);
        }
    }

    @Test
    void emptyConfigUsesDefaults() {
        Settings s = Settings.load(new YamlConfiguration(), LOG);
        assertEquals(ZoneId.of("America/New_York"), s.zone());
        assertEquals(Duration.ofDays(1), s.cooldown(Cooldown.CONFESS));
        assertEquals(VirtueSettings.DEFAULT_TITLES, s.virtue().titles());
        assertEquals(VirtueBalance.DEFAULT, s.virtue().balance());
        assertEquals(200, s.devotion().regenTicks());
        for (Feature f : Feature.values()) assertTrue(s.enabled(f), f.key());
    }

    @Test
    void badValuesFallBackWithAWarning() {
        var c = new YamlConfiguration();
        c.set("timezone", "Not/AZone");
        c.set("confession.lectern-radius", 50);
        c.set("cooldowns.pray", -10);
        c.set("fasting-foods.meat", List.of("BEEF", "NOT_A_FOOD"));
        c.set("titles", List.of(Map.of("name", "no min")));
        c.set("virtue.min", 5);
        c.set("confession.recover-percent", 500);
        var log = new Captured();
        Settings s = Settings.load(c, log.logger);
        assertEquals(Settings.DEFAULT_ZONE, s.zone());
        assertEquals(8, s.devotion().confessRadius());
        assertEquals(Duration.ZERO, s.cooldown(Cooldown.PRAY));
        assertEquals(Set.of(Material.BEEF), s.fasting().meat());
        assertEquals(VirtueSettings.DEFAULT_TITLES, s.virtue().titles());
        assertEquals(-100, s.virtue().balance().min());
        assertEquals(100, s.virtue().balance().confessPercent());
        for (String key : List.of(
                "timezone",
                "lectern-radius",
                "cooldowns.pray",
                "NOT_A_FOOD",
                "malformed title",
                "virtue.min",
                "recover-percent")) {
            assertTrue(log.contains(key), "no warning for " + key + ": " + log.messages);
        }
    }

    @Test
    void nonNumericValuesWarnAndUseTheDefault() {
        var c = new YamlConfiguration();
        c.set("virtue.halve-gains-from", "sixty");
        c.set("points.pray", "lots");
        c.set("cooldowns.alms", "a minute");
        c.set("features.alms", "yes");
        var log = new Captured();
        Settings s = Settings.load(c, log.logger);
        assertEquals(
                VirtueBalance.DEFAULT.halveGainsFrom(), s.virtue().balance().halveGainsFrom());
        assertEquals(Deed.PRAY.defaultPoints(), s.virtue().points(Deed.PRAY));
        assertEquals(Duration.ofSeconds(Cooldown.ALMS.defaultSeconds()), s.cooldown(Cooldown.ALMS));
        assertTrue(s.enabled(Feature.ALMS));
        for (String key : List.of("halve-gains-from", "points.pray", "cooldowns.alms", "features.alms")) {
            assertTrue(log.contains(key), "no warning for " + key + ": " + log.messages);
        }
    }

    @Test
    void halveGainsFromBelowTheMinimumIsClampedWithAWarning() {
        var c = new YamlConfiguration();
        c.set("virtue.halve-gains-from", -500);
        var log = new Captured();
        assertEquals(-100, Settings.load(c, log.logger).virtue().balance().halveGainsFrom());
        assertTrue(log.contains("halve-gains-from"), log.messages.toString());
    }

    @Test
    void goodValuesDontWarn() {
        var log = new Captured();
        Settings.load(bundled(), log.logger);
        assertEquals(List.of(), log.messages);
    }

    @Test
    void titleEffectsAreClampedWithAWarningAndLeaveOneHeart() {
        var c = new YamlConfiguration();
        c.set("titles", List.of(Map.of("min", 0, "name", "Faithful", "hearts", -20, "luck", 2)));
        var log = new Captured();
        var t = Settings.load(c, log.logger).virtue().titles().getFirst();
        assertEquals(-9, t.hearts());
        assertEquals(2, t.luck());
        assertTrue(log.contains("hearts"), log.messages.toString());
    }

    @Test
    void featuresCanBeDisabled() {
        var c = new YamlConfiguration();
        c.set("features.profanity", false);
        Settings s = Settings.load(c, LOG);
        assertFalse(s.enabled(Feature.PROFANITY));
        assertTrue(s.enabled(Feature.PRAYER));
    }

    @Test
    void titlesAreSortedAndMatchedHighestFirst() {
        var c = new YamlConfiguration();
        c.set("titles", List.of(Map.of("min", 0, "name", "Faithful"), Map.of("min", 100, "name", "Pious")));
        var titles = Settings.load(c, LOG).virtue().titles();
        assertEquals("Pious", VirtueRules.titleFor(titles, 150).name());
        assertEquals("Faithful", VirtueRules.titleFor(titles, 5).name());
        assertEquals("Faithful", VirtueRules.titleFor(titles, -5).name()); // below every minimum: the lowest
    }

    @Test
    void anEmptyProfanityListTurnsTheFilterOff() {
        var c = new YamlConfiguration();
        c.set("profanity", List.of());
        assertTrue(Settings.load(c, LOG).chat().pattern().isEmpty());
    }

    @Test
    void prayerRegenCanBeTurnedOff() {
        var c = new YamlConfiguration();
        c.set("prayer.regen-seconds", 0);
        assertEquals(0, Settings.load(c, LOG).devotion().regenTicks());
    }

    /** Collects warnings logged during a load. */
    static final class Captured {
        final List<String> messages = new ArrayList<>();
        final Logger logger = Logger.getAnonymousLogger();

        Captured() {
            logger.setUseParentHandlers(false);
            logger.addHandler(new Handler() {
                @Override
                public void publish(LogRecord r) {
                    messages.add(r.getMessage());
                }

                @Override
                public void flush() {}

                @Override
                public void close() {}
            });
        }

        boolean contains(String text) {
            return messages.stream().anyMatch(m -> m.contains(text));
        }
    }
}
