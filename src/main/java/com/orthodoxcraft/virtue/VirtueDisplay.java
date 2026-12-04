package com.orthodoxcraft.virtue;

import org.bukkit.entity.Player;

/**
 * Always-visible virtue: tab list and, if the player turned one on, a sidebar or boss bar. {@link TabVirtueDisplay} is the vanilla
 * one; a client mod would be another implementation.
 */
public interface VirtueDisplay {

    void show(Player p, VirtueStatus status, HudMode hud);

    /** Removes everything this display put on the player's screen. */
    void clear(Player p);
}
