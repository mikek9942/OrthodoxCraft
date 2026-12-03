package com.orthodoxcraft.virtue;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;

/**
 * How virtue changes reach players. {@link ChatVirtueView} is the vanilla one; a richer view (dialog, HUD, client mod)
 * is another implementation, with no change to the rules.
 */
public interface VirtueView {

    void deedApplied(Player p, DeedOutcome outcome, Component reason);
}
