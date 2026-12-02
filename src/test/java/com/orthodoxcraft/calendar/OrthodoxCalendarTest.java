package com.orthodoxcraft.calendar;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.orthodoxcraft.calendar.OrthodoxCalendar.Fast;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class OrthodoxCalendarTest {

    private final OrthodoxCalendar oldCal = new OrthodoxCalendar(ZoneOffset.UTC, true);
    private final OrthodoxCalendar newCal = new OrthodoxCalendar(ZoneOffset.UTC, false);

    @ParameterizedTest
    @CsvSource({
        "2020-04-19", "2021-05-02", "2022-04-24", "2023-04-16", "2024-05-05", "2025-04-20", "2026-04-12",
        "2027-05-02", "2028-04-16", "2029-04-08", "2030-04-28", "2031-04-13", "2032-05-02", "2033-04-24",
        "2034-04-09", "2035-04-29", "2036-04-20", "2037-04-05", "2038-04-25", "2039-04-17", "2040-05-06"
    })
    void pascha(LocalDate expected) {
        assertEquals(expected, OrthodoxCalendar.pascha(expected.getYear()));
    }

    /** date, old calendar?, fast, reason, feast ("" = none). */
    @ParameterizedTest
    @CsvSource(
            delimiter = '|',
            value = {
                // Plain days
                "2026-10-05 | true  | NONE      |                       | ",
                "2026-10-07 | true  | STRICT    | Wednesday             | ",
                "2026-10-09 | true  | STRICT    | Friday                | ",
                // Paschal cycle
                "2026-04-12 | true  | FAST_FREE | Bright Week           | Holy Pascha. Christ is Risen!",
                "2026-04-15 | true  | FAST_FREE | Bright Week           | ",
                "2027-04-25 | true  | STRICT    | Palm Sunday           | Palm Sunday (fish permitted)",
                "2027-04-30 | true  | STRICT    | Holy Week             | Great and Holy Friday",
                "2027-03-15 | true  | STRICT    | Great Lent            | Clean Monday",
                "2027-03-10 | true  | MEAT      | Cheesefare Week       | ",
                "2026-05-21 | true  | NONE      |                       | Ascension",
                // Feasts inside fasts keep the fast
                "2026-12-04 | true  | STRICT    | Nativity Fast         | Entry of the Theotokos into the Temple",
                "2026-11-21 | false | STRICT    | Nativity Fast         | Entry of the Theotokos into the Temple",
                "2027-04-07 | true  | STRICT    | Great Lent            | Annunciation",
                // Christmastide across New Year
                "2027-01-07 | true  | FAST_FREE | Christmastide         | Nativity of Christ",
                "2027-01-17 | true  | FAST_FREE | Christmastide         | ",
                "2027-01-18 | true  | STRICT    | Eve of Theophany      | ",
                "2027-01-19 | true  | FAST_FREE | Feast                 | Theophany",
                "2026-12-25 | false | FAST_FREE | Christmastide         | Nativity of Christ",
                "2026-12-30 | false | FAST_FREE | Christmastide         | ",
                // Other fixed fasts
                "2026-08-19 | true  | STRICT    | Dormition Fast        | Transfiguration (fish permitted)",
                "2026-08-06 | false | STRICT    | Dormition Fast        | Transfiguration (fish permitted)",
            })
    void day(LocalDate date, boolean old, Fast fast, String reason, String feast) {
        var day = (old ? oldCal : newCal).of(date);
        assertEquals(fast, day.fast(), "fast");
        assertEquals(reason == null ? "" : reason, day.reason(), "reason");
        assertEquals(feast, day.feast(), "feast");
    }

    @Test
    void paschalSeasonRunsToEveOfAscension() {
        assertEquals(false, oldCal.isPaschalSeason(LocalDate.parse("2026-04-11")));
        assertEquals(true, oldCal.isPaschalSeason(LocalDate.parse("2026-04-12")));
        assertEquals(true, oldCal.isPaschalSeason(LocalDate.parse("2026-05-20")));
        assertEquals(false, oldCal.isPaschalSeason(LocalDate.parse("2026-05-21")));
    }
}
