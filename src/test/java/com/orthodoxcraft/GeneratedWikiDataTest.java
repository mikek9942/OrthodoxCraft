package com.orthodoxcraft;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import com.orthodoxcraft.calendar.OrthodoxCalendar;
import com.orthodoxcraft.calendar.OrthodoxCalendar.Day;
import com.orthodoxcraft.calendar.OrthodoxCalendar.Fast;
import com.orthodoxcraft.calendar.OrthodoxCalendar.Feast;
import com.orthodoxcraft.calendar.OrthodoxCalendar.Period;
import com.orthodoxcraft.chat.PaschalGreeting;
import com.orthodoxcraft.chat.PaschalGreetingListener;
import com.orthodoxcraft.core.SoundSettings;
import com.orthodoxcraft.devotion.DevotionService;
import com.orthodoxcraft.devotion.DevotionSettings;
import com.orthodoxcraft.devotion.PriestSubcommand;
import com.orthodoxcraft.integrations.PlaceholderValues;
import com.orthodoxcraft.virtue.VirtueCommand;
import com.orthodoxcraft.virtue.VirtueSettings;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.MonthDay;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;

/**
 * Exports facts the wiki shows from the code that decides them, to {@code wiki/src/data/generated/*.json}, and fails
 * if the committed files are stale. The wiki renders from these files and its tests check them against its own copy.
 *
 * <p>Regenerate: {@code ./gradlew test --tests com.orthodoxcraft.GeneratedWikiDataTest -Pregenerate}
 */
class GeneratedWikiDataTest {

    private static final Path DIR = Path.of("wiki/src/data/generated");
    private static final String REGENERATE =
            "./gradlew test --tests com.orthodoxcraft.GeneratedWikiDataTest -Pregenerate";

    /** Years sampled to find each date's rule on every weekday. */
    private static final int FROM = 2000, TO = 2040;
    /** Years listed for Pascha (the range OrthodoxCalendar.pascha is valid for). */
    private static final int PASCHA_FROM = 1900, PASCHA_TO = 2099;
    /** Days around Pascha that belong to the movable cycle. */
    private static final int MOVABLE_FROM = -70, MOVABLE_TO = 56;
    /** The movable pseudo-period of eased Wednesdays and Fridays between Pascha and Pentecost. */
    private static final String PENTECOSTARION = "pentecostarion";
    /** A /fast sample for the commands page. */
    private static final LocalDate SAMPLE = LocalDate.of(2026, 11, 30);

    private static final DateTimeFormatter MM_DD = DateTimeFormatter.ofPattern("MM-dd");

    private final OrthodoxCalendar cal = new OrthodoxCalendar(ZoneOffset.UTC, java.time.Clock.systemUTC());

    @Test
    void calendarJsonIsCurrent() throws IOException {
        check("calendar.json", calendar());
    }

    @Test
    void constantsJsonIsCurrent() throws IOException {
        check("constants.json", constants());
    }

    // ---------- calendar.json ----------

    private Map<String, Object> calendar() {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("_generated", "By GeneratedWikiDataTest from OrthodoxCalendar. Regenerate: " + REGENERATE);
        Map<String, Object> pascha = new LinkedHashMap<>();
        pascha.put("from", PASCHA_FROM);
        pascha.put("to", PASCHA_TO);
        Map<String, Object> dates = new LinkedHashMap<>();
        for (int y = PASCHA_FROM; y <= PASCHA_TO; y++)
            dates.put(String.valueOf(y), OrthodoxCalendar.pascha(y).toString());
        pascha.put("dates", dates);
        out.put("pascha", pascha);
        movable(out);
        fixed(out);
        out.put("apostles", apostles());
        out.put("feasts", feasts());
        Day day = cal.of(SAMPLE);
        Map<String, Object> sample = new LinkedHashMap<>();
        sample.put("date", SAMPLE.toString());
        sample.put("fast", day.fast().key());
        sample.put("period", day.period() == null ? null : day.period().key());
        sample.put("feast", day.feast() == null ? null : day.feast().key());
        sample.put("pascha", OrthodoxCalendar.pascha(SAMPLE.getYear()).toString());
        out.put("fastSample", sample);
        return out;
    }

    private static boolean ordinary(@Nullable Period p) {
        return p == null || p == Period.WEDNESDAY || p == Period.FRIDAY;
    }

    private static String weekday(DayOfWeek d) {
        return d.name().substring(0, 3).toLowerCase(Locale.ROOT);
    }

