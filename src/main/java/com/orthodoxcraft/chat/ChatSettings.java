package com.orthodoxcraft.chat;

import com.orthodoxcraft.core.ConfigReader;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.bukkit.configuration.ConfigurationSection;

/**
 * {@code profanity} in config.yml. {@code pattern} is compiled once from {@code profanity}; equality compares the
 * words, since {@link Pattern} has no equality of its own.
 */
public record ChatSettings(List<String> profanity, Optional<Pattern> pattern) {

    static final List<String> DEFAULT_PROFANITY = List.of("damn", "hell");

    public ChatSettings(List<String> profanity) {
        this(List.copyOf(profanity), compile(profanity));
    }

    public static ChatSettings load(ConfigurationSection c, Logger log) {
        return load(new ConfigReader(c, log));
    }

    public static ChatSettings load(ConfigReader r) {
        return new ChatSettings(r.list("profanity", w -> w, DEFAULT_PROFANITY));
    }

    /**
     * Whole words, any case; empty when there are no words. Since Java 19, {@code \b} is ASCII-only unless
     * UNICODE_CHARACTER_CLASS is set, so Greek and Cyrillic words would never match without it.
     */
    static Optional<Pattern> compile(List<String> words) {
        if (words.isEmpty()) return Optional.empty();
        return Optional.of(Pattern.compile(
                "\\b(" + words.stream().map(Pattern::quote).collect(Collectors.joining("|")) + ")\\b",
                Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE | Pattern.UNICODE_CHARACTER_CLASS));
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof ChatSettings other && profanity.equals(other.profanity);
    }

    @Override
    public int hashCode() {
        return profanity.hashCode();
    }
}
