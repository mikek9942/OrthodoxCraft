package com.orthodoxcraft.virtue;

/**
 * Everything that changes a virtue score. {@link #key()} names the {@code points.<key>} entry in config.yml and the
 * {@code reasons.<key>} entry in messages.yml.
 */
public enum Deed {
    PRAY("pray", 2),
    ALMS("alms", 1),
    PASCHAL_REPLY("paschal-reply", 3),
    KILL_VILLAGER("kill-villager", -10),
    KILL_PET("kill-pet", -15),
    KILL_PLAYER("kill-player", -20),
    BREAK_FAST("break-fast", -5),
    PROFANITY("profanity", -2);

    private final String key;
    private final int defaultPoints;

    Deed(String key, int defaultPoints) {
        this.key = key;
        this.defaultPoints = defaultPoints;
    }

    public String key() {
        return key;
    }

    public int defaultPoints() {
        return defaultPoints;
    }
}