    /**
     * Movable periods by days from Pascha; the days that break a period's weekday pattern (the Thursday of the Great
     * Canon); and the fixed dates inside them that change the rule. Wednesdays and Fridays the Paschal season eases
     * every year form the pseudo-period {@value #PENTECOSTARION}.
     */
    private void movable(Map<String, Object> out) {
        record Segment(String period, int from, int to, Map<DayOfWeek, Fast> fast) {}
        List<Segment> segments = new ArrayList<>();
        List<Object> days = new ArrayList<>();
        Map<String, Map<String, Object>> exceptions = new TreeMap<>();
        for (int o = MOVABLE_FROM; o <= MOVABLE_TO; o++) {
            Map<Fast, Integer> counts = new EnumMap<>(Fast.class);
            Map<LocalDate, Day> samples = new LinkedHashMap<>();
            Set<Fast> ordinaryFasts = EnumSet.noneOf(Fast.class);
            Period period = null;
            for (int y = FROM; y <= TO; y++) {
                LocalDate date = OrthodoxCalendar.pascha(y).plusDays(o);
                Day day = cal.of(date);
                if (ordinary(day.period())) {
                    ordinaryFasts.add(day.fast());
                    continue;
                }
                if (period != null && period != day.period())
                    fail("Pascha " + o + " is " + period + " and " + day.period());
                period = day.period();
                samples.put(date, day);
                counts.merge(day.fast(), 1, Integer::sum);
            }
            String key;
            Fast normal;
            if (period != null) {
                if (!ordinaryFasts.isEmpty()) fail("Pascha " + o + " is sometimes " + period + ", sometimes ordinary");
                key = period.key();
                normal = counts.entrySet().stream()
                        .max(Map.Entry.comparingByValue())
                        .orElseThrow()
                        .getKey();
            } else if (ordinaryFasts.size() == 1
                    && ordinaryFasts.iterator().next().isFast()
                    && !ordinaryFasts.contains(Fast.STRICT)) {
                key = PENTECOSTARION;
                normal = ordinaryFasts.iterator().next();
            } else continue;
            for (var e : samples.entrySet()) {
                if (e.getValue().fast() == normal) continue;
                Map<String, Object> ex = new LinkedHashMap<>();
                ex.put("date", e.getKey().format(MM_DD));
                ex.put("period", key);
                ex.put("fast", e.getValue().fast().key());
                exceptions.put(ex.toString(), ex);
            }
            DayOfWeek dow = DayOfWeek.SUNDAY.plus(o);
            Segment last = segments.isEmpty() ? null : segments.getLast();
            // The pseudo-period skips the ordinary days between its Wednesdays and Fridays.
            if (last != null && last.period.equals(key) && (last.to == o - 1 || key.equals(PENTECOSTARION))) {
                Fast before = last.fast.putIfAbsent(dow, normal);
                if (before != null && before != normal) {
                    Map<String, Object> d = new LinkedHashMap<>();
                    d.put("offset", o);
                    d.put("period", key);
                    d.put("fast", normal.key());
                    days.add(d);
                }
                segments.set(segments.size() - 1, new Segment(key, last.from, o, last.fast));
            } else {
                Map<DayOfWeek, Fast> fast = new EnumMap<>(DayOfWeek.class);
                fast.put(dow, normal);
                segments.add(new Segment(key, o, o, fast));
            }
        }
        out.put(
                "movable",
                segments.stream()
                        .map(s -> {
                            Map<String, Object> m = new LinkedHashMap<>();
                            m.put("period", s.period);
                            m.put("from", s.from);
                            m.put("to", s.to);
                            m.put("fast", byWeekday(s.fast));
                            return (Object) m;
                        })
                        .toList());
        out.put("movableDays", days);
        out.put("movableExceptions", new ArrayList<>(exceptions.values()));
    }

    private static Map<String, Object> byWeekday(Map<DayOfWeek, Fast> fast) {
        Map<String, Object> m = new LinkedHashMap<>();
        fast.forEach((d, f) -> m.put(weekday(d), f.key()));
        return m;
    }

    /** A fixed date's rule on each weekday, from the years where the movable cycle and Apostles' Fast don't cover it. */
    private record DateRule(MonthDay date, @Nullable Period period, Map<DayOfWeek, Fast> fast) {}

