package com.orthodoxcraft.virtue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.orthodoxcraft.OrthodoxCraft;
import com.orthodoxcraft.Settings;
import com.orthodoxcraft.core.Messages;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.function.Supplier;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.attribute.Attribute;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Score;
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
    private final YamlConfiguration config = new YamlConfiguration();
    private final java.util.Map<String, Component> lines = new java.util.HashMap<>();

    @org.junit.jupiter.api.io.TempDir
    java.io.File dataDir;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(OrthodoxCraft.class);
        player = server.addPlayer();
        clock = new MutableClock();
        Supplier<Settings> settings = () -> Settings.load(config, plugin.getLogger());
        virtue = new VirtueService(
                settings,
                new PdcVirtueStore(plugin),
                messages(),
                new ChatVirtueView(messages()),
                new AttributeVirtueEffects(plugin),
                display(),
                index(),
                clock,
                day -> false);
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
                display(),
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
        assertEquals(new HudResult.Changed(HudMode.SIDEBAR), virtue.toggleHud(player));
        assertNotSame(main, player.getScoreboard());
        assertNotNull(player.getScoreboard().getObjective(DisplaySlot.SIDEBAR));
        assertEquals(new HudResult.Changed(HudMode.OFF), virtue.toggleHud(player));
        assertSame(main, player.getScoreboard());
    }

    @Test
    void displayOffLeavesOtherPluginsTabNamesAlone() {
        config.set("features.virtue-display", false);
        Component nick = Component.text("~Nick");
        player.playerListName(nick);
        virtue.refreshDisplay(player);
        virtue.clearDisplay(player);
        assertEquals(nick, player.playerListName());
    }

    @Test
    void turningTheDisplayOffClearsItOnceThenLeavesTheTabAlone() {
        virtue.setScore(player, 30);
        config.set("features.virtue-display", false);
        virtue.refreshDisplay(player);
        assertFalse(plain(player.playerListName()).contains("["));
        Component nick = Component.text("~Nick");
        player.playerListName(nick);
        virtue.refreshDisplay(player);
        assertEquals(nick, player.playerListName());
    }

    @Test
    void hudIsAPlayerActionThatHonoursTheToggle() {
        config.set("features.virtue-display", false);
        assertEquals(new HudResult.Disabled(), virtue.setHud(player, HudMode.SIDEBAR));
        assertEquals(new HudResult.Disabled(), virtue.toggleHud(player));
        assertEquals(HudMode.OFF, virtue.hud(player));
        assertSame(server.getScoreboardManager().getMainScoreboard(), player.getScoreboard());
    }

    @Test
    void sidebarUpdatesInPlace() {
        virtue.setHud(player, HudMode.SIDEBAR);
        var board = player.getScoreboard();
        var objective = board.getObjective(DisplaySlot.SIDEBAR);
        virtue.setScore(player, 30);
        virtue.refreshDisplay(player);
        assertSame(board, player.getScoreboard());
        assertSame(objective, board.getObjective(DisplaySlot.SIDEBAR));
        assertTrue(plain(lines.get("line0")).contains("Pious"), plain(lines.get("line0")));
    }

    @Test
    void sidebarDoesNotTakeBackAnotherPluginsScoreboard() {
        virtue.setHud(player, HudMode.SIDEBAR);
        var other = server.getScoreboardManager().getNewScoreboard();
        player.setScoreboard(other);
        virtue.refreshDisplay(player);
        assertSame(other, player.getScoreboard());
        virtue.setHud(player, HudMode.OFF);
        assertSame(other, player.getScoreboard());
        virtue.setHud(player, HudMode.SIDEBAR); // asked again: comes back
        assertNotSame(other, player.getScoreboard());
        virtue.setHud(player, HudMode.OFF);
        assertSame(other, player.getScoreboard());
    }

    @Test
    void sidebarKeepsTheMainScoreboardsTeams() {
        var red = server.getScoreboardManager().getMainScoreboard().registerNewTeam("red");
        red.color(NamedTextColor.RED);
        red.prefix(Component.text("[R] "));
        red.addEntry(player.getName());
        virtue.setHud(player, HudMode.SIDEBAR);
        var copy = player.getScoreboard().getTeam("red");
        assertNotNull(copy);
        assertEquals(NamedTextColor.RED, copy.color());
        assertEquals(Component.text("[R] "), copy.prefix());
        assertTrue(copy.hasEntry(player.getName()));

        red.removeEntry(player.getName());
        virtue.refreshDisplay(player);
        assertFalse(copy.hasEntry(player.getName()));
    }

    @Test
    void barColourFollowsTheTitlesEffectsNotJustLuck() {
        assertEquals(BossBar.Color.GREEN, BossBarHud.color(new Title(0, "Hale", 1, 0)));
        assertEquals(BossBar.Color.RED, BossBarHud.color(new Title(0, "Frail", -1, 0)));
        assertEquals(BossBar.Color.WHITE, BossBarHud.color(new Title(0, "Plain")));
        for (Title t : VirtueSettings.DEFAULT_TITLES) {
            var expected = t.luck() > 0 ? BossBar.Color.GREEN : t.luck() < 0 ? BossBar.Color.RED : BossBar.Color.WHITE;
            assertEquals(expected, BossBarHud.color(t), t.name());
        }
    }

    @Test
    void usageListsEveryHudMode() {
        String usage = HudMode.usage();
        for (HudMode m : HudMode.values()) assertTrue(usage.contains(m.key()), usage);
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

        assertEquals(new HudResult.Changed(HudMode.OFF), virtue.toggleHud(player));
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
        var entry =
                virtue.find(player.getName().toUpperCase(java.util.Locale.ROOT)).orElseThrow();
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

    /** MockBukkit lacks number formats and score names; line text is recorded here, the rest checked in game. */
    private TabVirtueDisplay display() {
        return new TabVirtueDisplay(messages(), new SidebarHud.ScoreText() {
            @Override
            public void hideNumbers(Objective o) {}

            @Override
            public void name(Score score, Component text) {
                lines.put(score.getEntry(), text);
            }
        });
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
