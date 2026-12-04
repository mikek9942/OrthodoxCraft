package com.orthodoxcraft.virtue;

import org.bukkit.entity.Player;

/** Where scores, daily gains and cooldowns live. Main thread only. */
public interface VirtueStore {

    int score(Player p);

    void setScore(Player p, int score);

    DailyGain dailyGain(Player p);

    void setDailyGain(Player p, DailyGain gain);

    /** The HUD the player chose with {@code /virtue hud}. */
    HudMode hud(Player p);

    void setHud(Player p, HudMode mode);

    /** Epoch millis when the cooldown ends; 0 if never started. */
    long readyAt(Player p, Cooldown c);

    void setReadyAt(Player p, Cooldown c, long epochMillis);
}
