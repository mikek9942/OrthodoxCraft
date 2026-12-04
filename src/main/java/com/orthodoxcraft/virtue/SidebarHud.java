package com.orthodoxcraft.virtue;

import static com.orthodoxcraft.core.Messages.arg;

import com.orthodoxcraft.core.Messages;
import io.papermc.paper.scoreboard.numbers.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Score;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

/**
 * A sidebar on a private scoreboard. The player is moved to it on the first show; later shows update the lines in
 * place. If the player is on another plugin's scoreboard at the first show, or is moved to one later, the sidebar is
 * suspended rather than taking the screen, until {@link #hide} (a rejoin). {@link #restart} (a new {@code /virtue hud})
 * takes the screen regardless. Only teams are copied from the player's previous scoreboard, so name colours and nametag
 * rules keep working; its other objectives are not shown while the sidebar is.
 */
final class SidebarHud implements HudRenderer {

    /**
     * Test seam: the Paper-only scoreboard calls, which MockBukkit lacks. Production uses {@link #PAPER}; tests pass an
     * implementation that records the line text instead.
     */
    interface ScoreText {
        /** Hides the red score numbers. */
        void hideNumbers(Objective o);

        void name(Score score, Component text);

        ScoreText PAPER = new ScoreText() {
            @Override
            public void hideNumbers(Objective o) {
                o.numberFormat(NumberFormat.blank());
            }

            @Override
            public void name(Score score, Component text) {
                score.customName(text);
            }
        };
    }

    private static final String OBJECTIVE = "oc-virtue";
    private static final int MAX_LINES = 4;

    private record Claim(Scoreboard board, Objective objective, Scoreboard previous) {}

    private final Messages messages;
    private final ScoreText text;
    private final Map<UUID, Claim> claims = new HashMap<>();
    private final Set<UUID> suspended = new HashSet<>();
    private final Set<UUID> forced = new HashSet<>();

    SidebarHud(Messages messages, ScoreText text) {
        this.messages = messages;
        this.text = text;
    }

    @Override
    public void show(Player p, VirtueStatus status) {
        UUID id = p.getUniqueId();
        if (suspended.contains(id)) return;
        Claim c = claims.get(id);
        if (c != null && p.getScoreboard() != c.board()) {
            claims.remove(id);
            suspended.add(id);
            return;
        }
        boolean fresh = c == null;
        if (fresh
                && !forced.remove(id)
                && p.getScoreboard() != Bukkit.getScoreboardManager().getMainScoreboard()) {
            suspended.add(id);
            return;
        }
        if (fresh) {
            Scoreboard board = Bukkit.getScoreboardManager().getNewScoreboard();
            Objective o = board.registerNewObjective(OBJECTIVE, Criteria.DUMMY, messages.get("display.sidebar-title"));
            o.setDisplaySlot(DisplaySlot.SIDEBAR);
            text.hideNumbers(o);
            c = new Claim(board, o, p.getScoreboard());
            claims.put(id, c);
        }
        copyTeams(c.previous(), c.board());
        c.objective().displayName(messages.get("display.sidebar-title"));
        writeLines(c.objective(), lines(status));
        if (fresh) p.setScoreboard(c.board());
    }

    @Override
    public void hide(Player p) {
        forced.remove(p.getUniqueId());
        suspended.remove(p.getUniqueId());
        Claim c = claims.remove(p.getUniqueId());
        if (c != null && p.getScoreboard() == c.board()) p.setScoreboard(c.previous());
    }

    /** Hides, then takes the screen on the next show even from another plugin's scoreboard. */
    @Override
    public void restart(Player p) {
        hide(p);
        forced.add(p.getUniqueId());
    }

    private void writeLines(Objective o, List<Component> lines) {
        for (int i = 0; i < MAX_LINES; i++) {
            var score = o.getScore("line" + i);
            if (i < lines.size()) {
                score.setScore(lines.size() - i);
                text.name(score, lines.get(i));
            } else if (score.isScoreSet()) {
                score.resetScore();
            }
        }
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

    /**
     * Makes {@code to}'s teams match {@code from}'s: names, prefixes, colours, options and entries. Only what differs is
     * set, since every setter is sent to the client.
     */
    static void copyTeams(Scoreboard from, Scoreboard to) {
        for (Team old : Set.copyOf(to.getTeams())) {
            if (from.getTeam(old.getName()) == null) old.unregister();
        }
        for (Team src : from.getTeams()) {
            Team dst = to.getTeam(src.getName());
            if (dst == null) dst = to.registerNewTeam(src.getName());
            if (!src.displayName().equals(dst.displayName())) dst.displayName(src.displayName());
            if (!src.prefix().equals(dst.prefix())) dst.prefix(src.prefix());
            if (!src.suffix().equals(dst.suffix())) dst.suffix(src.suffix());
            if (src.hasColor() && src.color() instanceof NamedTextColor color) {
                if (!dst.hasColor() || !color.equals(dst.color())) dst.color(color);
            } else if (dst.hasColor()) {
                dst.color(null);
            }
            if (dst.allowFriendlyFire() != src.allowFriendlyFire()) dst.setAllowFriendlyFire(src.allowFriendlyFire());
            if (dst.canSeeFriendlyInvisibles() != src.canSeeFriendlyInvisibles()) {
                dst.setCanSeeFriendlyInvisibles(src.canSeeFriendlyInvisibles());
            }
            for (Team.Option option : Team.Option.values()) {
                Team.OptionStatus status = src.getOption(option);
                if (status != null && status != dst.getOption(option)) dst.setOption(option, status);
            }
            Set<String> entries = src.getEntries();
            for (String e : Set.copyOf(dst.getEntries())) {
                if (!entries.contains(e)) dst.removeEntry(e);
            }
            for (String e : entries) {
                if (!dst.hasEntry(e)) dst.addEntry(e);
            }
        }
    }
}
