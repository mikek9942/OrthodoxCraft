package com.orthodoxcraft.virtue;

/** Virtue gained on {@code day} (epoch day in the server timezone). */
public record DailyGain(long day, int gained) {

    public static final DailyGain NONE = new DailyGain(0, 0);

    /** Gained so far on {@code today}: 0 if the record is from another day. */
    public int on(long today) {
        return day == today ? gained : 0;
    }
}
