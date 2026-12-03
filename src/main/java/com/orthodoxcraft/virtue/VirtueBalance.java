package com.orthodoxcraft.virtue;

/**
 * How fast virtue moves. Scores stay within {@code min..max}; gains are capped per day and halved from
 * {@code halveGainsFrom} up; confession recovers {@code confessPercent} of a negative score, at most
 * {@code confessMax}.
 */
public record VirtueBalance(
        int min, int max, int dailyGainCap, int halveGainsFrom, int confessPercent, int confessMax) {

    public static final VirtueBalance DEFAULT = new VirtueBalance(-100, 100, 10, 60, 50, 25);
}
