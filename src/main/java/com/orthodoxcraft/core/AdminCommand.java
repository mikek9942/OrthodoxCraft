package com.orthodoxcraft.core;

import static com.orthodoxcraft.core.Messages.arg;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import org.bukkit.command.CommandSender;

/** {@code /oc}: {@code reload}, {@code version}, and whatever features {@link #register}. */
public final class AdminCommand implements BasicCommand {

    private final Messages messages;
    private final Map<String, AdminSubcommand> subcommands = new LinkedHashMap<>();

    /**
     * {@code reload} runs {@code /oc reload}; {@code version} is the plugin version and {@code configVersion} the
     * server's {@code config-version}.
     */
    public AdminCommand(Messages messages, Runnable reload, Supplier<String> version, IntSupplier configVersion) {
        this.messages = messages;
        register("reload", (source, args) -> {
            if (args.length > 0) {
                usage(source.getSender());
                return;
            }
            reload.run();
            messages.send(source.getSender(), "admin.reloaded");
        });
        register("version", (source, args) -> {
            if (args.length > 0) {
                usage(source.getSender());
                return;
            }
            messages.send(
                    source.getSender(),
                    "admin.version",
                    arg("version", version.get()),
                    arg("config", configVersion.getAsInt()));
        });
    }

    /** Adds {@code /oc <name>}. Names are lower case. */
    public AdminCommand register(String name, AdminSubcommand subcommand) {
        subcommands.put(name.toLowerCase(Locale.ROOT), subcommand);
        return this;
    }

    @Override
    public void execute(CommandSourceStack source, String[] args) {
        AdminSubcommand sub = args.length == 0 ? null : subcommands.get(args[0].toLowerCase(Locale.ROOT));
        if (sub == null) {
            usage(source.getSender());
            return;
        }
        sub.execute(source, Arrays.copyOfRange(args, 1, args.length));
    }

    private void usage(CommandSender to) {
        messages.send(to, "admin.usage", arg("commands", String.join("|", subcommands.keySet())));
    }

    @Override
    public Collection<String> suggest(CommandSourceStack source, String[] args) {
        List<String> options;
        if (args.length <= 1) {
            options = List.copyOf(subcommands.keySet());
        } else {
            AdminSubcommand sub = subcommands.get(args[0].toLowerCase(Locale.ROOT));
            if (sub == null) return List.of();
            options = sub.suggest(Arrays.copyOfRange(args, 1, args.length));
        }
        String prefix = args.length == 0 ? "" : args[args.length - 1].toLowerCase(Locale.ROOT);
        return options.stream()
                .filter(s -> s.toLowerCase(Locale.ROOT).startsWith(prefix))
                .toList();
    }

    @Override
    public String permission() {
        return "orthodoxcraft.admin";
    }
}
