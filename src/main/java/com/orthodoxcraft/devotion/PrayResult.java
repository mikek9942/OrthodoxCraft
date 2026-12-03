package com.orthodoxcraft.devotion;

/** What {@link DevotionService#pray} did. Each view (command, dialog, NPC) decides how to show it. */
public sealed interface PrayResult {

    record Disabled() implements PrayResult {}

    record Wait(long seconds) implements PrayResult {}

    record Prayed() implements PrayResult {}
}
