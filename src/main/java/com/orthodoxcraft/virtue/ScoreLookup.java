package com.orthodoxcraft.virtue;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Read-only side of {@link ScoreIndex}: every player's last known name and score, readable while they're offline.
 * Safe from any thread.
 */
public interface ScoreLookup {

    Optional<IndexEntry> byId(UUID id);

    /** Case-insensitive. */
    Optional<IndexEntry> byName(String name);

    Collection<IndexEntry> all();

    /** The {@code n} highest nonzero scores, ties broken by name. */
    default List<IndexEntry> top(int n) {
        return Leaderboard.top(all(), n);
    }
}
