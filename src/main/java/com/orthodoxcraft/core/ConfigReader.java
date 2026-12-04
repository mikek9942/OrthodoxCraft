package com.orthodoxcraft.core;

import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.logging.Logger;
import org.bukkit.configuration.ConfigurationSection;
import org.jspecify.annotations.Nullable;

/**
 * Validated reads from config.yml. A missing key quietly takes the default (the upgrade check reports those once);
 * a wrong type, an unknown entry or an out-of-range value logs a warning naming the key and the value used.
 */
public final class ConfigReader {

    private final ConfigurationSection config;
    private final Logger log;
    private final Set<String> read = new LinkedHashSet<>();

    public ConfigReader(ConfigurationSection config, Logger log) {
        this.config = config;
        this.log = log;
    }

    /** A whole number in {@code min..max}; out-of-range values are clamped. */
    public int intIn(String path, int min, int max, int def) {
        return (int) longIn(path, min, max, def);
    }

    /** Any whole number. */
    public int integer(String path, int def) {
        return intIn(path, Integer.MIN_VALUE, Integer.MAX_VALUE, def);
    }

    /** A whole number in {@code min..max}; out-of-range values are clamped. */
    public long longIn(String path, long min, long max, long def) {
        Object v = raw(path);
        if (v == null) return def;
        if (!(v instanceof Number n) || n.doubleValue() != n.longValue()) {
            warn(path + " is '" + v + "', not a whole number; using " + def + ".");
            return def;
        }
        long value = n.longValue();
        long clamped = Math.clamp(value, min, max);
        if (clamped != value)
            warn(path + " is " + value + " but must be " + range(min, max) + "; using " + clamped + ".");
        return clamped;
    }

    /** A number in {@code min..max}; out-of-range values are clamped. */
    public double doubleIn(String path, double min, double max, double def) {
        Object v = raw(path);
        if (v == null) return def;
        if (!(v instanceof Number n)) {
            warn(path + " is '" + v + "', not a number; using " + def + ".");
            return def;
        }
        double value = n.doubleValue();
        double clamped = Math.clamp(value, min, max);
        if (clamped != value) {
            warn(path + " is " + value + " but must be " + min + " to " + max + "; using " + clamped + ".");
        }
        return clamped;
    }

    /**
     * A text value turned into a value by {@code parse}, which returns null for invalid text; that warns and gives
     * {@code def}. {@code shown} is how the default reads in the warning.
     */
    public <T> T parsed(String path, Function<String, @Nullable T> parse, T def, String shown) {
        Object v = raw(path);
        if (v == null) return def;
        T parsed = v instanceof String ? parse.apply((String) v) : null;
        if (parsed != null) return parsed;
        warn(path + " '" + v + "' is not valid; using " + shown + ".");
        return def;
    }

    public boolean bool(String path, boolean def) {
        Object v = raw(path);
        if (v == null) return def;
        if (v instanceof Boolean b) return b;
        warn(path + " is '" + v + "', not true or false; using " + def + ".");
        return def;
    }

    /** An IANA timezone such as {@code Europe/Athens}. */
    public ZoneId zone(String path, ZoneId def) {
        Object v = raw(path);
        if (v == null) return def;
        try {
            return ZoneId.of(String.valueOf(v));
        } catch (RuntimeException e) {
            warn(path + " '" + v + "' is not a timezone; using " + def + ".");
            return def;
        }
    }

    /**
     * A list of names, each turned into a value by {@code parse} (null for an unknown name, which is skipped with a
     * warning). A missing key gives {@code def}; an empty list stays empty.
     */
    public <T> List<T> list(String path, Function<String, @Nullable T> parse, List<T> def) {
        Object v = raw(path);
        if (v == null) return def;
        if (!(v instanceof List<?> items)) {
            warn(path + " must be a list; using the default.");
            return def;
        }
        List<T> out = new ArrayList<>();
        for (Object item : items) {
            T parsed = item instanceof String || item instanceof Number || item instanceof Boolean
                    ? parse.apply(String.valueOf(item))
                    : null;
            if (parsed == null) warn("Unknown entry in " + path + ": " + item);
            else out.add(parsed);
        }
        return Collections.unmodifiableList(out);
    }

    /** A list of maps, like {@code titles}; empty when missing. Entries that aren't maps are skipped with a warning. */
    public List<Map<?, ?>> maps(String path) {
        Object v = raw(path);
        if (v == null) return List.of();
        List<Map<?, ?>> out = new ArrayList<>();
        if (v instanceof List<?> items) {
            for (Object item : items) {
                if (item instanceof Map<?, ?> m) out.add(m);
                else warn("Skipping malformed entry in " + path + ": " + item);
            }
        } else {
            warn(path + " must be a list; using the default.");
        }
        return out;
    }

    /** A whole number inside a map entry (e.g. a title's {@code hearts}), clamped; 0 when absent. */
    public int intIn(String where, Map<?, ?> entry, String field, int min, int max) {
        Object v = entry.get(field);
        if (v == null) return 0;
        if (!(v instanceof Number n) || n.doubleValue() != n.longValue()) {
            warn(where + " " + field + " is '" + v + "', not a whole number; using 0.");
            return 0;
        }
        long value = n.longValue();
        int clamped = Math.clamp(value, min, max);
        if (clamped != value) {
            warn(where + " " + field + " is " + value + " but must be " + range(min, max) + "; using " + clamped + ".");
        }
        return clamped;
    }

    /** Whether the server's file sets {@code path}. */
    public boolean isSet(String path) {
        return raw(path) != null;
    }

    /** For checks that span several keys. */
    public void warn(String message) {
        log.warning("config.yml: " + message);
    }

    /** Every path read so far, in order. Tests use this to prove every bundled key is read. */
    public Set<String> readPaths() {
        return Collections.unmodifiableSet(read);
    }

    /** The value at {@code path} in the server's file, ignoring Bukkit's in-jar defaults; null if absent. */
    private @Nullable Object raw(String path) {
        read.add(path);
        return config.get(path, null);
    }

    private static String range(long min, long max) {
        if (max == Integer.MAX_VALUE || max == Long.MAX_VALUE) return "at least " + min;
        if (min == Integer.MIN_VALUE || min == Long.MIN_VALUE) return "at most " + max;
        return min + " to " + max;
    }
}
