package com.orthodoxcraft.calendar;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import org.jspecify.annotations.Nullable;

/**
 * Works out the fasting rule and feast for a real-world date. Pure Java, no Bukkit. Valid for 1900-2099, where the
 * Julian calendar runs 13 days behind.
 */
public final class OrthodoxCalendar {

    /** Fasting level; {@link #key()} names the {@code fast.<key>} entry in messages.yml. */
    public enum Fast {
        NONE,
        FAST_FREE,
        MEAT,
        STRICT;

        public String key() {
            return name().toLowerCase().replace('_', '-');
        }
    }

    /**
     * @param reason the fasting period or day, empty if none
     * @param feast today's feast, null if none
     */
    public record Day(Fast fast, String reason, @Nullable String feast) {}

    private static final int JULIAN_OFFSET_DAYS = 13;

    private final ZoneId zone;
    private final boolean oldCalendar;

    public OrthodoxCalendar(ZoneId zone, boolean oldCalendar) {
        this.zone = zone;
        this.oldCalendar = oldCalendar;
    }

    public LocalDate today() {
        return LocalDate.now(zone);
    }

    public Day todayInfo() {
        return of(today());
    }

    /** Orthodox Pascha (Meeus' Julian algorithm), returned as a Gregorian date. */
    public static LocalDate pascha(int year) {
        int a = year % 4, b = year % 7, c = year % 19;
        int d = (19 * c + 15) % 30;
        int e = (2 * a + 4 * b - d + 34) % 7;
        int month = (d + e + 114) / 31;
        int day = ((d + e + 114) % 31) + 1;
        return LocalDate.of(year, month, day).plusDays(JULIAN_OFFSET_DAYS);
    }

    /** Days since Pascha (negative before it). */
    public long paschalOffset(LocalDate date) {
        return ChronoUnit.DAYS.between(pascha(date.getYear()), date);
    }

    /** Pascha through its leave-taking, the eve of Ascension. */
    public boolean isPaschalSeason(LocalDate date) {
        long o = paschalOffset(date);
        return o >= 0 && o <= 38;
    }

    public Day of(LocalDate date) {
        Day fast = fastOf(date);
        return new Day(fast.fast(), fast.reason(), feastOf(date));
    }

    /** Today's feast or notable day, independent of the fasting rule (null if none). */
    private @Nullable String feastOf(LocalDate date) {
        long o = paschalOffset(date);
        if (o == 0) return "Holy Pascha. Christ is Risen!";
        if (o == -7) return "Palm Sunday (fish permitted)";
        if (o == -2) return "Great and Holy Friday";
        if (o == -48) return "Clean Monday";
        if (o == 39) return "Ascension";
        if (o == 49) return "Pentecost";
        if (isFixed(date, 12, 25)) return "Nativity of Christ";
        if (isFixed(date, 1, 6)) return "Theophany";
        if (isFixed(date, 2, 2)) return "Meeting of the Lord";
        if (isFixed(date, 3, 25)) return "Annunciation";
        if (isFixed(date, 8, 6)) return "Transfiguration (fish permitted)";
        if (isFixed(date, 8, 15)) return "Dormition of the Theotokos";
        if (isFixed(date, 9, 8)) return "Nativity of the Theotokos";
        if (isFixed(date, 9, 14)) return "Elevation of the Holy Cross";
        if (isFixed(date, 11, 21)) return "Entry of the Theotokos into the Temple";
        return null;
    }

    /** The fasting rule for the day; the feast field is filled in by {@link #of}. */
    private Day fastOf(LocalDate date) {
        long o = paschalOffset(date);
        boolean wedFri = date.getDayOfWeek() == DayOfWeek.WEDNESDAY || date.getDayOfWeek() == DayOfWeek.FRIDAY;

        // Movable cycle
        if (o >= 0 && o <= 6) return new Day(Fast.FAST_FREE, "Bright Week", null);
        if (o == -7) return new Day(Fast.STRICT, "Palm Sunday", null);
        if (o >= -6 && o <= -1) return new Day(Fast.STRICT, "Holy Week", null);
        if (o >= -48 && o <= -8) return new Day(Fast.STRICT, "Great Lent", null);
        if (o >= -55 && o <= -49) return new Day(Fast.MEAT, "Cheesefare Week", null);
        if (o >= -70 && o <= -64) return new Day(Fast.FAST_FREE, "Week of the Publican and Pharisee", null);
        if (o == 39) return new Day(Fast.NONE, "", null);
        if (o >= 49 && o <= 55) return new Day(Fast.FAST_FREE, "Trinity Week", null);

        // Fixed cycle
        if (inRange(date, 12, 25, 1, 4)) return new Day(Fast.FAST_FREE, "Christmastide", null);
        if (isFixed(date, 1, 6)) return new Day(Fast.FAST_FREE, "Feast", null);
        if (isFixed(date, 1, 5)) return new Day(Fast.STRICT, "Eve of Theophany", null);
        if (isFixed(date, 8, 29)) return new Day(Fast.STRICT, "Beheading of St John the Forerunner", null);
        if (isFixed(date, 9, 14)) return new Day(Fast.STRICT, "Elevation of the Cross", null);

        // Apostles' Fast: Monday after All Saints (Pascha + 57) through June 28
        LocalDate apostlesStart = pascha(date.getYear()).plusDays(57);
        LocalDate apostlesEnd = fixed(date.getYear(), 6, 28);
        if (!date.isBefore(apostlesStart) && !date.isAfter(apostlesEnd)) {
            return new Day(Fast.STRICT, "Apostles' Fast", null);
        }
        if (inRange(date, 8, 1, 8, 14)) return new Day(Fast.STRICT, "Dormition Fast", null);
        if (inRange(date, 11, 15, 12, 24)) return new Day(Fast.STRICT, "Nativity Fast", null);

        if (wedFri) {
            return new Day(Fast.STRICT, date.getDayOfWeek() == DayOfWeek.WEDNESDAY ? "Wednesday" : "Friday", null);
        }
        return new Day(Fast.NONE, "", null);
    }

    /** A fixed feast's date in the given civil year, honouring the configured calendar. */
    private LocalDate fixed(int year, int month, int day) {
        LocalDate d = LocalDate.of(year, month, day);
        return oldCalendar ? d.plusDays(JULIAN_OFFSET_DAYS) : d;
    }

    private boolean isFixed(LocalDate date, int month, int day) {
        return date.equals(fixed(date.getYear(), month, day)) || date.equals(fixed(date.getYear() - 1, month, day));
    }

    /** Inclusive range of fixed dates; handles ranges and Julian shifts that cross New Year. */
    private boolean inRange(LocalDate date, int sm, int sd, int em, int ed) {
        for (int y = date.getYear() - 1; y <= date.getYear(); y++) {
            LocalDate start = fixed(y, sm, sd);
            LocalDate end = fixed(em < sm ? y + 1 : y, em, ed);
            if (!date.isBefore(start) && !date.isAfter(end)) return true;
        }
        return false;
    }
}
