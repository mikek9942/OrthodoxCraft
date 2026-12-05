package com.orthodoxcraft.calendar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.orthodoxcraft.calendar.OrthodoxCalendar.Fast;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * Every day in {@code goarch/fasting.tsv}, the fast level the GOARCH chapel calendar shows, scraped day by day.
 * Extend the file with new years from goarch.org/chapel/calendar; never edit a row by hand.
 */
// src: goarch-calendar
class GoarchFastingTest {

    /** The GOARCH calendar's headings. "Fast Free" marks a fast-free week; "Today is Fast Free" an ordinary day. */
    private static final Map<String, Fast> LEVELS = Map.of(
            "Strict", Fast.STRICT,
            "Wine", Fast.WINE_OIL,
            "Fish", Fast.FISH,
            "Dairy", Fast.DAIRY,
            "Fast Free", Fast.FAST_FREE,
            "Today is Fast Free", Fast.NONE);

    @Test
    void everyDayMatchesTheGoarchCalendar() throws IOException {
        var calendar = new OrthodoxCalendar(ZoneOffset.UTC, Clock.systemUTC());
        List<String> mismatches = new ArrayList<>();
        int days = 0;
        for (String line : rows()) {
            if (line.isBlank() || line.startsWith("#")) continue;
            String[] cols = line.split("\t");
            LocalDate date = LocalDate.parse(cols[0]);
            Fast expected = LEVELS.get(cols[1]);
            assertTrue(expected != null, "unknown level " + cols[1]);
            Fast actual = calendar.of(date).fast();
            if (actual != expected) {
                mismatches.add(date + " " + date.getDayOfWeek() + ": GOARCH " + expected + ", ours " + actual);
            }
            days++;
        }
        assertTrue(days > 2500, "fixture too short: " + days);
        assertEquals(List.of(), mismatches, mismatches.size() + " of " + days + " days differ");
    }

    private static List<String> rows() throws IOException {
        try (InputStream in = GoarchFastingTest.class.getResourceAsStream("/goarch/fasting.tsv")) {
            assertTrue(in != null, "goarch/fasting.tsv missing");
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).lines().toList();
        }
    }
}
