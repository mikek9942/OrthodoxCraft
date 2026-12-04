package com.orthodoxcraft.core;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import net.kyori.adventure.key.InvalidKeyException;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import org.jspecify.annotations.Nullable;

/** {@code sounds:} in config.yml: the sound played for each {@link Cue}. */
public record SoundSettings(Map<Cue, Sound> sounds) {

    public static final double MIN_VOLUME = 0;
    public static final double MAX_VOLUME = 10;
    public static final double MIN_PITCH = 0.5;
    public static final double MAX_PITCH = 2;
    static final Sound.Source DEFAULT_SOURCE = Sound.Source.MASTER;

    public Sound sound(Cue cue) {
        return sounds.get(cue);
    }

    public static SoundSettings load(ConfigReader r) {
        Map<Cue, Sound> m = new EnumMap<>(Cue.class);
        for (Cue cue : Cue.values()) {
            String at = "sounds." + cue.key() + ".";
            Key key = r.parsed(at + "key", SoundSettings::key, Key.key(cue.defaultKey()), cue.defaultKey());
            Sound.Source source = r.parsed(at + "source", SoundSettings::source, DEFAULT_SOURCE, sourceName());
            float volume = (float) r.doubleIn(at + "volume", MIN_VOLUME, MAX_VOLUME, cue.defaultVolume());
            float pitch = (float) r.doubleIn(at + "pitch", MIN_PITCH, MAX_PITCH, cue.defaultPitch());
            m.put(cue, Sound.sound(key, source, volume, pitch));
        }
        return new SoundSettings(Collections.unmodifiableMap(m));
    }

    /** A namespaced key such as {@code minecraft:block.bell.use}; without a namespace, {@code minecraft}. */
    static @Nullable Key key(String text) {
        try {
            return Key.key(text);
        } catch (InvalidKeyException e) {
            return null;
        }
    }

    static Sound.@Nullable Source source(String text) {
        return Sound.Source.NAMES.value(text.toLowerCase(Locale.ROOT));
    }

    private static String sourceName() {
        return DEFAULT_SOURCE.name().toLowerCase(Locale.ROOT);
    }
}
