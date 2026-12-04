package com.orthodoxcraft.virtue;

import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

/** Stores everything in the player's persistent data, saved with the player file. Survives restarts. */
public final class PdcVirtueStore implements VirtueStore {

    private final NamespacedKey scoreKey;
    private final NamespacedKey gainDayKey;
    private final NamespacedKey gainedKey;
    private final NamespacedKey hudKey;

    public PdcVirtueStore(Plugin plugin) {
        scoreKey = new NamespacedKey(plugin, "virtue");
        gainDayKey = new NamespacedKey(plugin, "gain-day");
        gainedKey = new NamespacedKey(plugin, "gained");
        hudKey = new NamespacedKey(plugin, "hud");
    }

    @Override
    public int score(Player p) {
        return p.getPersistentDataContainer().getOrDefault(scoreKey, PersistentDataType.INTEGER, 0);
    }

    @Override
    public void setScore(Player p, int score) {
        p.getPersistentDataContainer().set(scoreKey, PersistentDataType.INTEGER, score);
    }

    @Override
    public DailyGain dailyGain(Player p) {
        var pdc = p.getPersistentDataContainer();
        return new DailyGain(
                pdc.getOrDefault(gainDayKey, PersistentDataType.LONG, 0L),
                pdc.getOrDefault(gainedKey, PersistentDataType.INTEGER, 0));
    }

    @Override
    public void setDailyGain(Player p, DailyGain gain) {
        var pdc = p.getPersistentDataContainer();
        pdc.set(gainDayKey, PersistentDataType.LONG, gain.day());
        pdc.set(gainedKey, PersistentDataType.INTEGER, gain.gained());
    }

    @Override
    public HudMode hud(Player p) {
        HudMode m = HudMode.parse(p.getPersistentDataContainer().get(hudKey, PersistentDataType.STRING));
        return m == null ? HudMode.OFF : m;
    }

    @Override
    public void setHud(Player p, HudMode mode) {
        p.getPersistentDataContainer().set(hudKey, PersistentDataType.STRING, mode.key());
    }
}
