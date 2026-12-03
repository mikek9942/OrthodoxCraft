package com.orthodoxcraft.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DurationsTest {

    @ParameterizedTest
    @CsvSource({"0, 0s", "59, 59s", "60, 1m", "61, 2m", "3600, 1h", "3601, 1h 1m", "86400, 24h", "83100, 23h 5m"})
    void format(long seconds, String text) {
        assertEquals(text, Durations.format(seconds));
    }
}
