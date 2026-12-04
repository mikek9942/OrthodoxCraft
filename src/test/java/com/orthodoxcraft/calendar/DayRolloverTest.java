package com.orthodoxcraft.calendar;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.orthodoxcraft.calendar.OrthodoxCalendar.Feast;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class DayRolloverTest {

    private static final LocalDate DEC_24 = LocalDate.of(2026, 12, 24);

    @Test
    void startDayNeverCounts() {
        assertFalse(new DayRollover(DEC_24).advance(DEC_24));
    }

    @Test
    void eachNewDayCountsOnce() {
        var r = new DayRollover(DEC_24);
        assertTrue(r.advance(DEC_24.plusDays(1)));
        assertFalse(r.advance(DEC_24.plusDays(1)));
        assertTrue(r.advance(DEC_24.plusDays(2)));
    }

    @Test
    void goingBackDoesNotCountAndADaySeenNeverCountsTwice() {
        var r = new DayRollover(DEC_24);
        assertFalse(r.advance(DEC_24.minusDays(1))); // timezone moved back on reload
        assertFalse(r.advance(DEC_24));
        assertTrue(r.advance(DEC_24.plusDays(1)));
        assertFalse(r.advance(DEC_24));
        assertFalse(r.advance(DEC_24.plusDays(1)));
    }

    @Test
    void fastDaysAreNotGreatFeasts() {
        assertTrue(Feast.PASCHA.isGreat());
        assertTrue(Feast.NATIVITY.isGreat());
        assertTrue(Feast.PALM_SUNDAY.isGreat());
        assertFalse(Feast.HOLY_FRIDAY.isGreat());
        assertFalse(Feast.CLEAN_MONDAY.isGreat());
    }
}
