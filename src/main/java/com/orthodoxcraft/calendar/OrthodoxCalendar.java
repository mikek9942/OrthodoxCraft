package com.orthodoxcraft.calendar;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import org.jspecify.annotations.Nullable;

/**
 * Works out the fasting rule and feast for a real-world date, following GOARCH (fixed feasts on the civil calendar).
 * Pure Java, no Bukkit. Pascha is valid for 1900-2099.
 */
public final class OrthodoxCalendar {

    /**
     * Fasting level, as on the GOARCH calendar; {@link #key()} names the {@code fast.<key>} entry in messages.yml.
     */
    // src: goarch-calendar
    public enum Fast {
        /** An ordinary day with no fast. */
        NONE,
        /** A fast-free week: no fast even on Wednesday and Friday. */
        FAST_FREE,
        /** No meat. */
        DAIRY,
        /** No meat, dairy or eggs. */
        FISH,
        /** No meat, dairy, eggs or fish. */
        WINE_OIL,
        /** No meat, dairy, eggs, fish, wine or oil. */
        STRICT;

        public String key() {
            return name().toLowerCase().replace('_', '-');
        }

        /** Whether anything is forbidden today. */
        public boolean isFast() {
            return this != NONE && this != FAST_FREE;
        }
    }

    /**
     * @param reason the fasting period or day, empty if none
     * @param feast today's feast, null if none
     */
    public record Day(Fast fast, String reason, @Nullable String feast) {}

    /** Days the Julian calendar runs behind the civil one, 1900-2099; used only to place Pascha. */
    private static final int JULIAN_OFFSET_DAYS = 13;

    private final Clock clock;

    public OrthodoxCalendar(ZoneId zone) {
        this(zone, Clock.systemUTC());
    }

    /** {@code clock} supplies the instant; {@code zone} decides which date that is. */
    public OrthodoxCalendar(ZoneId zone, Clock clock) {
        this.clock = clock.withZone(zone);
    }

