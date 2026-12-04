package com.orthodoxcraft.virtue;

import org.bukkit.entity.Player;

/** Where scores, daily gains and cooldowns live. Main thread only. */
public interface VirtueStore {

    int score(Player p);

    void setScore(Player p, int score);

    DailyGain dailyGain(Player p);

    void setDailyGain(Player p, DailyGain gain);

    /** Whether the player turned the virtue sidebar on. */
    boolean sidebar(Player p);

    void setSidebar(Player p, boolean on);

    /** Epoch millis when the cooldown ends; 0 if never started. */
    long readyAt(Player p, Cooldown c);

    void setReadyAt(Player p, Cooldown c, long epochMillis);
}
