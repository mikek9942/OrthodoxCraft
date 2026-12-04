package com.orthodoxcraft.core;

import com.orthodoxcraft.fasting.FoodKind;
import com.orthodoxcraft.virtue.Cooldown;
import com.orthodoxcraft.virtue.Deed;
import com.orthodoxcraft.virtue.Title;
import com.orthodoxcraft.virtue.VirtueBalance;
import com.orthodoxcraft.virtue.VirtueRules;
import java.time.Duration;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.logging.Logger;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;

/**
 * config.yml, parsed and validated once. Immutable; {@code /oc reload} swaps in a new instance. Bad values log a
 * warning and fall back to defaults instead of failing.
 */
public record Settings(
        ZoneId zone,
        Set<Feature> features,
        Map<Deed, Integer> points,
        Map<Cooldown, Duration> cooldowns,
        int lecternRadius,
        Set<Material> meat,
        Set<Material> dairy,
        Set<Material> fish,
        Optional<Pattern> profanity,
        VirtueBalance balance,
        Duration selfDefence,
        List<Title> titles) {

    public static final List<Title> DEFAULT_TITLES = List.of(
            new Title(90, "Venerable", 2, 1),
            new Title(60, "Righteous", 1, 1),
            new Title(25, "Pious", 0, 1),
            new Title(-24, "Faithful", 0, 0),
            new Title(-59, "Lukewarm", 0, -1),
            new Title(-89, "Sinner", -1, -1),
            new Title(Integer.MIN_VALUE, "Prodigal", -2, -2));

    /** Hearts a title may add or take. Base health is 10 hearts, so at least one is always left. */
    static final int MAX_HEARTS = 10;

    public boolean enabled(Feature f) {
        return features.contains(f);
    }

    public int points(Deed d) {
        return points.get(d);
    }

    /** Most restrictive kind first, so an item listed twice counts as the stricter one. */
    public FoodKind foodKind(Material m) {
        if (meat.contains(m)) return FoodKind.MEAT;
        if (dairy.contains(m)) return FoodKind.DAIRY;
        if (fish.contains(m)) return FoodKind.FISH;
        return FoodKind.OTHER;
    }

    public Duration cooldown(Cooldown c) {
        return cooldowns.get(c);
    }

    /** The title for a score: the first (highest) whose minimum the score meets. */
    public String title(int score) {
        return VirtueRules.title(titles, score);
    }

    public static Settings load(ConfigurationSection c, Logger log) {
        VirtueBalance balance = balance(c, log);
        return new Settings(
                zone(c.getString("timezone", "UTC"), log),
                features(c),
                points(c),
                cooldowns(c),
                Math.clamp(c.getInt("confession.lectern-radius", 5), 1, 8),
                materials(c, "fasting-foods.meat", log),
                materials(c, "fasting-foods.dairy", log),
                materials(c, "fasting-foods.fish", log),
                profanity(c.getStringList("profanity")),
                balance,
                Duration.ofSeconds(Math.max(0, c.getLong("sins.self-defence-seconds", 30))),
                titles(c, balance, log));
    }

    private static ZoneId zone(String id, Logger log) {
        try {
            return ZoneId.of(id);
        } catch (RuntimeException e) {
            log.warning("Invalid timezone '" + id + "' in config.yml; using UTC.");
            return ZoneId.of("UTC");
        }
    }

    private static Set<Feature> features(ConfigurationSection c) {
        Set<Feature> on = EnumSet.noneOf(Feature.class);
        for (Feature f : Feature.values()) {
            if (c.getBoolean("features." + f.key(), true)) on.add(f);
        }
        return Collections.unmodifiableSet(on);
    }

    private static Map<Deed, Integer> points(ConfigurationSection c) {
        Map<Deed, Integer> m = new EnumMap<>(Deed.class);
        for (Deed d : Deed.values()) m.put(d, c.getInt("points." + d.key(), d.defaultPoints()));
        return Collections.unmodifiableMap(m);
    }

    private static Map<Cooldown, Duration> cooldowns(ConfigurationSection c) {
        Map<Cooldown, Duration> m = new EnumMap<>(Cooldown.class);
        for (Cooldown cd : Cooldown.values()) {
            long s = Math.max(0, c.getLong("cooldowns." + cd.key(), cd.defaultSeconds()));
            m.put(cd, Duration.ofSeconds(s));
        }
        return Collections.unmodifiableMap(m);
    }

    private static Set<Material> materials(ConfigurationSection c, String path, Logger log) {
        Set<Material> set = EnumSet.noneOf(Material.class);
        for (String name : c.getStringList(path)) {
            Material m = Material.matchMaterial(name);
            if (m == null) log.warning("Unknown material in " + path + ": " + name);
            else set.add(m);
        }
        return Collections.unmodifiableSet(set);
    }

    static Optional<Pattern> profanity(List<String> words) {
        if (words.isEmpty()) return Optional.empty();
        return Optional.of(Pattern.compile(
                "\\b(" + words.stream().map(Pattern::quote).collect(Collectors.joining("|")) + ")\\b",
                Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE));
    }

    private static VirtueBalance balance(ConfigurationSection c, Logger log) {
        VirtueBalance d = VirtueBalance.DEFAULT;
        int min = c.getInt("virtue.min", d.min());
        int max = c.getInt("virtue.max", d.max());
        if (min >= 0 || max <= 0) {
            log.warning(
                    "virtue.min must be below 0 and virtue.max above 0; using " + d.min() + " and " + d.max() + ".");
            min = d.min();
            max = d.max();
        }
        int cap = Math.max(0, c.getInt("virtue.daily-gain-cap", d.dailyGainCap()));
        int feastCap = c.getInt("virtue.feast-daily-gain-cap", Math.max(cap, d.feastDailyGainCap()));
        if (feastCap < cap) {
            log.warning("virtue.feast-daily-gain-cap is below virtue.daily-gain-cap; using " + cap + ".");
            feastCap = cap;
        }
        return new VirtueBalance(
                min,
                max,
                cap,
                feastCap,
                c.getInt("virtue.halve-gains-from", d.halveGainsFrom()),
                Math.clamp(c.getInt("confession.recover-percent", d.confessPercent()), 1, 100),
                Math.max(1, c.getInt("confession.recover-max", d.confessMax())));
    }

    private static List<Title> titles(ConfigurationSection c, VirtueBalance balance, Logger log) {
        List<Title> titles = new ArrayList<>();
        for (Map<?, ?> m : c.getMapList("titles")) {
            if (m.get("min") instanceof Number min && m.get("name") != null) {
                String name = String.valueOf(m.get("name"));
                if (min.intValue() > balance.max()) {
                    log.warning("Title '" + name + "' needs " + min + " but virtue.max is " + balance.max()
                            + "; no one can reach it.");
                }
                titles.add(new Title(
                        min.intValue(),
                        name,
                        Math.clamp(number(m.get("hearts")), -(MAX_HEARTS - 1), MAX_HEARTS),
                        Math.clamp(number(m.get("luck")), -1024, 1024)));
            } else {
                log.warning("Skipping malformed title in config.yml: " + m);
            }
        }
        if (titles.isEmpty()) {
            log.warning("No valid titles in config.yml; using built-in defaults.");
            return DEFAULT_TITLES;
        }
        titles.sort(Comparator.comparingInt(Title::min).reversed());
        return List.copyOf(titles);
    }

    private static int number(Object o) {
        return o instanceof Number n ? n.intValue() : 0;
    }
}
