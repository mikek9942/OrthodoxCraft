package com.orthodoxcraft.calendar;

import com.orthodoxcraft.Settings;
import com.orthodoxcraft.calendar.OrthodoxCalendar.Feast;
import com.orthodoxcraft.core.Feature;
import java.time.LocalDate;
import java.util.Optional;
import java.util.OptionalInt;

/**
 * The one rule for {@code features.feast-events}: on a great feast, the midnight bell and announcement, the cap line on
 * join and the raised virtue cap all apply, or (when the toggle is off) none do and the day counts as ordinary.
 */
public final class FeastEvents {

    private FeastEvents() {}

    /** The great feast on {@code date}, if there is one and feast events are on. */
    // src: goarch-major-feasts
    public static Optional<Feast> greatFeast(Settings s, OrthodoxCalendar cal, LocalDate date) {
        if (!s.enabled(Feature.FEAST_EVENTS)) return Optional.empty();
        Feast feast = cal.of(date).feast();
        return feast != null && feast.isGreat() ? Optional.of(feast) : Optional.empty();
    }

    /** Whether {@code date} is a great feast with feast events on; this is what raises the virtue cap. */
    public static boolean on(Settings s, OrthodoxCalendar cal, LocalDate date) {
        return greatFeast(s, cal, date).isPresent();
    }

    /** The raised virtue cap on {@code date}: only on a great feast with feast events on, and above the daily cap. */
    public static OptionalInt raisedCap(Settings s, OrthodoxCalendar cal, LocalDate date) {
        return on(s, cal, date) ? s.virtue().balance().raisedCap() : OptionalInt.empty();
    }
}
