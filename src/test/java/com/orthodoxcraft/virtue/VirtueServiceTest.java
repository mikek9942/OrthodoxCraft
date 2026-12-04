package com.orthodoxcraft.virtue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.orthodoxcraft.OrthodoxCraft;
import com.orthodoxcraft.core.Messages;
import com.orthodoxcraft.core.Settings;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.function.Supplier;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.attribute.Attribute;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.scoreboard.DisplaySlot;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

class VirtueServiceTest {

    private ServerMock server;
    private OrthodoxCraft plugin;
    private PlayerMock player;
    private MutableClock clock;
    private VirtueService virtue;

    @org.junit.jupiter.api.io.TempDir
    java.io.File dataDir;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(OrthodoxCraft.class);
        player = server.addPlayer();
        clock = new MutableClock();
        Supplier<Settings> settings = () -> Settings.load(new YamlConfiguration(), plugin.getLogger());
        virtue = new VirtueService(
                settings,
                new PdcVirtueStore(plugin),
                messages(),
                new ChatVirtueView(messages()),
                new AttributeVirtueEffects(plugin),
                new TabVirtueDisplay(messages()),
                index(),
                clock);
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
        String chat = net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText()
                .serialize(player.nextComponentMessage());
        assertTrue(chat.contains("Pious"), chat);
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
        var feast = new VirtueService(
                () -> Settings.load(new YamlConfiguration(), plugin.getLogger()),
                new PdcVirtueStore(plugin),
                messages(),
                new ChatVirtueView(messages()),
                new AttributeVirtueEffects(plugin),
                new TabVirtueDisplay(messages()),
                index(),
                clock,
                day -> day.equals(java.time.LocalDate.of(2026, 12, 1)));
        for (int i = 0; i < 10; i++) feast.deed(player, Deed.PRAY);
        assertEquals(15, feast.score(player));
        assertEquals(15, feast.status(player).dailyCap());
        clock.advance(Duration.ofDays(1));
        assertEquals(10, feast.status(player).dailyCap());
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

    private static String plain(net.kyori.adventure.text.Component c) {
        return c == null ? "" : PlainTextComponentSerializer.plainText().serialize(c);
    }

    @Test
    void indexFollowsScoreChangesAndFindsByName() {
        virtue.deed(player, Deed.PRAY);
        var entry = virtue.find(player.getName().toUpperCase()).orElseThrow();
        assertEquals(player.getUniqueId(), entry.id());
        assertEquals(2, entry.score());
        virtue.setScore(player, -40);
        assertEquals(-40, virtue.find(player.getName()).orElseThrow().score());
        assertEquals(java.util.Optional.empty(), virtue.find("nobody"));
    }

    @Test
    void indexSurvivesARestart() {
        virtue.setScore(player, 70);
        virtue.saveIndex();
        var reloaded = index();
        assertEquals(70, reloaded.byId(player.getUniqueId()).orElseThrow().score());
        assertEquals(player.getName(), reloaded.top(10).getFirst().name());
    }

    private ScoreIndex index() {
        return new YamlScoreIndex(new java.io.File(dataDir, "scores.yml"), plugin.getLogger());
    }

    private double maxHealth() {
        return player.getAttribute(Attribute.MAX_HEALTH).getValue();
    }

    @Test
    void cooldownBlocksUntilItExpires() {
        assertEquals(0, virtue.tryCooldown(player, Cooldown.PRAY));
        clock.advance(Duration.ofSeconds(100));
        assertEquals(200, virtue.tryCooldown(player, Cooldown.PRAY));
        clock.advance(Duration.ofSeconds(200));
        assertEquals(0, virtue.tryCooldown(player, Cooldown.PRAY));
    }

    @Test
    void cooldownIsStoredOnThePlayerSoItSurvivesRestarts() {
        virtue.tryCooldown(player, Cooldown.CONFESS);
        var fresh = new VirtueService(
                () -> Settings.load(new YamlConfiguration(), plugin.getLogger()),
                new PdcVirtueStore(plugin),
                messages(),
                new ChatVirtueView(messages()),
                new AttributeVirtueEffects(plugin),
                new TabVirtueDisplay(messages()),
                index(),
                clock);
        assertTrue(fresh.tryCooldown(player, Cooldown.CONFESS) > 0);
    }

    private Messages messages() {
        return new Messages(plugin);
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
        public Clock withZone(java.time.ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }
    }
}