    public LocalDate today() {
        return LocalDate.now(clock);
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

    // src: goarch-feasts
    /** Today's feast or notable day, independent of the fasting rule (null if none). */
    private @Nullable String feastOf(LocalDate date) {
        long o = paschalOffset(date);
        if (o == 0) return "Holy Pascha. Christ is Risen!";
        if (o == -7) return "Palm Sunday";
        if (o == -2) return "Great and Holy Friday";
        if (o == -48) return "Clean Monday";
        if (o == 39) return "Ascension";
        if (o == 49) return "Pentecost";
        if (isFixed(date, 12, 25)) return "Nativity of Christ";
        if (isFixed(date, 1, 6)) return "Theophany";
        if (isFixed(date, 2, 2)) return "Presentation of Christ in the Temple";
        if (isFixed(date, 3, 25)) return "Annunciation";
        if (isFixed(date, 8, 6)) return "Transfiguration";
        if (isFixed(date, 8, 15)) return "Dormition of the Theotokos";
        if (isFixed(date, 9, 8)) return "Nativity of the Theotokos";
        if (isFixed(date, 9, 14)) return "Elevation of the Holy Cross";
        if (isFixed(date, 11, 21)) return "Entrance of the Theotokos into the Temple";
        return null;
    }

    /** The fasting rule for the day; the feast field is filled in by {@link #of}. GOARCH usage where sources differ. */
    private Day fastOf(LocalDate date) {
        long o = paschalOffset(date);
        DayOfWeek dow = date.getDayOfWeek();
        boolean wedFri = dow == DayOfWeek.WEDNESDAY || dow == DayOfWeek.FRIDAY;
        boolean weekend = dow == DayOfWeek.SATURDAY || dow == DayOfWeek.SUNDAY;

        // Movable cycle. src: goarch-calendar, goarch-when-you-fast, oca-fasting
        if (o >= 0 && o <= 6) return new Day(Fast.FAST_FREE, "Bright Week", null);
        if (o == -7) return new Day(Fast.FISH, "Palm Sunday", null);
        if (o == -8) return new Day(Fast.WINE_OIL, "Lazarus Saturday", null);
        if (o == -3) return new Day(Fast.WINE_OIL, "Holy Week", null);
        if (o >= -6 && o <= -1) return new Day(Fast.STRICT, "Holy Week", null);
        if (o >= -48 && o <= -9) {
            if (isFixed(date, 3, 25)) return new Day(Fast.FISH, "Great Lent", null);
            return new Day(weekend ? Fast.WINE_OIL : Fast.STRICT, "Great Lent", null);
        }
        if (o >= -55 && o <= -49) return new Day(Fast.DAIRY, "Cheesefare Week", null);
        if (o >= -70 && o <= -64) return new Day(Fast.FAST_FREE, "Week of the Publican and Pharisee", null);
        if (o == 39) return new Day(Fast.NONE, "", null);
        if (o >= 49 && o <= 55) return new Day(Fast.FAST_FREE, "Week after Pentecost", null);

        // Fixed cycle
        if (inRange(date, 12, 25, 1, 4)) return new Day(Fast.FAST_FREE, "After the Nativity", null);
        if (isFixed(date, 1, 6)) return new Day(Fast.FAST_FREE, "Feast", null);
        if (isFixed(date, 1, 5)) return new Day(Fast.STRICT, "Eve of Theophany", null);
        if (isFixed(date, 8, 29)) return new Day(Fast.STRICT, "Beheading of St John the Forerunner", null);
        if (isFixed(date, 9, 14)) return new Day(Fast.STRICT, "Elevation of the Holy Cross", null);

        // Apostles' Fast: Monday after All Saints (Pascha + 57) through June 28, Typikon pattern.
        // src: oca-fasting, goarch-instructions
        LocalDate apostlesStart = pascha(date.getYear()).plusDays(57);
        LocalDate apostlesEnd = LocalDate.of(date.getYear(), 6, 28);
        if (!date.isBefore(apostlesStart) && !date.isAfter(apostlesEnd)) {
            return new Day(typikonDay(dow), "Apostles' Fast", null);
        }

        // src: oca-fasting, goarch-calendar
        if (inRange(date, 8, 1, 8, 14)) {
            if (isFixed(date, 8, 6)) return new Day(Fast.FISH, "Dormition Fast", null);
            return new Day(weekend ? Fast.WINE_OIL : Fast.STRICT, "Dormition Fast", null);
        }

        // Nativity Fast: fish except Wed/Fri through St Spyridon (Dec 12); then strict, wine and oil at weekends.
        // src: goarch-church-calendar, goarch-nativity-fast
        if (inRange(date, 11, 15, 12, 24)) {
            if (isFixed(date, 11, 21)) return new Day(Fast.FISH, "Nativity Fast", null);
            if (inRange(date, 12, 13, 12, 24)) {
                return new Day(weekend ? Fast.WINE_OIL : Fast.STRICT, "Nativity Fast", null);
            }
            if (wedFri) return new Day(wedFriRule(date), "Nativity Fast", null);
            return new Day(Fast.FISH, "Nativity Fast", null);
        }

        // src: goarch-fasting-pamphlet, goarch-calendar
        if (wedFri) return new Day(wedFriRule(date), dow == DayOfWeek.WEDNESDAY ? "Wednesday" : "Friday", null);
        return new Day(Fast.NONE, "", null);
    }

    /** Typikon pattern for the Apostles' Fast: Mon/Wed/Fri strict, Tue/Thu wine and oil, Sat/Sun fish. */
    private static Fast typikonDay(DayOfWeek dow) {
        return switch (dow) {
            case MONDAY, WEDNESDAY, FRIDAY -> Fast.STRICT;
            case TUESDAY, THURSDAY -> Fast.WINE_OIL;
            case SATURDAY, SUNDAY -> Fast.FISH;
        };
    }

    /** A Wednesday or Friday: fish on a great feast, wine and oil on a major saint, otherwise strict. */
    private Fast wedFriRule(LocalDate date) {
        if (isFixed(date, 2, 2) || isFixed(date, 8, 15) || isFixed(date, 9, 8)) return Fast.FISH;
        // Saints the GOARCH calendar marks wine and oil on a Wednesday or Friday. src: goarch-calendar
        if (isFixed(date, 11, 13) || isFixed(date, 11, 25) || isFixed(date, 12, 4) || isFixed(date, 12, 6)) {
            return Fast.WINE_OIL;
        }
        return Fast.STRICT;
    }

    private static boolean isFixed(LocalDate date, int month, int day) {
        return date.getMonthValue() == month && date.getDayOfMonth() == day;
    }

    /** Inclusive range of fixed dates; handles ranges that cross New Year. */
    private static boolean inRange(LocalDate date, int sm, int sd, int em, int ed) {
        int d = date.getMonthValue() * 100 + date.getDayOfMonth();
        int start = sm * 100 + sd, end = em * 100 + ed;
        return start <= end ? d >= start && d <= end : d >= start || d <= end;
    }
}
