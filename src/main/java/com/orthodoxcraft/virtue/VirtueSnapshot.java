package com.orthodoxcraft.virtue;

import org.jspecify.annotations.Nullable;

/** A player's standing: score, title, and the next title up ({@code null} at the top). */
public record VirtueSnapshot(
        int score, Title title, @Nullable Title next) {}
