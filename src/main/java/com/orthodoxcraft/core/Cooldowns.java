package com.orthodoxcraft.core;

import java.time.Clock;
import java.time.Duration;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

/** Per-player cooldowns, saved in the player's persistent data so they survive restarts. Main thread only. */
public final class Cooldowns {

    private final Map<Cooldown, NamespacedKey> keys = new EnumMap<>(Cooldown.class);
    private final Clock clock;
    private final Function<Cooldown, Duration> length;

    /** {@code length} is read on every use, so {@code /oc reload} applies at once. */
    public Cooldowns(Plugin plugin, Clock clock, Function<Cooldown, Duration> length) {
        this.clock = clock;
        this.length = length;
        // Persisted key: "cooldown-" + Cooldown.key(). Never change it; saved cooldowns would reset.
        for (Cooldown c : Cooldown.values()) keys.put(c, new NamespacedKey(plugin, "cooldown-" + c.key()));
    }

    /** Starts the cooldown and returns 0 if it has expired; otherwise returns the whole seconds left. */
    public long tryStart(Player p, Cooldown c) {
        long now = clock.millis();
        long left = Cooldown.secondsLeft(now, readyAt(p, c));
        if (left == 0) {
            p.getPersistentDataContainer()
                    .set(
                            keys.get(c),
                            PersistentDataType.LONG,
                            now + length.apply(c).toMillis());
        }
        return left;
    }

    /** Epoch millis when the cooldown ends; 0 if never started. */
    private long readyAt(Player p, Cooldown c) {
        return p.getPersistentDataContainer().getOrDefault(keys.get(c), PersistentDataType.LONG, 0L);
    }
}
