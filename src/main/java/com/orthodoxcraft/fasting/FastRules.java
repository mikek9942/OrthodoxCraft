package com.orthodoxcraft.fasting;

import com.orthodoxcraft.calendar.OrthodoxCalendar.Fast;

/** Which foods break which fast. Plain Java, no Bukkit. */
// src: goarch-calendar
public final class FastRules {

    private FastRules() {}

    public static boolean breaks(Fast fast, FoodKind food) {
        return switch (fast) {
            case STRICT, WINE_OIL -> food != FoodKind.OTHER;
            case FISH -> food == FoodKind.MEAT || food == FoodKind.DAIRY;
            case DAIRY -> food == FoodKind.MEAT;
            case NONE, FAST_FREE -> false;
        };
    }
}
