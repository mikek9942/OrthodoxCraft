package com.orthodoxcraft.virtue;

import java.util.OptionalInt;

/**
 * How fast virtue moves. Scores stay within {@code min..max}; gains are capped per day ({@code feastDailyGainCap} on
 * great feasts) and halved from {@code halveGainsFrom} up; confession recovers {@code confessPercent} of a negative
 * score, at most {@code confessMax}.
 */
public record VirtueBalance(
        int min,
        int max,
        int dailyGainCap,
        int feastDailyGainCap,
        int halveGainsFrom,
        int confessPercent,
        int confessMax) {

    public static final VirtueBalance DEFAULT = new VirtueBalance(-100, 100, 10, 15, 60, 50, 25);

    /** The feast-day cap, if a feast raises it above the daily cap. */
    public OptionalInt raisedCap() {
        return feastDailyGainCap > dailyGainCap ? OptionalInt.of(feastDailyGainCap) : OptionalInt.empty();
    }

    /** This balance for a given day: on a feast, the feast cap replaces the daily cap. */
    public VirtueBalance forDay(boolean feast) {
        if (!feast || feastDailyGainCap == dailyGainCap) return this;
        return new VirtueBalance(
                min, max, feastDailyGainCap, feastDailyGainCap, halveGainsFrom, confessPercent, confessMax);
    }
}
