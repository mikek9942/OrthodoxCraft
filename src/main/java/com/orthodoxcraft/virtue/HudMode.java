package com.orthodoxcraft.virtue;

import java.util.Locale;
import java.util.StringJoiner;
import org.jspecify.annotations.Nullable;

/**
 * What a player chose with {@code /virtue hud}. A new mode needs a constant, a {@link HudRenderer} in
 * {@link TabVirtueDisplay} and a {@code virtue.hud-<key>} message.
 */
public enum HudMode {
    OFF,
    SIDEBAR,
    BAR;

    public String key() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** Every key, e.g. {@code off|sidebar|bar}, for usage text. */
    public static String usage() {
        StringJoiner out = new StringJoiner("|");
        for (HudMode m : values()) out.add(m.key());
        return out.toString();
    }

    /** The mode named {@code key}, ignoring case, or {@code null}. */
    public static @Nullable HudMode parse(@Nullable String key) {
        if (key == null) return null;
        for (HudMode m : values()) {
            if (m.key().equalsIgnoreCase(key)) return m;
        }
        return null;
    }
}
