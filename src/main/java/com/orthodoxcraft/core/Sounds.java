package com.orthodoxcraft.core;

import java.util.function.Supplier;
import net.kyori.adventure.audience.Audience;

/** Plays the configured sound for a {@link Cue}. Reads the current settings each time, so it's safe to hold. */
public final class Sounds {

    private final Supplier<SoundSettings> settings;

    public Sounds(Supplier<SoundSettings> settings) {
        this.settings = settings;
    }

    /** A player hears it where they stand. */
    public void play(Audience to, Cue cue) {
        to.playSound(settings.get().sound(cue));
    }
}
