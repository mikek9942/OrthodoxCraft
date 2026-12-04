package com.orthodoxcraft;

import com.orthodoxcraft.chat.ChatSettings;
import com.orthodoxcraft.core.ConfigReader;
import com.orthodoxcraft.core.Cooldown;
import com.orthodoxcraft.core.Feature;
import com.orthodoxcraft.core.SoundSettings;
import com.orthodoxcraft.devotion.DevotionSettings;
import com.orthodoxcraft.fasting.FastingSettings;
import com.orthodoxcraft.virtue.VirtueSettings;
import java.time.Duration;
import java.time.ZoneId;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.logging.Logger;
import org.bukkit.configuration.ConfigurationSection;

/**
 * config.yml, parsed and validated once. Immutable; {@code /oc reload} swaps in a new instance. Bad values log a
 * warning and fall back to defaults instead of failing. Each feature's keys live in its own record
 * ({@code settings.virtue()}, {@code settings.fasting()}, ...); defaults equal the bundled config.yml.
 */
public record Settings(
        ZoneId zone,
        Set<Feature> features,
        Map<Cooldown, Duration> cooldowns,
        VirtueSettings virtue,
        FastingSettings fasting,
        ChatSettings chat,
        DevotionSettings devotion,
        SoundSettings sounds) {

    public static final ZoneId DEFAULT_ZONE = ZoneId.of("America/New_York");

    public boolean enabled(Feature f) {
        return features.contains(f);
    }

    public Duration cooldown(Cooldown c) {
        return cooldowns.get(c);
    }

    public static Settings load(ConfigurationSection c, Logger log) {
        return load(new ConfigReader(c, log));
    }

    public static Settings load(ConfigReader r) {
        return new Settings(
                r.zone("timezone", DEFAULT_ZONE),
                features(r),
                cooldowns(r),
                VirtueSettings.load(r),
                FastingSettings.load(r),
                ChatSettings.load(r),
                DevotionSettings.load(r),
                SoundSettings.load(r));
    }

    private static Set<Feature> features(ConfigReader r) {
        Set<Feature> on = EnumSet.noneOf(Feature.class);
        for (Feature f : Feature.values()) {
            if (r.bool("features." + f.key(), true)) on.add(f);
        }
        return Collections.unmodifiableSet(on);
    }

    private static Map<Cooldown, Duration> cooldowns(ConfigReader r) {
        Map<Cooldown, Duration> m = new EnumMap<>(Cooldown.class);
        for (Cooldown cd : Cooldown.values()) {
            m.put(cd, Duration.ofSeconds(r.longIn("cooldowns." + cd.key(), 0, Integer.MAX_VALUE, cd.defaultSeconds())));
        }
        return Collections.unmodifiableMap(m);
    }
}
