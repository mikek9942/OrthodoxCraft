package com.orthodoxcraft.virtue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.orthodoxcraft.OrthodoxCraft;
import com.orthodoxcraft.Settings;
import com.orthodoxcraft.core.Messages;
import java.io.File;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Predicate;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.attribute.Attribute;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.event.HandlerList;
import org.bukkit.scoreboard.DisplaySlot;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

class VirtueServiceTest {

    private static final LocalDate FEAST = LocalDate.of(2026, 12, 1);

    private ServerMock server;
    private OrthodoxCraft plugin;
    private PlayerMock player;
    private MutableClock clock;
    private ScoreIndex index;
    private VirtueService virtue;

    @TempDir
    File dataDir;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(OrthodoxCraft.class);
        // Only this test's service acts on the player, not the plugin's own join listener.
        HandlerList.unregisterAll(plugin);
        player = server.addPlayer();
        clock = new MutableClock();
        index = index();
        virtue = service(index, clock, day -> false);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void deedAddsConfiguredPoints() {
        virtue.deed(player, Deed.PRAY);
        virtue.deed(player, Deed.KILL_VILLAGER);
        assertEquals(Deed.PRAY.defaultPoints() + Deed.KILL_VILLAGER.defaultPoints(), virtue.score(player));
    }

    @Test
    void crossingAThresholdAnnouncesTheNewTitle() {
        virtue.setScore(player, 24);
        virtue.deed(player, Deed.PRAY);
        String chat = plain(player.nextComponentMessage());
        assertTrue(chat.contains("Pious"), chat);
    }

    @Test
    void settingTheScoreAnnouncesANewTitle() {
        virtue.setScore(player, 30);
        String chat = plain(player.nextComponentMessage());
        assertTrue(chat.contains("Pious"), chat);
        virtue.setScore(player, 31);
        assertNull(player.nextComponentMessage());
    }

    @Test
    void gainsStopAtTheDailyCapAndResetNextDay() {
        for (int i = 0; i < 6; i++) virtue.deed(player, Deed.PRAY);
        assertEquals(10, virtue.score(player));
        virtue.deed(player, Deed.KILL_VILLAGER);
        assertEquals(0, virtue.score(player)); // losses are never capped
        virtue.deed(player, Deed.PRAY);
        assertEquals(0, virtue.score(player)); // still capped today
        clock.advance(Duration.ofDays(1));
        virtue.deed(player, Deed.PRAY);
        assertEquals(2, virtue.score(player));
    }

    @Test
    void greatFeastsRaiseTheDailyCap() {
        var feast = service(index(), clock, FEAST::equals);
        for (int i = 0; i < 10; i++) feast.deed(player, Deed.PRAY);
        assertEquals(15, feast.score(player));
        assertEquals(15, feast.status(player).dailyCap());
        clock.advance(Duration.ofDays(1));
        assertEquals(10, feast.status(player).dailyCap());
    }

    /** The last deed of a feast, a millisecond before midnight: the clock passes midnight while it runs. */
    @Test
    void aDeedReadsTheDateOnce() {
        var ticking = new TickingClock(lastMilliOf(FEAST));
        var feast = service(index, ticking, FEAST::equals);
        for (int i = 0; i < 5; i++) feast.deed(player, Deed.PRAY);
        assertEquals(10, feast.score(player));
        ticking.ticking = true;
        feast.deed(player, Deed.PRAY);
        assertEquals(12, feast.score(player)); // the feast's cap, not the next day's
    }

    @Test
    void statusReadsTheDateOnce() {
        var ticking = new TickingClock(lastMilliOf(FEAST));
        var feast = service(index, ticking, FEAST::equals);
        for (int i = 0; i < 5; i++) feast.deed(player, Deed.PRAY);
        ticking.ticking = true;
        VirtueStatus status = feast.status(player);
        assertEquals(10, status.gainedToday());
        assertEquals(15, status.dailyCap());
    }

    @Test
    void publishedStatusFollowsChangesAndQuits() {
        virtue.setScore(player, 30);
        assertEquals(
                30,
                virtue.published(player.getUniqueId()).orElseThrow().virtue().score());
        virtue.deed(player, Deed.PRAY);
        assertEquals(
                32,
                virtue.published(player.getUniqueId()).orElseThrow().virtue().score());
        virtue.quit(player);
        assertTrue(virtue.published(player.getUniqueId()).isEmpty());
    }

    @Test
    void titleEffectsFollowTheScore() {
        double base = maxHealth();
        virtue.setScore(player, 95);
        assertEquals(base + 4, maxHealth());
        virtue.setScore(player, -95);
        assertEquals(base - 4, maxHealth());
        assertTrue(player.getHealth() <= maxHealth());
        virtue.setScore(player, 0);
        assertEquals(base, maxHealth());
    }

