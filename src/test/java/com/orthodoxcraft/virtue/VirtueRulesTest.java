package com.orthodoxcraft.virtue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.orthodoxcraft.core.Settings;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Pure rules: no server, no MockBukkit. */
class VirtueRulesTest {

    private static final List<Title> TITLES = Settings.DEFAULT_TITLES;

    @ParameterizedTest
    @CsvSource({
        "500, Venerable",
        "499, Righteous",
        "50, Pious",
        "0, Faithful",
        "-1, Lukewarm",
        "-200, Sinner",
        "-201, Prodigal"
    })
    void titleIsTheHighestWhoseMinimumIsMet(int score, String title) {
        assertEquals(title, VirtueRules.title(TITLES, score));
    }

    @Test
    void lowestTitleCatchesScoresBelowEveryMinimum() {
        assertEquals("Faithful", VirtueRules.title(List.of(new Title(50, "Pious"), new Title(0, "Faithful")), -5));
    }

    @Test
    void applyReportsATitleChange() {
        DeedOutcome o = VirtueRules.apply(TITLES, 49, 2);
        assertEquals(51, o.after());
        assertEquals(new VirtueSnapshot(51, "Pious"), o.now());
        assertTrue(o.titleChanged());
        assertFalse(VirtueRules.apply(TITLES, 10, 2).titleChanged());
    }

    @ParameterizedTest
    @CsvSource({"1000, 0, 0", "1000, 1000, 0", "1000, 1001, 1", "1000, 2000, 1", "1000, 2001, 2"})
    void secondsLeftRoundsUpAndStopsAtZero(long now, long readyAt, long left) {
        assertEquals(left, VirtueRules.secondsLeft(now, readyAt));
    }
}
