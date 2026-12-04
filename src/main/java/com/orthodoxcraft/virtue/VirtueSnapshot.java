package com.orthodoxcraft.virtue;

import org.jspecify.annotations.Nullable;

/** A player's standing: score, title, and the next title up ({@code null} at the top). */
public record VirtueSnapshot(
        int score, Title title, @Nullable Title next) {

    /** Points still needed for {@link #next}; 0 at the top. */
    public int pointsToNext() {
        return next == null ? 0 : next.min() - score;
    }
}
