package com.orthodoxcraft.virtue;

import static com.orthodoxcraft.core.Messages.arg;

import com.orthodoxcraft.core.Messages;
import io.papermc.paper.scoreboard.numbers.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;

/**
 * Vanilla display: score and title in the tab list footer, title after the name in the tab list (seen by everyone),
 * and an optional sidebar on a per-player scoreboard. Main thread only.
 */
public final class TabVirtueDisplay implements VirtueDisplay {

    private static final String OBJECTIVE = "oc-virtue";

    private final Messages messages;
    private final Map<UUID, Scoreboard> sidebars = new HashMap<>();

    public TabVirtueDisplay(Messages messages) {
        this.messages = messages;
    }

    @Override
    public void show(Player p, VirtueStatus status, boolean sidebar) {
        VirtueSnapshot v = status.virtue();
        p.sendPlayerListFooter(
                messages.get("display.footer", arg("title", v.title().name()), arg("score", v.score())));
        p.playerListName(messages.get(
                "display.list-name",
                arg("player", p.getName()),
                arg("title", v.title().name())));
        if (sidebar) showSidebar(p, status);
        else hideSidebar(p);
    }

    @Override
    public void clear(Player p) {
        p.sendPlayerListFooter(Component.empty());
        p.playerListName(null);
        hideSidebar(p);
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
