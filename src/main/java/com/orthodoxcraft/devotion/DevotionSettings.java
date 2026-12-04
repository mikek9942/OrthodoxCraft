package com.orthodoxcraft.devotion;

import com.orthodoxcraft.core.ConfigReader;
import java.util.logging.Logger;
import org.bukkit.configuration.ConfigurationSection;

/**
 * Prayer and confession. {@code confessRadius}: how far a lectern or priest may be for {@code /confess}.
 * {@code regenTicks}: how long {@code /pray} heals.
 */
public record DevotionSettings(int confessRadius, int regenTicks) {

    static final int MIN_RADIUS = 1;
    static final int MAX_RADIUS = 8;
    static final int DEFAULT_RADIUS = 5;
    static final int DEFAULT_REGEN_SECONDS = 10;
    static final int MAX_REGEN_SECONDS = 300;

    public static DevotionSettings load(ConfigurationSection c, Logger log) {
        return load(new ConfigReader(c, log));
    }

    public static DevotionSettings load(ConfigReader r) {
        return new DevotionSettings(
                r.intIn("confession.lectern-radius", MIN_RADIUS, MAX_RADIUS, DEFAULT_RADIUS),
                20 * r.intIn("prayer.regen-seconds", 0, MAX_REGEN_SECONDS, DEFAULT_REGEN_SECONDS));
    }
}
