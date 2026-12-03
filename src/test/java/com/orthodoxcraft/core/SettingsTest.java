package com.orthodoxcraft.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.orthodoxcraft.virtue.Cooldown;
import com.orthodoxcraft.virtue.Deed;
import java.time.Duration;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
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

    @Test
    void emptyConfigUsesDefaults() {
        Settings s = Settings.load(new YamlConfiguration(), LOG);
        assertEquals(ZoneId.of("UTC"), s.zone());
        assertEquals(Deed.PRAY.defaultPoints(), s.points(Deed.PRAY));
        assertEquals(Duration.ofSeconds(300), s.cooldown(Cooldown.PRAY));
        assertEquals(Settings.DEFAULT_TITLES, s.titles());
        assertEquals(com.orthodoxcraft.virtue.VirtueBalance.DEFAULT, s.balance());
        for (Feature f : Feature.values()) assertTrue(s.enabled(f), f.key());
    }

    @Test
    void badValuesFallBack() {
        var c = new YamlConfiguration();
        c.set("timezone", "Not/AZone");
        c.set("confession.lectern-radius", 50);
        c.set("cooldowns.pray", -10);
        c.set("fasting-foods.meat", List.of("BEEF", "NOT_A_FOOD"));
        c.set("titles", List.of(Map.of("name", "no min")));
        c.set("virtue.min", 5);
        c.set("confession.recover-percent", 500);
        Settings s = Settings.load(c, LOG);
        assertEquals(ZoneId.of("UTC"), s.zone());
        assertEquals(8, s.lecternRadius());
        assertEquals(Duration.ZERO, s.cooldown(Cooldown.PRAY));
        assertEquals(java.util.Set.of(Material.BEEF), s.meat());
        assertEquals(Settings.DEFAULT_TITLES, s.titles());
        assertEquals(-100, s.balance().min());
        assertEquals(100, s.balance().confessPercent());
    }

    @Test
    void titleEffectsAreReadAndHeartsLeaveOneHeart() {
        var c = new YamlConfiguration();
        c.set("titles", List.of(Map.of("min", 0, "name", "Faithful", "hearts", -20, "luck", 2)));
        var t = Settings.load(c, LOG).titles().getFirst();
        assertEquals(-9, t.hearts());
        assertEquals(2, t.luck());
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
        Settings s = Settings.load(c, LOG);
        assertEquals("Pious", s.title(150));
        assertEquals("Faithful", s.title(5));
        assertEquals("Faithful", s.title(-5)); // below every minimum: the lowest title
    }

    @Test
    void profanityMatchesWholeWordsOnly() {
        var p = Settings.profanity(List.of("damn")).orElseThrow();
        assertTrue(p.matcher("well DAMN it").find());
        assertFalse(p.matcher("Amsterdamned").find());
        assertTrue(Settings.profanity(List.of()).isEmpty());
    }
}
