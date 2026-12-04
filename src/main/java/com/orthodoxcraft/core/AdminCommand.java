package com.orthodoxcraft.core;

import com.orthodoxcraft.OrthodoxCraft;
import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import org.bukkit.entity.Player;

/** {@code /oc reload}, {@code /oc version} and {@code /oc priest [remove]}. */
public final class AdminCommand implements BasicCommand {

    /** How far {@code /oc priest remove} looks. */
    static final double REMOVE_RADIUS = 5;

    private final OrthodoxCraft plugin;

    public AdminCommand(OrthodoxCraft plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(CommandSourceStack source, String[] args) {
        var sender = source.getSender();
        var msg = plugin.messages();
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            plugin.reload();
            msg.send(sender, "admin.reloaded");
        } else if (args.length == 1 && args[0].equalsIgnoreCase("version")) {
            msg.send(
                    sender,
                    "admin.version",
                    Messages.arg("version", plugin.getPluginMeta().getVersion()));
        } else if (args.length >= 1 && args.length <= 2 && args[0].equalsIgnoreCase("priest")) {
            Player p = Actors.player(source);
            if (p == null) {
                msg.send(sender, "general.players-only");
            } else if (args.length == 1) {
                plugin.priests().spawn(p.getLocation(), msg.get("priest.name"), msg.get("priest.description"));
                msg.send(p, "admin.priest-placed");
            } else if (args[1].equalsIgnoreCase("remove")) {
                plugin.priests()
                        .nearest(p.getLocation(), REMOVE_RADIUS)
                        .ifPresentOrElse(
                                e -> {
                                    e.remove();
                                    msg.send(p, "admin.priest-removed");
                                },
                                () -> msg.send(p, "admin.priest-none"));
            } else {
                msg.send(sender, "admin.usage");
            }
        } else {
            msg.send(sender, "admin.usage");
        }
    }

    @Override
    public Collection<String> suggest(CommandSourceStack source, String[] args) {
        List<String> options;
        if (args.length <= 1) options = List.of("reload", "version", "priest");
        else if (args.length == 2 && args[0].equalsIgnoreCase("priest")) options = List.of("remove");
        else return List.of();
        String prefix = args.length == 0 ? "" : args[args.length - 1].toLowerCase(Locale.ROOT);
        return options.stream().filter(s -> s.startsWith(prefix)).toList();
    }

    @Override
    public String permission() {
        return "orthodoxcraft.admin";
    }
}
