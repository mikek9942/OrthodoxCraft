package com.orthodoxcraft.fasting;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.orthodoxcraft.calendar.OrthodoxCalendar.Fast;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FastRulesTest {

    @ParameterizedTest(name = "{0} + {1} -> {2}")
    @CsvSource({
        "NONE, MEAT, false",
        "FAST_FREE, MEAT, false",
        "DAIRY, MEAT, true",
        "DAIRY, DAIRY, false",
        "DAIRY, FISH, false",
        "FISH, MEAT, true",
        "FISH, DAIRY, true",
        "FISH, FISH, false",
        "WINE_OIL, FISH, true",
        "WINE_OIL, OTHER, false",
        "STRICT, MEAT, true",
        "STRICT, DAIRY, true",
        "STRICT, FISH, true",
        "STRICT, OTHER, false",
    })
    void foodBreaksFast(Fast fast, FoodKind food, boolean breaks) {
        assertEquals(breaks, FastRules.breaks(fast, food));
    }
}
