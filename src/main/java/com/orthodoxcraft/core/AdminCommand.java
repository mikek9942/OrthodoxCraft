package com.orthodoxcraft.core;

import com.orthodoxcraft.OrthodoxCraft;
import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.util.Collection;
import java.util.List;

/** {@code /oc reload} and {@code /oc version}. */
public final class AdminCommand implements BasicCommand {

    private final OrthodoxCraft plugin;

    public AdminCommand(OrthodoxCraft plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(CommandSourceStack source, String[] args) {
        var sender = source.getSender();
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            plugin.reload();
            plugin.messages().send(sender, "admin.reloaded");
        } else if (args.length == 1 && args[0].equalsIgnoreCase("version")) {
            plugin.messages()
                    .send(
                            sender,
                            "admin.version",
                            Messages.arg("version", plugin.getPluginMeta().getVersion()));
        } else {
            plugin.messages().send(sender, "admin.usage");
        }
    }

    @Override
    public Collection<String> suggest(CommandSourceStack source, String[] args) {
        if (args.length > 1) return List.of();
        String prefix = args.length == 0 ? "" : args[0].toLowerCase();
        return List.of("reload", "version").stream()
                .filter(s -> s.startsWith(prefix))
                .toList();
    }

    @Override
    public String permission() {
        return "orthodoxcraft.admin";
    }
}
