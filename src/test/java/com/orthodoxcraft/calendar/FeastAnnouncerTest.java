package com.orthodoxcraft.calendar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.orthodoxcraft.OrthodoxCraft;
import com.orthodoxcraft.Settings;
import com.orthodoxcraft.core.Messages;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

class FeastAnnouncerTest {

    private ServerMock server;
    private PlayerMock player;
    private MutableClock clock;
    private OrthodoxCalendar calendar;
    private Messages messages;
    private YamlConfiguration config;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        OrthodoxCraft plugin = MockBukkit.load(OrthodoxCraft.class);
        player = server.addPlayer();
        clock = new MutableClock(Instant.parse("2026-12-24T12:00:00Z"));
        calendar = new OrthodoxCalendar(ZoneOffset.UTC, clock);
        messages = new Messages(plugin);
        config = new YamlConfiguration();
        drain();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void greatFeastBeginningRingsAndAnnounces() {
        var a = announcer();
        a.run();
        assertNull(player.nextComponentMessage()); // Christmas Eve, and the start day never counts
        clock.advance(Duration.ofDays(1));
        a.run();
        assertTrue(plain(player.nextComponentMessage()).contains("Nativity of Christ"));
        assertTrue(plain(player.nextComponentMessage()).contains("15 virtue"));
        a.run();
        assertNull(player.nextComponentMessage()); // once per day
    }

    @Test
    void ordinaryDayAndDisabledFeatureStaySilent() {
        config.set("features.feast-events", false);
        var a = announcer();
        clock.advance(Duration.ofDays(1));
        a.run();
        assertNull(player.nextComponentMessage());
        clock.advance(Duration.ofDays(1));
        config.set("features.feast-events", true);
        a.run(); // 26 Dec: no great feast
        assertNull(player.nextComponentMessage());
    }

    @Test
    void feastCapDefaultsAndNeverFallsBelowTheDailyCap() {
        assertEquals(15, settings().virtue().balance().feastDailyGainCap());
        config.set("virtue.daily-gain-cap", 20);
        assertEquals(20, settings().virtue().balance().feastDailyGainCap());
        config.set("virtue.feast-daily-gain-cap", 5);
        assertEquals(20, settings().virtue().balance().feastDailyGainCap());
    }

    private FeastAnnouncer announcer() {
        return new FeastAnnouncer(() -> calendar, this::settings, messages, server);
    }

    private Settings settings() {
        return Settings.load(config, java.util.logging.Logger.getLogger("test"));
    }

    private void drain() {
        while (player.nextComponentMessage() != null) {}
    }

    private static String plain(Component c) {
        return c == null ? "" : PlainTextComponentSerializer.plainText().serialize(c);
    }

    private static final class MutableClock extends Clock {
        private Instant now;

        MutableClock(Instant start) {
            now = start;
        }

        void advance(Duration d) {
            now = now.plus(d);
        }

        @Override
        public ZoneId getZone() {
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
