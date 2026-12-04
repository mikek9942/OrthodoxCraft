package com.orthodoxcraft.virtue;

import org.bukkit.entity.Player;

/** One {@link HudMode}'s on-screen part. Main thread only. */
interface HudRenderer {

    /** Shows or updates the HUD. */
    void show(Player p, VirtueStatus status);

    /** Removes what {@link #show} put on screen, if anything, and forgets the player. */
    void hide(Player p);

    /** The player asked for this HUD again: hide it, and let the next {@link #show} start it afresh. */
    default void restart(Player p) {
        hide(p);
    }
}
