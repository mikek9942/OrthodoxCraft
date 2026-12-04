package com.orthodoxcraft.core;

/** A switchable part of the plugin, toggled under {@code features:} in config.yml. */
public enum Feature {
    PRAYER("prayer"),
    CONFESSION("confession"),
    ALMS("alms"),
    SINS("sins"),
    VIRTUE_EFFECTS("virtue-effects"),
    VIRTUE_DISPLAY("virtue-display"),
    FASTING("fasting"),
    FEAST_EVENTS("feast-events"),
    PROFANITY("profanity"),
    PASCHAL_GREETING("paschal-greeting");

    private final String key;

    Feature(String key) {
        this.key = key;
    }

    public String key() {
        return key;
    }
}
