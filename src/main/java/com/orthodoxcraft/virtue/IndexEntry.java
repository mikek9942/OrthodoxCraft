package com.orthodoxcraft.virtue;

import java.util.UUID;

/** One player's last known name and score, as kept by {@link ScoreIndex}. */
public record IndexEntry(UUID id, String name, int score) {}
