package com.orthodoxcraft.calendar;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.orthodoxcraft.calendar.OrthodoxCalendar.Fast;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class OrthodoxCalendarTest {

    private final OrthodoxCalendar cal = new OrthodoxCalendar(ZoneOffset.UTC);

    @ParameterizedTest
    @CsvSource({
        "2020-04-19", "2021-05-02", "2022-04-24", "2023-04-16", "2024-05-05", "2025-04-20", "2026-04-12",
        "2027-05-02", "2028-04-16", "2029-04-08", "2030-04-28", "2031-04-13", "2032-05-02", "2033-04-24",
        "2034-04-09", "2035-04-29", "2036-04-20", "2037-04-05", "2038-04-25", "2039-04-17", "2040-05-06"
    })
    void pascha(LocalDate expected) {
        assertEquals(expected, OrthodoxCalendar.pascha(expected.getYear()));
    }

    /** date, fast, reason, feast ("" = none). */
    @ParameterizedTest
    @CsvSource(
            delimiter = '|',
            value = {
                // Plain days
                "2026-10-05 | NONE      |                                     |",
                "2026-10-07 | STRICT    | Wednesday                           |",
                "2026-10-09 | STRICT    | Friday                              |",
                "2027-02-02 | NONE      |                                     | Presentation of Christ in the Temple",
                // Wed/Fri: major saint -> wine and oil; great feast -> fish
                "2026-11-13 | WINE_OIL  | Friday                              |",
                "2025-08-15 | FISH      | Friday                              | Dormition of the Theotokos",
                "2027-09-08 | FISH      | Wednesday                           | Nativity of the Theotokos",
                // Paschal cycle
                "2026-04-12 | FAST_FREE | Bright Week                         | Holy Pascha. Christ is Risen!",
                "2026-04-15 | FAST_FREE | Bright Week                         |",
                "2027-03-10 | DAIRY     | Cheesefare Week                     |",
                "2027-03-15 | STRICT    | Great Lent                          | Clean Monday",
                "2027-03-20 | WINE_OIL  | Great Lent                          |",
                "2027-03-25 | FISH      | Great Lent                          | Annunciation",
                "2027-04-24 | WINE_OIL  | Lazarus Saturday                    |",
                "2027-04-25 | FISH      | Palm Sunday                         | Palm Sunday",
                "2027-04-27 | STRICT    | Holy Week                           |",
                "2027-04-29 | WINE_OIL  | Holy Week                           |",
                "2027-04-30 | STRICT    | Holy Week                           | Great and Holy Friday",
                "2026-05-21 | NONE      |                                     | Ascension",
                "2026-06-01 | FAST_FREE | Week after Pentecost                |",
                // Apostles' Fast: Mon/Wed/Fri strict, Tue/Thu wine and oil, Sat/Sun fish; one day in 2027, none in 2024
                "2026-06-08 | STRICT    | Apostles' Fast                      |",
                "2026-06-09 | WINE_OIL  | Apostles' Fast                      |",
                "2026-06-13 | FISH      | Apostles' Fast                      |",
                "2026-06-28 | FISH      | Apostles' Fast                      |",
                "2026-06-29 | NONE      |                                     |",
                "2027-06-28 | STRICT    | Apostles' Fast                      |",
                "2024-06-28 | FAST_FREE | Week after Pentecost                |",
                // Dormition Fast
                "2026-08-06 | FISH      | Dormition Fast                      | Transfiguration",
                "2026-08-08 | WINE_OIL  | Dormition Fast                      |",
                "2026-08-10 | STRICT    | Dormition Fast                      |",
                // Nativity Fast: fish except Wed/Fri through Dec 12; then strict, wine and oil at weekends
                "2026-11-21 | FISH      | Nativity Fast                       | Entrance of the Theotokos into the Temple",
                "2026-11-25 | WINE_OIL  | Nativity Fast                       |",
                "2026-12-02 | STRICT    | Nativity Fast                       |",
                "2026-12-03 | FISH      | Nativity Fast                       |",
                "2026-12-04 | WINE_OIL  | Nativity Fast                       |",
                "2026-12-12 | FISH      | Nativity Fast                       |",
                "2026-12-14 | STRICT    | Nativity Fast                       |",
                "2026-12-19 | WINE_OIL  | Nativity Fast                       |",
                "2026-12-24 | STRICT    | Nativity Fast                       |",
                // Nativity to Theophany, across New Year
                "2026-12-25 | FAST_FREE | After the Nativity                  | Nativity of Christ",
                "2027-01-04 | FAST_FREE | After the Nativity                  |",
                "2027-01-05 | STRICT    | Eve of Theophany                    |",
                "2027-01-06 | FAST_FREE | Feast                               | Theophany",
                // One-day fasts
                "2026-09-14 | STRICT    | Elevation of the Holy Cross         | Elevation of the Holy Cross",
                "2026-08-29 | STRICT    | Beheading of St John the Forerunner |",
            })
    void day(LocalDate date, Fast fast, String reason, String feast) {
        var day = cal.of(date);
        assertEquals(fast, day.fast(), "fast");
        assertEquals(reason == null ? "" : reason, day.reason(), "reason");
        assertEquals(feast, day.feast(), "feast");
    }

    @Test
    void paschalSeasonRunsToEveOfAscension() {
        assertEquals(false, cal.isPaschalSeason(LocalDate.parse("2026-04-11")));
        assertEquals(true, cal.isPaschalSeason(LocalDate.parse("2026-04-12")));
        assertEquals(true, cal.isPaschalSeason(LocalDate.parse("2026-05-20")));
        assertEquals(false, cal.isPaschalSeason(LocalDate.parse("2026-05-21")));
    }
}
