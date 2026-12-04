package com.orthodoxcraft.calendar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.orthodoxcraft.OrthodoxCraft;
import com.orthodoxcraft.Settings;
import com.orthodoxcraft.core.Messages;
import com.orthodoxcraft.core.Sounds;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.OptionalInt;
import java.util.logging.Logger;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.event.player.PlayerJoinEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

class FeastAnnouncerTest {

    private static final ZoneId NEW_YORK = ZoneId.of("America/New_York");

    private ServerMock server;
    private OrthodoxCraft plugin;
    private PlayerMock player;
    private MutableClock clock;
    private OrthodoxCalendar calendar;
    private Messages messages;
    private YamlConfiguration config;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(OrthodoxCraft.class);
        player = server.addPlayer();
        clock = new MutableClock(Instant.parse("2026-12-24T12:00:00Z"));
        calendar = new OrthodoxCalendar(ZoneOffset.UTC, clock);
        messages = new Messages(plugin);
        config = new YamlConfiguration();
        server.getScheduler().performTicks(40); // the plugin's own join greeting, on the real date
        drain();
        player.clearSounds();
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
        assertBellRang();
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
        assertTrue(player.getHeardSounds().isEmpty());
        clock.advance(Duration.ofDays(1));
        config.set("features.feast-events", true);
        a.run(); // 26 Dec: no great feast
        assertNull(player.nextComponentMessage());
    }

    @Test
    void zoneMovingBackAcrossAFeastMidnightAnnouncesOnce() {
        var a = announcer();
        clock.set(Instant.parse("2026-12-25T00:30:00Z"));
        a.run(); // Nativity in UTC
        assertTrue(plain(player.nextComponentMessage()).contains("Nativity of Christ"));
        drain();
        calendar = new OrthodoxCalendar(NEW_YORK, clock); // /oc reload: still 24 Dec in New York
        a.run();
        clock.set(Instant.parse("2026-12-25T05:00:00Z")); // midnight in New York
        a.run();
        assertNull(player.nextComponentMessage());
    }

    @Test
    void newYorkMidnightIsTheBoundary() {
        calendar = new OrthodoxCalendar(NEW_YORK, clock);
        var a = announcer();
        clock.set(Instant.parse("2026-12-25T04:59:00Z")); // 23:59 on 24 Dec in New York
        a.run();
        assertNull(player.nextComponentMessage());
        assertTrue(player.getHeardSounds().isEmpty());
        clock.set(Instant.parse("2026-12-25T05:00:00Z"));
        a.run();
        assertTrue(plain(player.nextComponentMessage()).contains("Nativity of Christ"));
        assertBellRang();
    }

    @Test
    void feastEventsOffMeansAnOrdinaryDay() {
        LocalDate nativity = LocalDate.of(2026, 12, 25);
        assertTrue(FeastEvents.on(settings(), calendar, nativity));
        assertFalse(FeastEvents.on(settings(), calendar, nativity.minusDays(1)));
        config.set("features.feast-events", false);
        assertFalse(FeastEvents.on(settings(), calendar, nativity)); // no raised virtue cap either
    }

    @Test
    void joinOnAGreatFeastShowsTheCapOnlyWithFeastEventsOn() {
        clock.set(Instant.parse("2026-12-25T12:00:00Z"));
        join();
        assertTrue(plain(player.nextComponentMessage()).contains("Nativity of Christ"));
        assertTrue(plain(player.nextComponentMessage()).contains("15 virtue"));
        drain();

        config.set("features.feast-events", false);
        join();
        assertTrue(plain(player.nextComponentMessage()).contains("Nativity of Christ"));
        assertNull(player.nextComponentMessage());
    }

    @Test
    void feastCapDefaultsAndNeverFallsBelowTheDailyCap() {
        assertEquals(15, settings().virtue().balance().feastDailyGainCap());
        assertEquals(OptionalInt.of(15), settings().virtue().balance().raisedCap());
        config.set("virtue.daily-gain-cap", 20);
        assertEquals(20, settings().virtue().balance().feastDailyGainCap());
        assertEquals(OptionalInt.empty(), settings().virtue().balance().raisedCap());
        config.set("virtue.feast-daily-gain-cap", 5);
        assertEquals(20, settings().virtue().balance().feastDailyGainCap());
    }

    private void join() {
        var listener = new CalendarJoinListener(plugin, () -> calendar, this::settings, this::raisedCap, view());
        listener.onJoin(new PlayerJoinEvent(player, (Component) null));
        server.getScheduler().performTicks(40);
    }

    private void assertBellRang() {
        assertEquals(1, player.getHeardSounds().size());
        var heard = player.getHeardSounds().getFirst();
        assertTrue(heard.getSound().contains("block.bell.use"), heard.getSound());
        assertEquals(1f, heard.getPitch());
    }

    private FeastAnnouncer announcer() {
        return new FeastAnnouncer(() -> calendar, this::settings, this::raisedCap, server, view());
    }

    private CalendarView view() {
        return new ChatCalendarView(messages, new Sounds(() -> settings().sounds()));
    }

    private OptionalInt raisedCap() {
        return settings().virtue().balance().raisedCap();
    }

    private Settings settings() {
        return Settings.load(config, Logger.getLogger("test"));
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

        void set(Instant instant) {
            now = instant;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        /** A view in {@code zone} that still follows this clock's instant. */
        @Override
        public Clock withZone(ZoneId zone) {
            MutableClock self = this;
            return new Clock() {
                @Override
                public ZoneId getZone() {
                    return zone;
                }

                @Override
                public Clock withZone(ZoneId z) {
                    return self.withZone(z);
                }

                @Override
                public Instant instant() {
                    return self.instant();
                }
            };
        }

        @Override
        public Instant instant() {
            return now;
        }
    }
}
