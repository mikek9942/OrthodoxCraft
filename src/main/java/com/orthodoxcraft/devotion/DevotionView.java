package com.orthodoxcraft.devotion;

import org.bukkit.entity.Player;

/**
 * How prayer and confession results reach players. {@link ChatDevotionView} is the vanilla one; a dialog or client-mod
 * view is another implementation. {@code /pray}, {@code /confess} and the priest NPC all render through one instance.
 */
public interface DevotionView {

    void prayed(Player p, PrayResult result);

    void confessed(Player p, ConfessResult result);
}
