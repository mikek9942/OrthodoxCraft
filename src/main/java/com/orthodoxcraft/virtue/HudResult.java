package com.orthodoxcraft.virtue;

/** What {@link VirtueService#setHud} did. */
public sealed interface HudResult {

    record Changed(HudMode mode) implements HudResult {}

    /** {@code features.virtue-display} is off. */
    record Disabled() implements HudResult {}
}
