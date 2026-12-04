package com.orthodoxcraft.devotion;

import com.orthodoxcraft.core.Actors;
import com.orthodoxcraft.core.AdminSubcommand;
import com.orthodoxcraft.core.Messages;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.util.List;
import org.bukkit.entity.Player;

/** {@code /oc priest} places a priest where you stand; {@code /oc priest remove} removes the nearest one. */
public final class PriestSubcommand implements AdminSubcommand {

    /** How far {@code /oc priest remove} looks, in blocks. */
    public static final int REMOVE_RADIUS = 5;

    private final Messages messages;
    private final Priests priests;

    public PriestSubcommand(Messages messages, Priests priests) {
        this.messages = messages;
        this.priests = priests;
    }

    @Override
    public void execute(CommandSourceStack source, String[] args) {
        Player p = Actors.player(source);
        if (p == null) {
            messages.send(source.getSender(), "general.players-only");
        } else if (args.length == 0) {
            priests.spawn(p.getLocation(), messages.get("priest.name"), messages.get("priest.description"));
            messages.send(p, "admin.priest-placed");
        } else if (args.length == 1 && args[0].equalsIgnoreCase("remove")) {
            priests.nearest(p.getLocation(), REMOVE_RADIUS)
                    .ifPresentOrElse(
                            e -> {
                                e.remove();
                                messages.send(p, "admin.priest-removed");
                            },
                            () -> messages.send(p, "admin.priest-none", Messages.arg("radius", REMOVE_RADIUS)));
        } else {
            messages.send(source.getSender(), "admin.usage-priest");
        }
    }

    @Override
    public List<String> suggest(String[] args) {
        return args.length == 1 ? List.of("remove") : List.of();
    }
}