    private DateRule ruleOf(MonthDay md) {
        Period period = null;
        boolean ordinary = false;
        Map<DayOfWeek, Fast> fast = new EnumMap<>(DayOfWeek.class);
        for (int y = FROM; y <= TO; y++) {
            LocalDate date = md.atYear(y);
            long o = cal.paschalOffset(date);
            if (o >= MOVABLE_FROM && o <= MOVABLE_TO) continue;
            Day day = cal.of(date);
            if (day.period() == Period.APOSTLES_FAST) continue;
            if (ordinary(day.period())) ordinary = true;
            else if (period != null && period != day.period()) fail(md + " is " + period + " and " + day.period());
            else period = day.period();
            Fast before = fast.put(date.getDayOfWeek(), day.fast());
            if (before != null && before != day.fast())
                fail(md + " on " + date.getDayOfWeek() + " is " + before + " and " + day.fast());
        }
        if (period != null && ordinary) fail(md + " is sometimes " + period + ", sometimes ordinary");
        if (period != null) assertEquals(7, fast.size(), md + " not sampled on every weekday");
        return new DateRule(md, period, fast);
    }

    /**
     * Fixed periods as runs of dates with the same weekday pattern (the Nativity Fast splits at St Spyridon); single
     * dates that break a run's pattern are exceptions. Wednesday and Friday exceptions outside the fasts go in weekly.
     */
    private void fixed(Map<String, Object> out) {
        // The church year: 1 September to 31 August. Non-leap, so 29 February is skipped.
        List<DateRule> year = new ArrayList<>();
        for (LocalDate d = LocalDate.of(2001, 9, 1); d.getYear() == 2001 || d.getMonthValue() < 9; d = d.plusDays(1))
            year.add(ruleOf(MonthDay.from(d)));

        List<Object> weekly = new ArrayList<>();
        for (DateRule r : year) {
            if (r.period != null) continue;
            Fast wed = r.fast.get(DayOfWeek.WEDNESDAY), fri = r.fast.get(DayOfWeek.FRIDAY);
            if (wed == null || fri == null) continue; // always inside the movable cycle
            assertEquals(wed, fri, r.date + ": Wednesday and Friday differ");
            if (wed == Fast.STRICT) continue;
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("date", r.date.format(MM_DD));
            m.put("fast", wed.key());
            weekly.add(m);
        }

        List<Object> segments = new ArrayList<>();
        List<Object> exceptions = new ArrayList<>();
        for (int i = 0; i < year.size(); ) {
            Period period = year.get(i).period;
            int end = i;
            while (end + 1 < year.size() && year.get(end + 1).period == period) end++;
            if (period != null) {
                List<DateRule> run = year.subList(i, end + 1);
                Map<String, Object> seg = null;
                Map<DayOfWeek, Fast> base = run.getFirst().fast;
                for (int j = 0; j < run.size(); j++) {
                    DateRule r = run.get(j);
                    // A date that differs from the run so far is an exception, unless its rule is the most common one
                    // from here on: then the rule changes (after St Spyridon) and a new segment starts.
                    boolean exception = !r.fast.equals(base) && !rulesFromHere(run, j);
                    if (exception) {
                        exceptions.add(exception(r, base));
                        continue;
                    }
                    base = r.fast;
                    if (seg == null || !seg.get("fast").equals(byWeekday(r.fast))) {
                        seg = new LinkedHashMap<>();
                        seg.put("period", period.key());
                        seg.put("from", r.date.format(MM_DD));
                        seg.put("to", r.date.format(MM_DD));
                        seg.put("fast", byWeekday(r.fast));
                        segments.add(seg);
                    } else seg.put("to", r.date.format(MM_DD));
                }
            }
            i = end + 1;
        }
        out.put("fixed", segments);
        out.put("fixedExceptions", exceptions);
        out.put("weekly", weekly);
    }

    /** Whether {@code run[j]}'s rule is the most common one from it to the end of the run (saints' days aside). */
    private static boolean rulesFromHere(List<DateRule> run, int j) {
        Map<Map<DayOfWeek, Fast>, Integer> counts = new LinkedHashMap<>();
        for (DateRule r : run.subList(j, run.size())) counts.merge(r.fast, 1, Integer::sum);
        Map<DayOfWeek, Fast> mine = run.get(j).fast;
        return counts.entrySet().stream().allMatch(e -> e.getKey().equals(mine) || e.getValue() < counts.get(mine));
    }

