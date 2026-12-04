package com.orthodoxcraft.virtue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.orthodoxcraft.core.Settings;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Pure rules: no server, no MockBukkit. */
class VirtueRulesTest {

    private static final List<Title> TITLES = Settings.DEFAULT_TITLES;
    private static final VirtueBalance B = VirtueBalance.DEFAULT;

    @ParameterizedTest
    @CsvSource({
        "100, Venerable",
        "90, Venerable",
        "89, Righteous",
        "60, Righteous",
        "59, Pious",
        "25, Pious",
        "24, Faithful",
        "0, Faithful",
        "-24, Faithful",
        "-25, Lukewarm",
        "-59, Lukewarm",
        "-60, Sinner",
        "-89, Sinner",
        "-90, Prodigal",
        "-100, Prodigal"
    })
    void titlesAreSymmetricAroundZero(int score, String title) {
        assertEquals(title, VirtueRules.title(TITLES, score));
    }

    @Test
    void lowestTitleCatchesScoresBelowEveryMinimum() {
        assertEquals("Faithful", VirtueRules.title(List.of(new Title(50, "Pious"), new Title(0, "Faithful")), -5));
    }

    @Test
    void nextIsTheTitleJustAbove() {
        assertEquals("Pious", VirtueRules.next(TITLES, 0).name());
        assertEquals("Faithful", VirtueRules.next(TITLES, -30).name());
        assertNull(VirtueRules.next(TITLES, 95));
    }

    @Test
    void crossingAThresholdChangesTitle() {
        DeedOutcome o = VirtueRules.apply(TITLES, B, 24, 0, 2);
        assertEquals(26, o.after());
        assertEquals("Pious", o.now().title().name());
        assertTrue(o.titleChanged());
        assertFalse(VirtueRules.apply(TITLES, B, 10, 0, 2).titleChanged());
    }

    @ParameterizedTest(name = "score {0}, gained {1}, deed {2} -> {3} ({4})")
    @CsvSource({
        // losses: full, down to the floor, never capped
        "0, 10, -20, -20, NONE",
        "-95, 0, -20, -5, FLOOR",
        // gains: full below 60, halved (rounded up) from 60
        "0, 0, 2, 2, NONE",
        "59, 0, 3, 3, NONE",
        "60, 0, 2, 1, NONE",
        "60, 0, 3, 2, NONE",
        "60, 0, 1, 1, NONE",
        // daily cap
        "0, 9, 2, 1, DAILY_CAP",
        "0, 10, 2, 0, DAILY_CAP",
        "0, 12, 2, 0, DAILY_CAP",
        // ceiling
        "99, 0, 4, 1, CEILING", // halved to 2, one point of room
        "100, 0, 2, 0, CEILING"
    })
    void deedPoints(int score, int gainedToday, int points, int applied, DeedOutcome.Limit limit) {
        DeedOutcome o = VirtueRules.apply(TITLES, B, score, gainedToday, points);
        assertEquals(applied, o.points());
        assertEquals(score + applied, o.after());
        assertEquals(limit, o.limit());
    }

    @Test
    void outOfRangeScoresAreClampedFirst() {
        DeedOutcome o = VirtueRules.apply(TITLES, B, 500, 0, 2);
        assertEquals(100, o.before());
        assertEquals(100, o.after());
        assertEquals(-100, VirtueRules.clamp(B, -300));
    }

    @ParameterizedTest
    @CsvSource({
        "-80, -55", // half is 40, capped at 25
        "-55, -30",
        "-30, -15",
        "-15, -7", // 7.5 rounds up to 8 recovered
        "-1, 0",
        "0, 0",
        "40, 40"
    })
    void confessionRecoversHalfUpTo25(int before, int after) {
        assertEquals(after, VirtueRules.confessed(B, before));
    }

    @Test
    void onlyNegativeScoresCanConfess() {
        assertTrue(VirtueRules.canConfess(-1));
        assertFalse(VirtueRules.canConfess(0));
    }

    @ParameterizedTest
    @CsvSource({"1000, 0, 0", "1000, 1000, 0", "1000, 1001, 1", "1000, 2000, 1", "1000, 2001, 2"})
    void secondsLeftRoundsUpAndStopsAtZero(long now, long readyAt, long left) {
        assertEquals(left, VirtueRules.secondsLeft(now, readyAt));
    }

    @ParameterizedTest
    @CsvSource({
        "-100, 0.0", // lowest band starts at the range minimum
        "-95, 0.4545454545",
        "-24, 0.0",
        "0, 0.4897959183",
        "24, 0.9795918367",
        "25, 0.0",
        "30, 0.1428571428",
        "89, 0.9666666667",
        "90, 1.0", // top title
        "100, 1.0",
        "500, 1.0"
    })
    void progressRunsThroughEachTitleBand(int score, double expected) {
        assertEquals(expected, VirtueRules.progress(TITLES, B, score), 1e-6);
    }
}
