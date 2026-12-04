package com.orthodoxcraft;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

/** Plugin-level glue: timers, shutdown, the clock. */
class OrthodoxCraftTest {

    private ServerMock server;
    private OrthodoxCraft plugin;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(OrthodoxCraft.class);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private File scoresFile() {
        return new File(plugin.getDataFolder(), "scores.yml");
    }

    private int savedScore(PlayerMock p) {
        return YamlConfiguration.loadConfiguration(scoresFile()).getInt(p.getUniqueId() + ".score", Integer.MIN_VALUE);
    }

    @Test
    void theMinuteTimerSavesScores() {
        PlayerMock p = server.addPlayer();
        plugin.virtue().setScore(p, 42);
        assertFalse(scoresFile().exists());
        server.getScheduler().performTicks(20L * 60);
        server.getScheduler().waitAsyncTasksFinished();
        assertEquals(42, savedScore(p));
    }

    @Test
    void disablingSavesScoresAndClearsEffects() {
        PlayerMock p = server.addPlayer();
        double base = p.getAttribute(Attribute.MAX_HEALTH).getValue();
        plugin.virtue().setScore(p, 95);
        assertEquals(base + 4, p.getAttribute(Attribute.MAX_HEALTH).getValue());
        server.getPluginManager().disablePlugin(plugin);
        assertEquals(95, savedScore(p));
        assertEquals(base, p.getAttribute(Attribute.MAX_HEALTH).getValue());
    }

    @Test
    void scoresAreSavedEvenIfClearingAPlayerFails() {
        var broken = new boolean[1];
        PlayerMock p = new PlayerMock(server, "Fragile", java.util.UUID.randomUUID()) {
            @Override
            public AttributeInstance getAttribute(Attribute attribute) {
                if (broken[0]) throw new IllegalStateException("boom");
                return super.getAttribute(attribute);
            }
        };
        server.addPlayer(p);
        plugin.virtue().setScore(p, 70);
        broken[0] = true;
        server.getPluginManager().disablePlugin(plugin);
        assertEquals(70, savedScore(p));
    }

    @Test
    void theClockCanBeReplaced() {
        Instant pascha = Instant.parse("2027-05-02T12:00:00Z");
        plugin.setClock(Clock.fixed(pascha, ZoneOffset.UTC));
        assertEquals(pascha, plugin.clock().instant());
        assertTrue(plugin.calendar().today().isAfter(LocalDate.of(2027, 5, 1)));
    }
}
