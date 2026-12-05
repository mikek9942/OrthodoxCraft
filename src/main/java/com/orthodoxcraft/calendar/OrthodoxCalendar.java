package com.orthodoxcraft.calendar;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.MonthDay;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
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
            return name().toLowerCase(Locale.ROOT).replace('_', '-');
        }

        /** Whether anything is forbidden today. */
        public boolean isFast() {
            return this != NONE && this != FAST_FREE;
        }
    }

    /** The fasting period or day a rule comes from. {@link #key()} names the {@code period.<key>} entry in messages.yml, which holds the text. */
    public enum Period {
        BRIGHT_WEEK,
        PALM_SUNDAY,
        LAZARUS_SATURDAY,
        HOLY_WEEK,
        GREAT_LENT,
        CHEESEFARE_WEEK,
        PUBLICAN_AND_PHARISEE,
        AFTER_PENTECOST,
        AFTER_NATIVITY,
        THEOPHANY,
        THEOPHANY_EVE,
        BEHEADING,
        ELEVATION,
        APOSTLES_FAST,
        DORMITION_FAST,
        NATIVITY_FAST,
        WEDNESDAY,
        FRIDAY;

        public String key() {
            return name().toLowerCase(Locale.ROOT).replace('_', '-');
        }
    }

    /** A feast or notable day. {@link #key()} names the {@code feast.<key>} entry in messages.yml, which holds the text. */
    public enum Feast {
        PASCHA,
        PALM_SUNDAY,
        HOLY_FRIDAY,
        CLEAN_MONDAY,
        ASCENSION,
        PENTECOST,
        NATIVITY,
        THEOPHANY,
        PRESENTATION,
        ANNUNCIATION,
        TRANSFIGURATION,
        DORMITION,
        NATIVITY_OF_THEOTOKOS,
        ELEVATION,
        ENTRANCE;

        public String key() {
            return name().toLowerCase(Locale.ROOT).replace('_', '-');
        }

        /** Pascha or one of the Twelve Great Feasts; Holy Friday and Clean Monday are fast days, not feasts. */
        // src: goarch-major-feasts
        // src: oca-feasts
        public boolean isGreat() {
            return this != HOLY_FRIDAY && this != CLEAN_MONDAY;
        }
    }

    /**
     * @param period why today's rule applies, null on an ordinary day
     * @param feast today's feast, null if none
     */
    public record Day(
            Fast fast, @Nullable Period period, @Nullable Feast feast) {}

    /** Days the Julian calendar runs behind the civil one, 1900-2099; used only to place Pascha. */
    private static final int JULIAN_OFFSET_DAYS = 13;

    private final Clock clock;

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
        return new Day(fast.fast(), fast.period(), feastOf(date));
    }

    // src: goarch-feasts
    /** Today's feast or notable day, independent of the fasting rule (null if none). */
    private @Nullable Feast feastOf(LocalDate date) {
        long o = paschalOffset(date);
        if (o == 0) return Feast.PASCHA;
        if (o == -7) return Feast.PALM_SUNDAY;
        if (o == -2) return Feast.HOLY_FRIDAY;
        if (o == -48) return Feast.CLEAN_MONDAY;
        if (o == 39) return Feast.ASCENSION;
        if (o == 49) return Feast.PENTECOST;
        if (isFixed(date, 12, 25)) return Feast.NATIVITY;
        if (isFixed(date, 1, 6)) return Feast.THEOPHANY;
        if (isFixed(date, 2, 2)) return Feast.PRESENTATION;
        if (isFixed(date, 3, 25)) return Feast.ANNUNCIATION;
        if (isFixed(date, 8, 6)) return Feast.TRANSFIGURATION;
        if (isFixed(date, 8, 15)) return Feast.DORMITION;
        if (isFixed(date, 9, 8)) return Feast.NATIVITY_OF_THEOTOKOS;
        if (isFixed(date, 9, 14)) return Feast.ELEVATION;
        if (isFixed(date, 11, 21)) return Feast.ENTRANCE;
        return null;
    }

    /**
     * The fasting rule for the day; the feast field is filled in by {@link #of}. Matches the GOARCH chapel calendar
     * day for day ({@code GoarchFastingTest}).
     */
    // src: goarch-calendar
    private Day fastOf(LocalDate date) {
        long o = paschalOffset(date);
        DayOfWeek dow = date.getDayOfWeek();
        boolean wedFri = dow == DayOfWeek.WEDNESDAY || dow == DayOfWeek.FRIDAY;
        boolean weekend = dow == DayOfWeek.SATURDAY || dow == DayOfWeek.SUNDAY;
        Period wedFriPeriod = dow == DayOfWeek.WEDNESDAY ? Period.WEDNESDAY : Period.FRIDAY;

        // Movable cycle. src: goarch-calendar, goarch-when-you-fast, oca-fasting
        if (o >= 0 && o <= 6) return new Day(Fast.FAST_FREE, Period.BRIGHT_WEEK, null);
        if (o == -7) return new Day(Fast.FISH, Period.PALM_SUNDAY, null);
        if (o == -8) return new Day(Fast.WINE_OIL, Period.LAZARUS_SATURDAY, null);
        if (o == -3) return new Day(Fast.WINE_OIL, Period.HOLY_WEEK, null);
        if (o >= -6 && o <= -1) return new Day(Fast.STRICT, Period.HOLY_WEEK, null);
        if (o >= -48 && o <= -9) {
            // Feasts and saints ease the day; weekends and the Thursday of the Great Canon take wine and oil.
            Fast fast = eased(date, o);
            if (fast == Fast.STRICT && (weekend || o == -17)) fast = Fast.WINE_OIL;
            return new Day(fast, Period.GREAT_LENT, null);
        }
        if (o >= -55 && o <= -49) return new Day(Fast.DAIRY, Period.CHEESEFARE_WEEK, null);
        // The Sunday of the Publican and Pharisee is an ordinary day; the week after it is fast-free.
        if (o >= -69 && o <= -64) return new Day(Fast.FAST_FREE, Period.PUBLICAN_AND_PHARISEE, null);
        // Pentecostarion: wine and oil on Wednesday and Friday; fish at Mid-Pentecost and the Apodosis of Pascha.
        if (o >= 7 && o <= 48) {
            if (!wedFri) return new Day(Fast.NONE, null, null);
            return new Day(o == 24 || o == 38 ? Fast.FISH : Fast.WINE_OIL, wedFriPeriod, null);
        }
        if (o >= 50 && o <= 55) return new Day(Fast.FAST_FREE, Period.AFTER_PENTECOST, null);

        // Fixed cycle
        if (inRange(date, 12, 25, 1, 4)) return new Day(Fast.FAST_FREE, Period.AFTER_NATIVITY, null);
        // Theophany lifts the Wednesday or Friday fast.
        if (isFixed(date, 1, 6)) return new Day(wedFri ? Fast.FAST_FREE : Fast.NONE, Period.THEOPHANY, null);
        // Strict fixed days take wine and oil at a weekend.
        Fast strictDay = weekend ? Fast.WINE_OIL : Fast.STRICT;
        if (isFixed(date, 1, 5)) return new Day(strictDay, Period.THEOPHANY_EVE, null);
        if (isFixed(date, 8, 29)) return new Day(strictDay, Period.BEHEADING, null);
        if (isFixed(date, 9, 14)) return new Day(strictDay, Period.ELEVATION, null);

        // Apostles' Fast: Monday after All Saints (Pascha + 57) through June 28; fish, Wednesday and Friday strict.
        // src: goarch-calendar, goarch-instructions
        LocalDate apostlesStart = pascha(date.getYear()).plusDays(57);
        LocalDate apostlesEnd = LocalDate.of(date.getYear(), 6, 28);
        if (!date.isBefore(apostlesStart) && !date.isAfter(apostlesEnd)) {
            return new Day(wedFri ? eased(date, o) : Fast.FISH, Period.APOSTLES_FAST, null);
        }

        // src: oca-fasting, goarch-calendar
        if (inRange(date, 8, 1, 8, 14)) {
            if (isFixed(date, 8, 6)) return new Day(Fast.FISH, Period.DORMITION_FAST, null);
            return new Day(strictDay, Period.DORMITION_FAST, null);
        }

        // Nativity Fast: fish, Wednesday and Friday strict, to Dec 11; wine and oil on St Spyridon (Dec 12); then
        // strict, wine and oil at weekends. src: goarch-calendar
        if (inRange(date, 11, 15, 12, 24)) {
            if (isFixed(date, 11, 21)) return new Day(Fast.FISH, Period.NATIVITY_FAST, null);
            if (isFixed(date, 12, 12)) return new Day(Fast.WINE_OIL, Period.NATIVITY_FAST, null);
            if (inRange(date, 12, 13, 12, 24)) {
                return new Day(weekend ? Fast.WINE_OIL : eased(date, o), Period.NATIVITY_FAST, null);
            }
            return new Day(wedFri ? eased(date, o) : Fast.FISH, Period.NATIVITY_FAST, null);
        }

        // src: goarch-fasting-pamphlet, goarch-calendar
        if (wedFri) return new Day(eased(date, o), wedFriPeriod, null);
        return new Day(Fast.NONE, null, null);
    }

    /** A strict day, eased to fish on a feast or to wine and oil on a saint's day the GOARCH calendar marks so. */
    // src: goarch-calendar
    private static Fast eased(LocalDate date, long paschalOffset) {
        MonthDay day = MonthDay.from(date);
        // A saint whose day falls on the Saturday of Souls before Meatfare Sunday is kept the day before.
        if (paschalOffset == -58) day = MonthDay.from(date.plusDays(1));
        if (FISH_DAYS.contains(day)) return Fast.FISH;
        if (WINE_OIL_DAYS.contains(day)) return Fast.WINE_OIL;
        return Fast.STRICT;
    }

    /** Feasts that bring fish to a strict day. src: goarch-calendar */
    private static final Set<MonthDay> FISH_DAYS =
            days("01-07", "02-02", "03-25", "06-24", "06-29", "08-15", "09-08", "11-14", "11-21");

    /**
     * Saints' days that bring wine and oil to a strict day: every date the GOARCH calendar marks Wine where the
     * season alone would be strict, 2024-2030. src: goarch-calendar
     */
    private static final Set<MonthDay> WINE_OIL_DAYS = days(
            "01-11", "01-14", "01-16", "01-17", "01-18", "01-20", "01-22", "01-25", "01-27", "01-30", "02-08", "02-10",
            "02-11", "02-17", "02-24", "03-09", "03-26", "04-25", "06-08", "06-30", "07-01", "07-02", "07-08", "07-17",
            "07-20", "07-22", "07-25", "07-26", "07-27", "08-31", "09-01", "09-06", "09-09", "09-13", "09-20", "09-23",
            "09-26", "10-01", "10-06", "10-23", "10-26", "11-01", "11-08", "11-12", "11-13", "11-16", "11-25", "11-30",
            "12-04", "12-05", "12-06", "12-09", "12-15", "12-17", "12-20");

    private static Set<MonthDay> days(String... monthDays) {
        return Stream.of(monthDays).map(md -> MonthDay.parse("--" + md)).collect(Collectors.toUnmodifiableSet());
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
