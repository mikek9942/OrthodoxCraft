package com.orthodoxcraft.virtue;

import org.bukkit.entity.Player;

/** Where scores, daily gains and the HUD choice live. Main thread only. */
public interface VirtueStore {

    int score(Player p);

    void setScore(Player p, int score);

    DailyGain dailyGain(Player p);

    void setDailyGain(Player p, DailyGain gain);

    /** The HUD the player chose with {@code /virtue hud}. */
    HudMode hud(Player p);

    void setHud(Player p, HudMode mode);
}
