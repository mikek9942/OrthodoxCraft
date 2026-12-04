package com.orthodoxcraft.virtue;

import static com.orthodoxcraft.core.Messages.arg;

import com.orthodoxcraft.core.Messages;
import io.papermc.paper.scoreboard.numbers.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;

/**
 * Vanilla display: score and title in the tab list footer, title after the name in the tab list (seen by everyone),
 * and an optional HUD: a sidebar on a per-player scoreboard, or a boss bar. Main thread only.
 */
public final class TabVirtueDisplay implements VirtueDisplay {

    private static final String OBJECTIVE = "oc-virtue";

    private final Messages messages;
    private final Map<UUID, Scoreboard> sidebars = new HashMap<>();
    private final Map<UUID, BossBar> bars = new HashMap<>();

    public TabVirtueDisplay(Messages messages) {
        this.messages = messages;
    }

    @Override
    public void show(Player p, VirtueStatus status, HudMode hud) {
        VirtueSnapshot v = status.virtue();
        p.sendPlayerListFooter(
                messages.get("display.footer", arg("title", v.title().name()), arg("score", v.score())));
        p.playerListName(messages.get(
                "display.list-name",
                arg("player", p.getName()),
                arg("title", v.title().name())));
        if (hud == HudMode.SIDEBAR) showSidebar(p, status);
        else hideSidebar(p);
        if (hud == HudMode.BAR) showBar(p, status);
        else hideBar(p);
    }

    @Override
    public void clear(Player p) {
        p.sendPlayerListFooter(Component.empty());
        p.playerListName(null);
        hideSidebar(p);
        hideBar(p);
    }

    private void showBar(Player p, VirtueStatus status) {
        VirtueSnapshot v = status.virtue();
        Component name = messages.get("display.bar", arg("title", v.title().name()), arg("score", v.score()));
        float progress = (float) status.progress();
        BossBar.Color color = color(v.title());
        BossBar bar = bars.get(p.getUniqueId());
        if (bar == null) {
            bar = BossBar.bossBar(name, progress, color, BossBar.Overlay.PROGRESS);
            bars.put(p.getUniqueId(), bar);
            p.showBossBar(bar);
        } else {
            bar.name(name).progress(progress).color(color);
        }
    }

    private static BossBar.Color color(Title t) {
        if (t.luck() > 0) return BossBar.Color.GREEN;
        if (t.luck() < 0) return BossBar.Color.RED;
        return BossBar.Color.WHITE;
    }

    private void hideBar(Player p) {
        BossBar bar = bars.remove(p.getUniqueId());
        if (bar != null) p.hideBossBar(bar);
    }

    private void showSidebar(Player p, VirtueStatus status) {
        Scoreboard board = sidebars.computeIfAbsent(
                p.getUniqueId(), id -> Bukkit.getScoreboardManager().getNewScoreboard());
        Objective old = board.getObjective(OBJECTIVE);
        if (old != null) old.unregister();
        Objective o = board.registerNewObjective(OBJECTIVE, Criteria.DUMMY, messages.get("display.sidebar-title"));
        o.setDisplaySlot(DisplaySlot.SIDEBAR);
        o.numberFormat(NumberFormat.blank());
        List<Component> lines = lines(status);
        for (int i = 0; i < lines.size(); i++) {
            var score = o.getScore("line" + i);
            score.setScore(lines.size() - i);
            score.customName(lines.get(i));
        }
        if (p.getScoreboard() != board) p.setScoreboard(board);
    }

    private List<Component> lines(VirtueStatus status) {
        VirtueSnapshot v = status.virtue();
        List<Component> out = new ArrayList<>();
        out.add(messages.get("display.sidebar-name", arg("title", v.title().name())));
        out.add(messages.get("display.sidebar-score", arg("score", v.score())));
        out.add(messages.get(
                "display.sidebar-today", arg("gained", status.gainedToday()), arg("cap", status.dailyCap())));
        Title next = v.next();
        if (next != null) {
            out.add(messages.get("display.sidebar-next", arg("title", next.name()), arg("min", next.min())));
        }
        return out;
    }

    private void hideSidebar(Player p) {
        Scoreboard board = sidebars.remove(p.getUniqueId());
        if (board != null && p.getScoreboard() == board) {
            p.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
        }
    }
}
