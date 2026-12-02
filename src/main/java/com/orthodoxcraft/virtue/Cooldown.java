package com.orthodoxcraft.virtue;

/** Per-player rate limits. {@link #key()} names the {@code cooldowns.<key>} entry (seconds) in config.yml. */
public enum Cooldown {
    PRAY("pray", 300),
    CONFESS("confess", 3600),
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
}
