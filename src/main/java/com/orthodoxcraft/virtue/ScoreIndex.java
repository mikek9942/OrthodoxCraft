package com.orthodoxcraft.virtue;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Every player's last known name and score, readable while they're offline. {@link YamlScoreIndex} keeps it in
 * scores.yml; a database would be another implementation. Main thread only.
 */
public interface ScoreIndex {

    void put(IndexEntry entry);

    Optional<IndexEntry> byId(UUID id);

    /** Case-insensitive. */
    Optional<IndexEntry> byName(String name);

    Collection<IndexEntry> all();

    default List<IndexEntry> top(int n) {
        return Leaderboard.top(all(), n);
    }

    /** Writes pending changes, if any. */
    void flush();
}
