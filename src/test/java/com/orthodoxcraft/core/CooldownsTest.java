package com.orthodoxcraft.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.orthodoxcraft.OrthodoxCraft;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import org.bukkit.NamespacedKey;
import org.bukkit.persistence.PersistentDataType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

class CooldownsTest {

    private OrthodoxCraft plugin;
    private PlayerMock player;
    private MutableClock clock;
    private Cooldowns cooldowns;

    @BeforeEach
    void setUp() {
        var server = MockBukkit.mock();
        plugin = MockBukkit.load(OrthodoxCraft.class);
        player = server.addPlayer();
        clock = new MutableClock();
        cooldowns = new Cooldowns(plugin, clock, c -> Duration.ofSeconds(c.defaultSeconds()));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void blocksUntilItExpires() {
        assertEquals(0, cooldowns.tryStart(player, Cooldown.PRAY));
        clock.advance(Duration.ofSeconds(100));
        assertEquals(200, cooldowns.tryStart(player, Cooldown.PRAY));
        clock.advance(Duration.ofSeconds(200));
        assertEquals(0, cooldowns.tryStart(player, Cooldown.PRAY));
    }

    @Test
    void isStoredOnThePlayerSoItSurvivesRestarts() {
        cooldowns.tryStart(player, Cooldown.CONFESS);
        var fresh = new Cooldowns(plugin, clock, c -> Duration.ofSeconds(c.defaultSeconds()));
        assertTrue(fresh.tryStart(player, Cooldown.CONFESS) > 0);
    }

    @Test
    void confessIsOnceADay() {
        assertEquals(86400, Cooldown.CONFESS.defaultSeconds());
    }

    /** Players' saved cooldowns live under these keys. Renaming one resets everyone's cooldown. */
    @ParameterizedTest
    @CsvSource({
        "PRAY, cooldown-pray",
        "CONFESS, cooldown-confess",
        "ALMS, cooldown-alms",
        "PASCHAL_REPLY, cooldown-paschal-reply"
    })
    void persistedKeysNeverChange(Cooldown c, String key) {
        long readyAt = clock.millis() + 5_000;
        player.getPersistentDataContainer()
                .set(new NamespacedKey("orthodoxcraft", key), PersistentDataType.LONG, readyAt);
        assertEquals(5, cooldowns.tryStart(player, c));
    }

    @ParameterizedTest
    @CsvSource({"1000, 0, 0", "1000, 1000, 0", "1000, 1001, 1", "1000, 2000, 1", "1000, 2001, 2"})
    void secondsLeftRoundsUpAndStopsAtZero(long now, long readyAt, long left) {
        assertEquals(left, Cooldown.secondsLeft(now, readyAt));
    }

    private static final class MutableClock extends Clock {
        private Instant now = Instant.parse("2026-12-01T12:00:00Z");

        void advance(Duration d) {
            now = now.plus(d);
        }

        @Override
        public ZoneOffset getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }
    }
}
