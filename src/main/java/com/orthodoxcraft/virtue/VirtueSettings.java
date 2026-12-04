package com.orthodoxcraft.virtue;

import com.orthodoxcraft.core.ConfigReader;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;
import org.bukkit.configuration.ConfigurationSection;

/** The virtue part of config.yml: {@code virtue}, {@code points}, {@code confession.recover-*}, {@code sins}, titles. */
public record VirtueSettings(
        Map<Deed, Integer> points, VirtueBalance balance, Duration selfDefence, List<Title> titles) {

    public static final List<Title> DEFAULT_TITLES = List.of(
            new Title(90, "Venerable", 2, 1),
            new Title(60, "Righteous", 1, 1),
            new Title(25, "Pious", 0, 1),
            new Title(-24, "Faithful", 0, 0),
            new Title(-59, "Lukewarm", 0, -1),
            new Title(-89, "Sinner", -1, -1),
            new Title(-999999, "Prodigal", -2, -2));

    /** Hearts a title may add or take. Base health is 10 hearts, so at least one is always left. */
    static final int MAX_HEARTS = 10;

    static final long DEFAULT_SELF_DEFENCE_SECONDS = 30;

    public int points(Deed d) {
        return points.get(d);
    }

    public static VirtueSettings load(ConfigurationSection c, Logger log) {
        return load(new ConfigReader(c, log));
    }

    public static VirtueSettings load(ConfigReader r) {
        VirtueBalance balance = balance(r);
        return new VirtueSettings(
                points(r),
                balance,
                Duration.ofSeconds(
                        r.longIn("sins.self-defence-seconds", 0, Integer.MAX_VALUE, DEFAULT_SELF_DEFENCE_SECONDS)),
                titles(r, balance));
    }

    private static Map<Deed, Integer> points(ConfigReader r) {
        Map<Deed, Integer> m = new EnumMap<>(Deed.class);
        for (Deed d : Deed.values()) m.put(d, r.integer("points." + d.key(), d.defaultPoints()));
        return Collections.unmodifiableMap(m);
    }

    private static VirtueBalance balance(ConfigReader r) {
        VirtueBalance d = VirtueBalance.DEFAULT;
        int min = r.integer("virtue.min", d.min());
        int max = r.integer("virtue.max", d.max());
        if (min >= 0 || max <= 0) {
            r.warn("virtue.min must be below 0 and virtue.max above 0; using " + d.min() + " and " + d.max() + ".");
            min = d.min();
            max = d.max();
        }
        int cap = r.intIn("virtue.daily-gain-cap", 0, Integer.MAX_VALUE, d.dailyGainCap());
        int feastCap = r.integer("virtue.feast-daily-gain-cap", Math.max(cap, d.feastDailyGainCap()));
        if (feastCap < cap) {
            r.warn("virtue.feast-daily-gain-cap is below virtue.daily-gain-cap; using " + cap + ".");
            feastCap = cap;
        }
        return new VirtueBalance(
                min,
                max,
                cap,
                feastCap,
                r.intIn("virtue.halve-gains-from", min, Integer.MAX_VALUE, d.halveGainsFrom()),
                r.intIn("confession.recover-percent", 1, 100, d.confessPercent()),
                r.intIn("confession.recover-max", 1, Integer.MAX_VALUE, d.confessMax()));
    }

    private static List<Title> titles(ConfigReader r, VirtueBalance balance) {
        if (!r.isSet("titles")) return DEFAULT_TITLES;
        List<Title> titles = new ArrayList<>();
        for (Map<?, ?> m : r.maps("titles")) {
            if (m.get("min") instanceof Number min && m.get("name") != null) {
                String name = String.valueOf(m.get("name"));
                if (min.intValue() > balance.max()) {
                    r.warn("title '" + name + "' needs " + min + " but virtue.max is " + balance.max()
                            + "; no one can reach it.");
                }
                String where = "title '" + name + "'";
                titles.add(new Title(
                        min.intValue(),
                        name,
                        r.intIn(where, m, "hearts", -(MAX_HEARTS - 1), MAX_HEARTS),
                        r.intIn(where, m, "luck", -1024, 1024)));
            } else {
                r.warn("skipping malformed title (needs min and name): " + m);
            }
        }
        if (titles.isEmpty()) {
            r.warn("no valid titles; using built-in defaults.");
            return DEFAULT_TITLES;
        }
        titles.sort(Comparator.comparingInt(Title::min).reversed());
        return List.copyOf(titles);
    }
}
