package com.orthodoxcraft.virtue;

import org.bukkit.entity.Player;

/** What a title does to the player's body. */
public interface VirtueEffects {

    /** Replaces any previous title's effects with {@code title}'s. */
    void apply(Player p, Title title);

    void clear(Player p);
}
