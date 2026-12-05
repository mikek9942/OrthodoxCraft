package com.orthodoxcraft.calendar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.orthodoxcraft.calendar.OrthodoxCalendar.Fast;
import com.orthodoxcraft.calendar.OrthodoxCalendar.Feast;
import com.orthodoxcraft.calendar.OrthodoxCalendar.Period;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Locale;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class OrthodoxCalendarTest {

    private final OrthodoxCalendar cal =
            new OrthodoxCalendar(ZoneOffset.UTC, Clock.fixed(Instant.parse("2026-12-01T12:00:00Z"), ZoneOffset.UTC));

    @ParameterizedTest
    @CsvSource({
        "2020-04-19", "2021-05-02", "2022-04-24", "2023-04-16", "2024-05-05", "2025-04-20", "2026-04-12",
        "2027-05-02", "2028-04-16", "2029-04-08", "2030-04-28", "2031-04-13", "2032-05-02", "2033-04-24",
        "2034-04-09", "2035-04-29", "2036-04-20", "2037-04-05", "2038-04-25", "2039-04-17", "2040-05-06"
    })
    void pascha(LocalDate expected) {
        assertEquals(expected, OrthodoxCalendar.pascha(expected.getYear()));
    }

    /** date, fast, period, feast (blank = none). */
    @ParameterizedTest
    @CsvSource(
            delimiter = '|',
            value = {
                // Plain days
                "2026-10-05 | NONE      |                       | ",
                "2026-10-07 | STRICT    | WEDNESDAY             | ",
                "2026-10-09 | STRICT    | FRIDAY                | ",
                "2027-02-02 | NONE      |                       | PRESENTATION",
                // Wed/Fri: saint's day -> wine and oil; feast -> fish
                "2026-11-13 | WINE_OIL  | FRIDAY                | ",
                "2025-08-15 | FISH      | FRIDAY                | DORMITION",
                "2027-09-08 | FISH      | WEDNESDAY             | NATIVITY_OF_THEOTOKOS",
                "2026-01-07 | FISH      | WEDNESDAY             | ",
                // The Forty Martyrs, on the Saturday of Souls in 2024, are kept the Friday before
                "2024-03-08 | WINE_OIL  | FRIDAY                | ",
                // Paschal cycle
                "2026-04-12 | FAST_FREE | BRIGHT_WEEK           | PASCHA",
                "2026-04-15 | FAST_FREE | BRIGHT_WEEK           | ",
                "2027-03-10 | DAIRY     | CHEESEFARE_WEEK       | ",
                "2027-03-15 | STRICT    | GREAT_LENT            | CLEAN_MONDAY",
                "2027-03-20 | WINE_OIL  | GREAT_LENT            | ",
                "2027-03-25 | FISH      | GREAT_LENT            | ANNUNCIATION",
                "2028-03-25 | FISH      | GREAT_LENT            | ANNUNCIATION",
                "2027-03-26 | WINE_OIL  | GREAT_LENT            | ",
                "2027-04-15 | WINE_OIL  | GREAT_LENT            | ",
                "2027-04-24 | WINE_OIL  | LAZARUS_SATURDAY      | ",
                "2027-04-25 | FISH      | PALM_SUNDAY           | PALM_SUNDAY",
                "2027-04-27 | STRICT    | HOLY_WEEK             | ",
                "2027-04-29 | WINE_OIL  | HOLY_WEEK             | ",
                "2027-04-30 | STRICT    | HOLY_WEEK             | HOLY_FRIDAY",
                // Pascha to Pentecost: Wed/Fri wine and oil; fish at Mid-Pentecost and the Apodosis of Pascha
                "2026-04-22 | WINE_OIL  | WEDNESDAY             | ",
                "2026-05-06 | FISH      | WEDNESDAY             | ",
                "2026-05-20 | FISH      | WEDNESDAY             | ",
                "2026-05-21 | NONE      |                       | ASCENSION",
                "2026-05-31 | NONE      |                       | PENTECOST",
                "2026-06-01 | FAST_FREE | AFTER_PENTECOST       | ",
                // Apostles' Fast: fish, Wed/Fri strict; one day in 2027, none in 2024
                "2026-06-08 | FISH      | APOSTLES_FAST         | ",
                "2026-06-10 | STRICT    | APOSTLES_FAST         | ",
                "2026-06-24 | FISH      | APOSTLES_FAST         | ",
                "2026-06-28 | FISH      | APOSTLES_FAST         | ",
                "2026-06-29 | NONE      |                       | ",
                "2027-06-28 | FISH      | APOSTLES_FAST         | ",
                "2024-06-28 | FAST_FREE | AFTER_PENTECOST       | ",
                // Dormition Fast
                "2026-08-06 | FISH      | DORMITION_FAST        | TRANSFIGURATION",
                "2026-08-08 | WINE_OIL  | DORMITION_FAST        | ",
                "2026-08-10 | STRICT    | DORMITION_FAST        | ",
                // Nativity Fast: fish, Wed/Fri strict, to Dec 11; Dec 12 wine and oil; then strict, wine and oil at
                // weekends and on saints' days
                "2026-11-21 | FISH      | NATIVITY_FAST         | ENTRANCE",
                "2026-11-25 | WINE_OIL  | NATIVITY_FAST         | ",
                "2026-12-02 | STRICT    | NATIVITY_FAST         | ",
                "2026-12-03 | FISH      | NATIVITY_FAST         | ",
                "2026-12-04 | WINE_OIL  | NATIVITY_FAST         | ",
                "2026-12-11 | STRICT    | NATIVITY_FAST         | ",
                "2026-12-12 | WINE_OIL  | NATIVITY_FAST         | ",
                "2024-12-12 | WINE_OIL  | NATIVITY_FAST         | ",
                "2026-12-14 | STRICT    | NATIVITY_FAST         | ",
                "2026-12-15 | WINE_OIL  | NATIVITY_FAST         | ",
                "2026-12-19 | WINE_OIL  | NATIVITY_FAST         | ",
                "2026-12-24 | STRICT    | NATIVITY_FAST         | ",
                // Nativity to Theophany, across New Year
                "2026-12-25 | FAST_FREE | AFTER_NATIVITY        | NATIVITY",
                "2027-01-04 | FAST_FREE | AFTER_NATIVITY        | ",
                "2027-01-05 | STRICT    | THEOPHANY_EVE         | ",
                "2027-01-06 | FAST_FREE | THEOPHANY             | THEOPHANY",
                "2026-01-06 | NONE      | THEOPHANY             | THEOPHANY",
                "2030-01-05 | WINE_OIL  | THEOPHANY_EVE         | ",
                // One-day fasts: strict, wine and oil at weekends
                "2026-09-14 | STRICT    | ELEVATION             | ELEVATION",
                "2025-09-14 | WINE_OIL  | ELEVATION             | ELEVATION",
                "2025-08-29 | STRICT    | BEHEADING             | ",
                "2026-08-29 | WINE_OIL  | BEHEADING             | ",
                // The Sunday of the Publican and Pharisee is ordinary; the week after is fast-free
                "2026-02-01 | NONE      |                       | ",
                "2026-02-02 | FAST_FREE | PUBLICAN_AND_PHARISEE | PRESENTATION",
            })
    void day(LocalDate date, Fast fast, Period period, Feast feast) {
        var day = cal.of(date);
        assertEquals(fast, day.fast(), "fast");
        assertEquals(period, day.period(), "period");
        assertEquals(feast, day.feast(), "feast");
    }

    /** Every period and feast has its text in the bundled messages.yml. */
    @Test
    void everyPeriodAndFeastHasText() throws Exception {
        try (var in = getClass().getResourceAsStream("/messages.yml")) {
            var yaml = YamlConfiguration.loadConfiguration(new InputStreamReader(in, StandardCharsets.UTF_8));
            for (Period p : Period.values()) assertNotNull(yaml.getString("period." + p.key()), p.name());
            for (Feast f : Feast.values()) assertNotNull(yaml.getString("feast." + f.key()), f.name());
        }
    }

    @Test
    void paschalSeasonRunsToEveOfAscension() {
        assertEquals(false, cal.isPaschalSeason(LocalDate.parse("2026-04-11")));
        assertEquals(true, cal.isPaschalSeason(LocalDate.parse("2026-04-12")));
        assertEquals(true, cal.isPaschalSeason(LocalDate.parse("2026-05-20")));
        assertEquals(false, cal.isPaschalSeason(LocalDate.parse("2026-05-21")));
    }

    @Test
    void keysDontDependOnTheServerLocale() {
        Locale before = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("tr")); // Turkish lower-cases I to a dotless i
            assertEquals("wine-oil", Fast.WINE_OIL.key());
            assertEquals("bright-week", Period.BRIGHT_WEEK.key());
            assertEquals("nativity", Feast.NATIVITY.key());
        } finally {
            Locale.setDefault(before);
        }
    }
}
