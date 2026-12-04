package com.orthodoxcraft.core;

import java.util.Locale;

/**
 * A moment the plugin plays a sound for. {@link #key()} names its entry under {@code sounds:} in config.yml. The
 * defaults are vanilla sounds; a resource pack can supply its own (e.g. {@code orthodoxcraft:pray}).
 */
public enum Cue {
    PRAY("minecraft:block.bell.use", 1f, 0.8f),
    CONFESS("minecraft:block.bell.resonate", 1f, 1f),
    FEAST_BEGINS("minecraft:block.bell.use", 1f, 1f);

    private final String defaultKey;
    private final float defaultVolume;
    private final float defaultPitch;

    Cue(String defaultKey, float defaultVolume, float defaultPitch) {
        this.defaultKey = defaultKey;
        this.defaultVolume = defaultVolume;
        this.defaultPitch = defaultPitch;
    }

    /** The config key, e.g. {@code feast-begins}. */
    public String key() {
        return name().toLowerCase(Locale.ROOT).replace('_', '-');
    }

    String defaultKey() {
        return defaultKey;
    }

    float defaultVolume() {
        return defaultVolume;
    }

    float defaultPitch() {
        return defaultPitch;
    }
}
