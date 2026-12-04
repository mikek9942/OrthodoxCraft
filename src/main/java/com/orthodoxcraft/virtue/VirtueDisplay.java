package com.orthodoxcraft.virtue;

import org.bukkit.entity.Player;

/**
 * Always-visible virtue: tab list and, if the player turned one on, a sidebar or boss bar. {@link TabVirtueDisplay} is the vanilla
 * one; a client mod would be another implementation.
 */
public interface VirtueDisplay {

    void show(Player p, VirtueStatus status, HudMode hud);

    /** Removes the HUD and forgets it, so the next {@link #show} starts it afresh, even over another plugin's scoreboard. */
    void hideHud(Player p);

    /** Removes everything this display put on the player's screen, and nothing else. */
    void clear(Player p);
}
