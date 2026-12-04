package com.orthodoxcraft.core;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.util.List;

/** One {@code /oc <name>} subcommand. Features register theirs with {@link AdminCommand#register}. */
@FunctionalInterface
public interface AdminSubcommand {

    /** {@code args}: the words after the subcommand's name. */
    void execute(CommandSourceStack source, String[] args);

    /** Options for the last word of {@code args} (the words after the name); the caller filters by prefix. */
    default List<String> suggest(String[] args) {
        return List.of();
    }
}
