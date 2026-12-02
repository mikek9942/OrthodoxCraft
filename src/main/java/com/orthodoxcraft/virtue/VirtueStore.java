package com.orthodoxcraft.virtue;

import org.bukkit.entity.Player;

/** Where scores and cooldowns live. Main thread only. */
public interface VirtueStore {

    int score(Player p);

    void setScore(Player p, int score);

    /** Epoch millis when the cooldown ends; 0 if never started. */
    long readyAt(Player p, Cooldown c);

    void setReadyAt(Player p, Cooldown c, long epochMillis);
}
