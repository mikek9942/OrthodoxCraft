package com.orthodoxcraft.virtue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.orthodoxcraft.OrthodoxCraft;
import com.orthodoxcraft.core.Messages;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Score;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

class SidebarHudTest {

    /** Team and scoreboard calls that change something the client sees. */
    private static final Set<String> SETTERS = Set.of(
            "displayName",
            "prefix",
            "suffix",
            "color",
            "setAllowFriendlyFire",
            "setCanSeeFriendlyInvisibles",
            "setOption",
            "addEntry",
            "addEntries",
            "removeEntry",
            "removeEntries",
            "unregister",
            "registerNewTeam");

    private ServerMock server;
    private PlayerMock player;
    private SidebarHud hud;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        OrthodoxCraft plugin = MockBukkit.load(OrthodoxCraft.class);
        player = server.addPlayer();
        hud = new SidebarHud(new Messages(plugin), new SidebarHud.ScoreText() {
            @Override
            public void hideNumbers(Objective o) {}

            @Override
            public void name(Score score, Component text) {}
        });
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void anIdenticalSecondCopyChangesNothing() {
        Scoreboard from = server.getScoreboardManager().getNewScoreboard();
        Team red = from.registerNewTeam("red");
        red.color(NamedTextColor.RED);
        red.prefix(Component.text("[R] "));
        red.suffix(Component.text(" *"));
        red.displayName(Component.text("Reds"));
        red.setAllowFriendlyFire(false);
        red.setCanSeeFriendlyInvisibles(false);
        red.setOption(Team.Option.NAME_TAG_VISIBILITY, Team.OptionStatus.FOR_OTHER_TEAMS);
        red.addEntry(player.getName());
        from.registerNewTeam("blue").color(NamedTextColor.BLUE);

        List<String> calls = new ArrayList<>();
        Scoreboard to = recording(server.getScoreboardManager().getNewScoreboard(), calls);
        SidebarHud.copyTeams(from, to);
        assertTrue(calls.contains("registerNewTeam"), calls.toString());
        assertEquals(NamedTextColor.RED, to.getTeam("red").color());
        assertTrue(to.getTeam("red").hasEntry(player.getName()));

        calls.clear();
        SidebarHud.copyTeams(from, to);
        assertEquals(List.of(), calls);
    }

    @Test
    void anotherPluginsScoreboardAtTheFirstShowSuspendsTheSidebar() {
        Scoreboard other = server.getScoreboardManager().getNewScoreboard();
        player.setScoreboard(other);
        hud.show(player, status());
        assertSame(other, player.getScoreboard());
        hud.show(player, status());
        assertSame(other, player.getScoreboard());

        hud.restart(player); // /virtue hud sidebar
        hud.show(player, status());
        assertNotSame(other, player.getScoreboard());
        assertNotNull(player.getScoreboard().getObjective(DisplaySlot.SIDEBAR));
        hud.hide(player);
        assertSame(other, player.getScoreboard());

        hud.show(player, status()); // a rejoin: suspended again
        assertSame(other, player.getScoreboard());
    }

    @Test
    void theMainScoreboardIsClaimedAtTheFirstShow() {
        var main = server.getScoreboardManager().getMainScoreboard();
        hud.show(player, status());
        assertNotSame(main, player.getScoreboard());
        hud.hide(player);
        assertSame(main, player.getScoreboard());
    }

    private static VirtueStatus status() {
        Title t = new Title(0, "Plain");
        return new VirtueStatus(new VirtueSnapshot(0, t, null), 0, 10, 0);
    }

    /** Wraps {@code board} (and its teams) so every setter call is named in {@code calls}. */
    private static Scoreboard recording(Scoreboard board, List<String> calls) {
        return proxy(Scoreboard.class, board, calls);
    }

    private static <T> T proxy(Class<T> type, T real, List<String> calls) {
        InvocationHandler h = (self, method, args) -> {
            String name = method.getName();
            if (SETTERS.contains(name) && args != null && args.length > 0 || name.equals("unregister")) {
                calls.add(name);
            }
            Object out;
            try {
                out = method.invoke(real, args);
            } catch (InvocationTargetException e) {
                throw e.getCause();
            }
            return out instanceof Team t ? proxy(Team.class, t, calls) : out;
        };
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, h));
    }
}