    /** A date that breaks its period's pattern: the whole day's level if it's the same every weekday. */
    private static Map<String, Object> exception(DateRule r, Map<DayOfWeek, Fast> around) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("date", r.date.format(MM_DD));
        m.put("period", Objects.requireNonNull(r.period).key());
        if (new LinkedHashSet<>(r.fast.values()).size() == 1) {
            m.put("days", "all");
            m.put("fast", r.fast.values().iterator().next().key());
            return m;
        }
        Set<String> days = new LinkedHashSet<>();
        Fast level = null;
        for (DayOfWeek d : DayOfWeek.values()) {
            if (r.fast.get(d) == around.get(d)) continue;
            if (level != null && level != r.fast.get(d)) fail(r.date + " breaks its period in two ways");
            level = r.fast.get(d);
            days.add(weekday(d));
        }
        m.put("days", new ArrayList<>(days));
        m.put("fast", Objects.requireNonNull(level).key());
        return m;
    }

    /**
     * The Apostles' Fast: start (days from Pascha), end date, weekday pattern, and length each year. The pattern is each
     * weekday's usual level; feasts and saints that ease a Wednesday or Friday are the same as outside the fast.
     */
    private Map<String, Object> apostles() {
        Map<String, Object> m = new LinkedHashMap<>();
        Long start = null;
        MonthDay end = null;
        Map<DayOfWeek, Map<Fast, Integer>> counts = new EnumMap<>(DayOfWeek.class);
        Map<String, Object> days = new LinkedHashMap<>();
        for (int y = FROM; y <= TO; y++) {
            int count = 0;
            for (LocalDate d = LocalDate.of(y, 5, 1); d.getMonthValue() < 8; d = d.plusDays(1)) {
                Day day = cal.of(d);
                if (day.period() != Period.APOSTLES_FAST) continue;
                if (count++ == 0) {
                    long o = cal.paschalOffset(d);
                    if (start != null && start != o) fail("Apostles' Fast starts at Pascha + " + start + " and " + o);
                    start = o;
                }
                MonthDay md = MonthDay.from(d);
                if (end == null || md.isAfter(end)) end = md;
                counts.computeIfAbsent(d.getDayOfWeek(), k -> new EnumMap<>(Fast.class))
                        .merge(day.fast(), 1, Integer::sum);
            }
            days.put(String.valueOf(y), count);
        }
        Map<DayOfWeek, Fast> fast = new EnumMap<>(DayOfWeek.class);
        counts.forEach((d, c) -> fast.put(
                d,
                c.entrySet().stream()
                        .max(Map.Entry.comparingByValue())
                        .orElseThrow()
                        .getKey()));
        m.put("startOffset", start);
        m.put("end", Objects.requireNonNull(end).format(MM_DD));
        m.put("fast", byWeekday(fast));
        m.put("days", days);
        return m;
    }

    /** Every feast: a fixed date or days from Pascha, and whether it's Pascha or a Great Feast. */
    private List<Object> feasts() {
        Map<Feast, Set<String>> dates = new EnumMap<>(Feast.class);
        Map<Feast, Set<Long>> offsets = new EnumMap<>(Feast.class);
        for (int y = FROM; y <= TO; y++) {
            for (LocalDate d = LocalDate.of(y, 1, 1); d.getYear() == y; d = d.plusDays(1)) {
                Feast f = cal.of(d).feast();
                if (f == null) continue;
                dates.computeIfAbsent(f, k -> new LinkedHashSet<>()).add(d.format(MM_DD));
                offsets.computeIfAbsent(f, k -> new LinkedHashSet<>()).add(cal.paschalOffset(d));
            }
        }
        List<Object> out = new ArrayList<>();
        for (Feast f : Feast.values()) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("feast", f.key());
            m.put("great", f.isGreat());
            if (dates.get(f).size() == 1) m.put("date", dates.get(f).iterator().next());
            else {
                assertEquals(1, offsets.get(f).size(), f + " is neither fixed nor movable");
                long o = offsets.get(f).iterator().next();
                m.put("offset", o);
                m.put(
                        "fast",
                        cal.of(OrthodoxCalendar.pascha(2026).plusDays(o)).fast().key());
            }
            out.add(m);
        }
        return out;
    }

    // ---------- constants.json ----------

    private static Map<String, Object> constants() {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("_generated", "By GeneratedWikiDataTest from plugin constants. Regenerate: " + REGENERATE);

        Map<String, Object> pray = new LinkedHashMap<>();
        MockBukkit.mock(); // PotionEffectType reads the server's registry
        try {
            pray.put("effect", DevotionService.PRAYER_EFFECT.getKey().getKey());
        } finally {
            MockBukkit.unmock();
        }
        pray.put("level", DevotionService.PRAYER_AMPLIFIER + 1);
        out.put("prayEffect", pray);

        out.put("placeholders", PlaceholderValues.NAMES);
        out.put("virtueTop", VirtueCommand.TOP);
        out.put("priestRemoveRadius", PriestSubcommand.REMOVE_RADIUS);
        out.put("paschalReplyWindowSeconds", PaschalGreetingListener.REPLY_WINDOW_MS / 1000);
        Map<String, Object> greeting = new LinkedHashMap<>();
        greeting.put("greeting", PaschalGreeting.GREETING.pattern());
        greeting.put("reply", PaschalGreeting.REPLY.pattern());
        out.put("paschalGreeting", greeting);

        // Validation bounds for config.yml values the wiki states.
        Map<String, Object> ranges = new LinkedHashMap<>();
        ranges.put("lecternRadius", range(DevotionSettings.MIN_RADIUS, DevotionSettings.MAX_RADIUS));
        ranges.put("prayerRegenSeconds", range(0, DevotionSettings.MAX_REGEN_SECONDS));
        ranges.put("soundVolume", range(SoundSettings.MIN_VOLUME, SoundSettings.MAX_VOLUME));
        ranges.put("soundPitch", range(SoundSettings.MIN_PITCH, SoundSettings.MAX_PITCH));
        ranges.put("titleHearts", range(VirtueSettings.MIN_HEARTS, VirtueSettings.MAX_HEARTS));
        out.put("ranges", ranges);
        return out;
    }

    private static Map<String, Object> range(Number min, Number max) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("min", min);
        m.put("max", max);
        return m;
    }

    // ---------- writing ----------

    private static void check(String file, Map<String, Object> data) throws IOException {
        Path path = DIR.resolve(file);
        String json = json(data, "") + "\n";
        if (Boolean.getBoolean("oc.regenerate")) {
            Files.createDirectories(DIR);
            Files.writeString(path, json, StandardCharsets.UTF_8);
            return;
        }
        String committed = Files.exists(path)
                ? Files.readString(path, StandardCharsets.UTF_8).replace("\r\n", "\n")
                : "";
        if (!json.equals(committed))
            fail(path + " is stale or missing. Regenerate it and commit the result: " + REGENERATE);
    }

    /**
     * Pretty JSON. The top-level object is always multi-line; below it, objects of at most 8 primitives and arrays of
     * primitives stay on one line.
     */
    private static String json(@Nullable Object v, String indent) {
        if (v == null) return "null";
        if (v instanceof String s) return quote(s);
        if (v instanceof Double d && d == Math.rint(d)) return String.valueOf(d.longValue());
        if (v instanceof Number || v instanceof Boolean) return v.toString();
        String inner = indent + "  ";
        if (v instanceof Map<?, ?> map) {
            if (!indent.isEmpty()
                    && map.size() <= 8
                    && map.values().stream().allMatch(GeneratedWikiDataTest::primitive)) {
                List<String> parts = new ArrayList<>();
                map.forEach((k, x) -> parts.add(quote(k.toString()) + ": " + json(x, inner)));
                return "{ " + String.join(", ", parts) + " }";
            }
            List<String> parts = new ArrayList<>();
            map.forEach((k, x) -> parts.add(inner + quote(k.toString()) + ": " + json(x, inner)));
            return "{\n" + String.join(",\n", parts) + "\n" + indent + "}";
        }
        if (v instanceof List<?> list) {
            if (list.stream().allMatch(GeneratedWikiDataTest::primitive)) {
                return "["
                        + String.join(
                                ", ", list.stream().map(x -> json(x, inner)).toList()) + "]";
            }
            return "[\n"
                    + String.join(
                            ",\n",
                            list.stream().map(x -> inner + json(x, inner)).toList()) + "\n" + indent + "]";
        }
        throw new IllegalArgumentException("Can't write " + v.getClass());
    }

    private static boolean primitive(@Nullable Object v) {
        return !(v instanceof Map || v instanceof List);
    }

    private static String quote(String s) {
        StringBuilder b = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"' -> b.append("\\\"");
                case '\\' -> b.append("\\\\");
                case '\n' -> b.append("\\n");
                default -> {
                    if (c < 0x20) b.append(String.format("\\u%04x", (int) c));
                    else b.append(c);
                }
            }
        }
        return b.append('"').toString();
    }
}