    @Test
    void scoresAreClampedToTheRange() {
        virtue.setScore(player, 500);
        assertEquals(100, virtue.score(player));
    }

    @Test
    void tabListNameShowsTheTitle() {
        // MockBukkit doesn't keep the tab footer; that's checked in game.
        virtue.setScore(player, 30);
        assertTrue(plain(player.playerListName()).endsWith("[Pious]"), plain(player.playerListName()));
        virtue.setScore(player, 60);
        assertTrue(plain(player.playerListName()).endsWith("[Righteous]"), plain(player.playerListName()));
    }

    @Test
    void hudTogglesBetweenOffAndTheSidebar() {
        var main = server.getScoreboardManager().getMainScoreboard();
        assertEquals(HudMode.SIDEBAR, virtue.toggleHud(player));
        assertNotSame(main, player.getScoreboard());
        assertNotNull(player.getScoreboard().getObjective(DisplaySlot.SIDEBAR));
        assertEquals(HudMode.OFF, virtue.toggleHud(player));
        assertSame(main, player.getScoreboard());
    }

    @Test
    void barModeShowsABossBarInsteadOfTheSidebar() {
        var main = server.getScoreboardManager().getMainScoreboard();
        virtue.setScore(player, 30);
        virtue.setHud(player, HudMode.SIDEBAR);
        virtue.setHud(player, HudMode.BAR);
        assertSame(main, player.getScoreboard());
        assertEquals(1, player.getBossBars().size());
        BossBar bar = player.getBossBars().iterator().next();
        assertTrue(plain(bar.name()).contains("Pious"), plain(bar.name()));
        assertEquals(BossBar.Color.GREEN, bar.color());
        assertEquals(5f / 35f, bar.progress(), 1e-6);

        virtue.setScore(player, -30);
        assertEquals(1, player.getBossBars().size());
        assertEquals(BossBar.Color.RED, bar.color());

        assertEquals(HudMode.OFF, virtue.toggleHud(player));
        assertTrue(player.getBossBars().isEmpty());
    }

    @Test
    void clearRemovesTheDisplay() {
        virtue.setHud(player, HudMode.BAR);
        virtue.clearDisplay(player);
        assertFalse(plain(player.playerListName()).contains("["));
        assertTrue(player.getBossBars().isEmpty());
        assertSame(server.getScoreboardManager().getMainScoreboard(), player.getScoreboard());
    }

    @Test
    void indexFollowsScoreChangesAndFindsByName() {
        virtue.deed(player, Deed.PRAY);
        var entry = index.byName(player.getName().toUpperCase(Locale.ROOT)).orElseThrow();
        assertEquals(player.getUniqueId(), entry.id());
        assertEquals(2, entry.score());
        virtue.setScore(player, -40);
        assertEquals(-40, index.byName(player.getName()).orElseThrow().score());
        assertEquals(Optional.empty(), index.byName("nobody"));
    }

    @Test
    void indexSurvivesARestart() {
        virtue.setScore(player, 70);
        index.flush();
        var reloaded = index();
        assertEquals(70, reloaded.byId(player.getUniqueId()).orElseThrow().score());
        assertEquals(player.getName(), reloaded.top(10).getFirst().name());
    }

    private VirtueService service(ScoreIndex index, Clock clock, Predicate<LocalDate> feastDay) {
        return new VirtueService(
                () -> Settings.load(new YamlConfiguration(), plugin.getLogger()),
                new PdcVirtueStore(plugin),
                new ChatVirtueView(messages()),
                new AttributeVirtueEffects(plugin),
                new TabVirtueDisplay(messages()),
                index,
                clock,
                feastDay);
    }

    private ScoreIndex index() {
        return new YamlScoreIndex(new File(dataDir, "scores.yml"), plugin.getLogger(), clock);
    }

    private Instant lastMilliOf(LocalDate day) {
        ZoneId zone = Settings.load(new YamlConfiguration(), plugin.getLogger()).zone();
        return day.plusDays(1).atStartOfDay(zone).toInstant().minusMillis(1);
    }

    private static String plain(Component c) {
        return c == null ? "" : PlainTextComponentSerializer.plainText().serialize(c);
    }

    private double maxHealth() {
        return player.getAttribute(Attribute.MAX_HEALTH).getValue();
    }

    private Messages messages() {
        return new Messages(plugin);
    }

    /** Once {@code ticking}, moves forward a millisecond after every read. */
    private static final class TickingClock extends Clock {
        private Instant now;
        boolean ticking;

        TickingClock(Instant start) {
            now = start;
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
            Instant t = now;
            if (ticking) now = now.plusMillis(1);
            return t;
        }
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
