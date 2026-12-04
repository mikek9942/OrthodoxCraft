package com.orthodoxcraft.virtue;

import static com.orthodoxcraft.core.Messages.arg;

import com.orthodoxcraft.Settings;
import com.orthodoxcraft.core.Feature;
import com.orthodoxcraft.core.Messages;
import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import org.bukkit.Server;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/** {@code /virtue [player]}, {@code /virtue top}, {@code /virtue hud [mode]} and {@code /virtue set <player> <score>}. */
public final class VirtueCommand implements BasicCommand {

    private static final String ADMIN = "orthodoxcraft.admin";
    /** Players listed by {@code /virtue top}. */
    public static final int TOP = 10;

    private final VirtueService virtue;
    private final ScoreLookup scores;
    private final Messages msg;
    private final Supplier<Settings> settings;
    private final Server server;

    public VirtueCommand(
            VirtueService virtue, ScoreLookup scores, Messages msg, Supplier<Settings> settings, Server server) {
        this.virtue = virtue;
        this.scores = scores;
        this.msg = msg;
        this.settings = settings;
        this.server = server;
    }

    @Override
    public void execute(CommandSourceStack source, String[] args) {
        CommandSender sender = source.getSender();

        if (args.length == 1 && args[0].equalsIgnoreCase("top")) {
            top(sender);
            return;
        }

        if (args.length >= 1 && args[0].equalsIgnoreCase("hud")) {
            hud(sender, args);
            return;
        }

        if (args.length >= 1 && args[0].equalsIgnoreCase("set")) {
            if (!sender.hasPermission(ADMIN)) {
                msg.send(sender, "general.no-permission");
                return;
            }
            if (args.length != 3) {
                msg.send(sender, "virtue.usage-set");
                return;
            }
            Player target = server.getPlayerExact(args[1]);
            if (target == null) {
                msg.send(sender, "general.player-not-online");
                return;
            }
            try {
                virtue.setScore(target, Integer.parseInt(args[2]));
            } catch (NumberFormatException e) {
                msg.send(sender, "virtue.not-a-number", arg("value", args[2]));
                return;
            }
            show(sender, target);
            return;
        }

        Player target;
        if (args.length >= 1) {
            target = server.getPlayerExact(args[0]);
            if (target == null) {
                showOffline(sender, args[0]);
                return;
            }
        } else if (sender instanceof Player p) {
            target = p;
        } else {
            msg.send(sender, "virtue.usage", arg("modes", HudMode.usage()));
            return;
        }
        show(sender, target);
    }

    private void hud(CommandSender sender, String[] args) {
        if (args.length > 2) {
            msg.send(sender, "virtue.usage-hud", arg("modes", HudMode.usage()));
            return;
        }
        if (!(sender instanceof Player p)) {
            msg.send(sender, "general.players-only");
            return;
        }
        HudResult result;
        if (args.length == 1) {
            result = virtue.toggleHud(p);
        } else {
            HudMode mode = HudMode.parse(args[1]);
            if (mode == null) {
                msg.send(p, "virtue.usage-hud", arg("modes", HudMode.usage()));
                return;
            }
            result = virtue.setHud(p, mode);
        }
        switch (result) {
            case HudResult.Changed(HudMode mode) -> msg.send(p, "virtue.hud-" + mode.key());
            case HudResult.Disabled() -> msg.send(p, "general.feature-disabled");
        }
    }

    private void show(CommandSender to, Player target) {
        VirtueSnapshot v = virtue.snapshot(target);
        msg.send(
                to,
                "virtue.show",
                arg("player", target.getName()),
                arg("title", v.title().name()),
                arg("score", v.score()));
        if (settings.get().enabled(Feature.VIRTUE_EFFECTS)) {
            msg.send(to, "virtue.show-effects", arg("effects", effects(v.title())));
        }
        Title next = v.next();
        if (next != null) {
            msg.send(to, "virtue.show-next", arg("points", v.pointsToNext()), arg("title", next.name()));
        }
    }

    /** From the score index: score and title only, since effects apply to online players. */
    private void showOffline(CommandSender to, String name) {
        var entry = scores.byName(name);
        if (entry.isEmpty()) {
            msg.send(to, "virtue.unknown-player", arg("player", name));
            return;
        }
        VirtueSnapshot v = virtue.snapshot(entry.get().score());
        msg.send(
                to,
                "virtue.show",
                arg("player", entry.get().name()),
                arg("title", v.title().name()),
                arg("score", v.score()));
    }

    private void top(CommandSender to) {
        List<IndexEntry> top = scores.top(TOP);
        if (top.isEmpty()) {
            msg.send(to, "virtue.top-empty");
            return;
        }
        msg.send(to, "virtue.top-header");
        for (Leaderboard.Ranked r : Leaderboard.ranked(top)) {
            VirtueSnapshot v = virtue.snapshot(r.entry().score());
            msg.send(
                    to,
                    "virtue.top-line",
                    arg("rank", r.rank()),
                    arg("player", r.entry().name()),
                    arg("title", v.title().name()),
                    arg("score", v.score()));
        }
    }

    private Component effects(Title t) {
        if (!t.hasEffects()) return msg.get("effect.none");
        List<Component> parts = new ArrayList<>();
        if (t.hearts() != 0) parts.add(msg.get("effect.hearts", arg("value", signed(t.hearts()))));
        if (t.luck() != 0) parts.add(msg.get("effect.luck", arg("value", signed(t.luck()))));
        return Component.join(JoinConfiguration.commas(true), parts);
    }

    private static String signed(int n) {
        return n > 0 ? "+" + n : String.valueOf(n);
    }

    @Override
    public Collection<String> suggest(CommandSourceStack source, String[] args) {
        List<String> out = new ArrayList<>();
        boolean admin = source.getSender().hasPermission(ADMIN);
        if (args.length <= 1) {
            out.add("top");
            out.add("hud");
            if (admin) out.add("set");
            server.getOnlinePlayers().forEach(p -> out.add(p.getName()));
        } else if (args.length == 2 && args[0].equalsIgnoreCase("hud")) {
            for (HudMode m : HudMode.values()) out.add(m.key());
        } else if (args.length == 2 && admin && args[0].equalsIgnoreCase("set")) {
            server.getOnlinePlayers().forEach(p -> out.add(p.getName()));
        }
        String prefix = args.length == 0 ? "" : args[args.length - 1].toLowerCase(Locale.ROOT);
        out.removeIf(s -> !s.toLowerCase(Locale.ROOT).startsWith(prefix));
        return out;
    }
}
