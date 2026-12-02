package com.orthodoxcraft.virtue;

import java.util.EnumMap;
import java.util.Map;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

/** Stores everything in the player's persistent data, saved with the player file. Survives restarts. */
public final class PdcVirtueStore implements VirtueStore {

    private final NamespacedKey scoreKey;
    private final Map<Cooldown, NamespacedKey> cooldownKeys = new EnumMap<>(Cooldown.class);

    public PdcVirtueStore(Plugin plugin) {
        scoreKey = new NamespacedKey(plugin, "virtue");
        for (Cooldown c : Cooldown.values()) cooldownKeys.put(c, new NamespacedKey(plugin, "cooldown-" + c.key()));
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
    public long readyAt(Player p, Cooldown c) {
        return p.getPersistentDataContainer().getOrDefault(cooldownKeys.get(c), PersistentDataType.LONG, 0L);
    }

    @Override
    public void setReadyAt(Player p, Cooldown c, long epochMillis) {
        p.getPersistentDataContainer().set(cooldownKeys.get(c), PersistentDataType.LONG, epochMillis);
    }
}
