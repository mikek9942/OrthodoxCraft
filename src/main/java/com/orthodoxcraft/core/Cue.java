package com.orthodoxcraft.core;

/**
 * A moment the plugin plays a sound for. {@link #key()} names its entry under {@code sounds:} in config.yml. The
 * defaults are vanilla sounds; a resource pack can supply its own (e.g. {@code orthodoxcraft:pray}). <b>Never rename a
 * key</b>: servers' config.yml entries would stop applying.
 */
public enum Cue {
    PRAY("pray", "minecraft:block.bell.use", 1f, 0.8f),
    CONFESS("confess", "minecraft:block.bell.resonate", 1f, 1f),
    FEAST_BEGINS("feast-begins", "minecraft:block.bell.use", 1f, 1f);

    private final String key;
    private final String defaultKey;
    private final float defaultVolume;
    private final float defaultPitch;

    Cue(String key, String defaultKey, float defaultVolume, float defaultPitch) {
        this.key = key;
        this.defaultKey = defaultKey;
        this.defaultVolume = defaultVolume;
        this.defaultPitch = defaultPitch;
    }

    /** The config key, e.g. {@code feast-begins}. */
    public String key() {
        return key;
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
