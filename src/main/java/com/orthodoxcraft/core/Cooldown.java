package com.orthodoxcraft.core;

/**
 * Per-player rate limits. {@link #key()} names the {@code cooldowns.<key>} entry (seconds) in config.yml and the
 * player's saved {@code orthodoxcraft:cooldown-<key>} data. <b>Never rename a key</b>: players' saved cooldowns would
 * reset.
 */
public enum Cooldown {
    PRAY("pray", 300),
    CONFESS("confess", 86400),
    ALMS("alms", 60),
    PASCHAL_REPLY("paschal-reply", 600);

    private final String key;
    private final long defaultSeconds;

    Cooldown(String key, long defaultSeconds) {
        this.key = key;
        this.defaultSeconds = defaultSeconds;
    }

    public String key() {
        return key;
    }

    public long defaultSeconds() {
        return defaultSeconds;
    }

    /** Whole seconds until {@code readyAt}, rounded up; 0 once it has passed. */
    public static long secondsLeft(long nowMillis, long readyAtMillis) {
        return nowMillis < readyAtMillis ? (readyAtMillis - nowMillis + 999) / 1000 : 0;
    }
}
