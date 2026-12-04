package com.orthodoxcraft.virtue;

import org.bukkit.entity.Player;

/**
 * How virtue changes reach players. {@link ChatVirtueView} is the vanilla one; a richer view (dialog, HUD, client mod)
 * is another implementation, with no change to the rules.
 */
public interface VirtueView {

    void deedApplied(Player p, DeedOutcome outcome, Reason reason);

    /** A score set outright (confession, {@code /virtue set}) moved the player to a new title. */
    void titleChanged(Player p, VirtueSnapshot now);
}
