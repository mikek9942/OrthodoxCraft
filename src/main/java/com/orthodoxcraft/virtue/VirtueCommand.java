package com.orthodoxcraft.virtue;

import static com.orthodoxcraft.core.Messages.arg;

import com.orthodoxcraft.OrthodoxCraft;
import com.orthodoxcraft.core.Feature;
import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/** {@code /virtue [player]}, {@code /virtue top}, {@code /virtue hud [mode]} and {@code /virtue set <player> <score>}. */
public final class VirtueCommand implements BasicCommand {

    private static final String ADMIN = "orthodoxcraft.admin";
    private static final int TOP = 10;

    private final OrthodoxCraft plugin;

    public VirtueCommand(OrthodoxCraft plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(CommandSourceStack source, String[] args) {
        CommandSender sender = source.getSender();
        var msg = plugin.messages();

        if (args.length == 1 && args[0].equalsIgnoreCase("top")) {
            top(sender);
            return;
        }

        if (args.length >= 1 && args[0].equalsIgnoreCase("hud")) {
            hud(sender, args);
            return;
        }

        if (args.length >= 1 && args[0].equalsIgnoreCase("set")) {
            if (args.length != 3) {
                msg.send(sender, "virtue.usage-set");
                return;
            }
            if (!sender.hasPermission(ADMIN)) {
                msg.send(sender, "general.no-permission");
                return;
            }
            Player target = plugin.getServer().getPlayerExact(args[1]);
            if (target == null) {
                msg.send(sender, "general.player-not-online");
                return;
            }
            try {
                plugin.virtue().setScore(target, Integer.parseInt(args[2]));
            } catch (NumberFormatException e) {
                msg.send(sender, "virtue.not-a-number", arg("value", args[2]));
                return;
            }
            show(sender, target);
            return;
        }

        Player target;
        if (args.length >= 1) {
            target = plugin.getServer().getPlayerExact(args[0]);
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
        var msg = plugin.messages();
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
            result = plugin.virtue().toggleHud(p);
        } else {
            HudMode mode = HudMode.parse(args[1]);
            if (mode == null) {
                msg.send(p, "virtue.usage-hud", arg("modes", HudMode.usage()));
                return;
            }
            result = plugin.virtue().setHud(p, mode);
        }
        switch (result) {
            case HudResult.Changed(HudMode mode) -> msg.send(p, "virtue.hud-" + mode.key());
            case HudResult.Disabled() -> msg.send(p, "general.feature-disabled");
        }
    }

    private void show(CommandSender to, Player target) {
        var msg = plugin.messages();
        VirtueSnapshot v = plugin.virtue().snapshot(target);
        msg.send(
                to,
                "virtue.show",
                arg("player", target.getName()),
                arg("title", v.title().name()),
                arg("score", v.score()));
        if (plugin.settings().enabled(Feature.VIRTUE_EFFECTS)) {
            msg.send(to, "virtue.show-effects", arg("effects", effects(v.title())));
        }
        Title next = v.next();
        if (next != null) {
            msg.send(to, "virtue.show-next", arg("points", v.pointsToNext()), arg("title", next.name()));
        }
    }

    /** From the score index: score and title only, since effects apply to online players. */
    private void showOffline(CommandSender to, String name) {
        var msg = plugin.messages();
        var entry = plugin.scores().byName(name);
        if (entry.isEmpty()) {
            msg.send(to, "virtue.unknown-player", arg("player", name));
            return;
        }
        VirtueSnapshot v = plugin.virtue().snapshot(entry.get().score());
        msg.send(
                to,
                "virtue.show",
                arg("player", entry.get().name()),
                arg("title", v.title().name()),
                arg("score", v.score()));
    }

    private void top(CommandSender to) {
        var msg = plugin.messages();
        List<IndexEntry> top = plugin.scores().top(TOP);
        if (top.isEmpty()) {
            msg.send(to, "virtue.top-empty");
            return;
        }
        msg.send(to, "virtue.top-header");
        for (Leaderboard.Ranked r : Leaderboard.ranked(top)) {
            VirtueSnapshot v = plugin.virtue().snapshot(r.entry().score());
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
        var msg = plugin.messages();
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
            plugin.getServer().getOnlinePlayers().forEach(p -> out.add(p.getName()));
        } else if (args.length == 2 && args[0].equalsIgnoreCase("hud")) {
            for (HudMode m : HudMode.values()) out.add(m.key());
        } else if (args.length == 2 && admin && args[0].equalsIgnoreCase("set")) {
            plugin.getServer().getOnlinePlayers().forEach(p -> out.add(p.getName()));
        }
        String prefix = args.length == 0 ? "" : args[args.length - 1].toLowerCase(Locale.ROOT);
        out.removeIf(s -> !s.toLowerCase(Locale.ROOT).startsWith(prefix));
        return out;
    }
}
