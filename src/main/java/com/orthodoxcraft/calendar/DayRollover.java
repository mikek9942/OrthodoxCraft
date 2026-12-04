package com.orthodoxcraft.calendar;

import java.time.LocalDate;

/**
 * Notices when the date moves forward. Starts at a given day, so the day the server starts on never counts. A date
 * that moves back (the timezone changed on reload) is ignored, so a day already seen never counts twice.
 */
public final class DayRollover {

    private LocalDate last;

    public DayRollover(LocalDate start) {
        last = start;
    }

    /** True once for each new day after the latest one seen. */
    public boolean advance(LocalDate today) {
        if (!today.isAfter(last)) return false;
        last = today;
        return true;
    }
}
