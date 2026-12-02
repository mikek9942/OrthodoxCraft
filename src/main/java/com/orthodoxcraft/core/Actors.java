package com.orthodoxcraft.core;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

/** Helpers for working out who a command acts on. */
public final class Actors {

    private Actors() {}

    /** The executing player, honouring {@code /execute as}; null if the actor isn't a player. */
    public static @Nullable Player player(CommandSourceStack source) {
        Entity executor = source.getExecutor();
        Object actor = executor != null ? executor : source.getSender();
        return actor instanceof Player p ? p : null;
    }
}
