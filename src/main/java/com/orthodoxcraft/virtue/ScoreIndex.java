package com.orthodoxcraft.virtue;

import java.util.Optional;

/**
 * {@link ScoreLookup} plus writes. {@link YamlScoreIndex} keeps it in scores.yml; a database would be another
 * implementation. Writes are main thread only; reads are safe from any thread.
 */
public interface ScoreIndex extends ScoreLookup {

    /** Records a player's name and score. A different player already holding the name (any case) loses it. */
    void put(IndexEntry entry);

    /**
     * Captures pending changes on the calling (main) thread and returns the write, which may run on any thread. Empty
     * if there's nothing to write.
     */
    Optional<Runnable> pendingWrite();

    /** Writes pending changes, if any, on this thread. */
    default void flush() {
        pendingWrite().ifPresent(Runnable::run);
    }
}
