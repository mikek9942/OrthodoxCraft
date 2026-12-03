package com.orthodoxcraft.core;

/** Short human durations for messages. Plain Java. */
public final class Durations {

    private Durations() {}

    /** {@code 23h 5m}, {@code 45m}, {@code 30s}. Minutes round up so "0m" never shows. */
    public static String format(long seconds) {
        if (seconds < 60) return Math.max(0, seconds) + "s";
        long minutes = Math.ceilDiv(seconds, 60);
        long h = minutes / 60;
        long m = minutes % 60;
        if (h == 0) return m + "m";
        return m == 0 ? h + "h" : h + "h " + m + "m";
    }
}
