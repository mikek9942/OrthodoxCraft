package com.orthodoxcraft.virtue;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Remembers who hit whom, so killing someone who attacked you first isn't a sin. Plain Java; main thread only. */
public final class SelfDefence {

    private record Hit(UUID attacker, UUID victim) {}

    private final Map<Hit, Long> lastHit = new HashMap<>();

    public void hit(UUID attacker, UUID victim, long nowMillis) {
        if (!attacker.equals(victim)) lastHit.put(new Hit(attacker, victim), nowMillis);
    }

    /** True if {@code victim} hit {@code killer} within the last {@code windowMillis}. */
    public boolean isDefence(UUID killer, UUID victim, long nowMillis, long windowMillis) {
        Long t = lastHit.get(new Hit(victim, killer));
        return t != null && nowMillis - t <= windowMillis;
    }

    public void forget(UUID player) {
        lastHit.keySet().removeIf(h -> h.attacker().equals(player) || h.victim().equals(player));
    }
}
