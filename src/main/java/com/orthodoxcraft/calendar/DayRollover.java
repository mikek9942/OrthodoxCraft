package com.orthodoxcraft.calendar;

import java.time.LocalDate;

/** Notices when the date moves forward. Starts at a given day, so the day the server starts on never counts. */
public final class DayRollover {

    private LocalDate last;

    public DayRollover(LocalDate start) {
        last = start;
    }

    /** True once for each new day after the last one seen. */
    public boolean advance(LocalDate today) {
        boolean newDay = today.isAfter(last);
        last = today;
        return newDay;
    }
}
