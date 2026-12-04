package com.orthodoxcraft.virtue;

import java.util.List;

/**
 * Why a score changed, for the view to word: the deed and the values for its {@code reasons.<deed>} message.
 * Carries no text of its own.
 */
public record Reason(Deed deed, List<Arg> args) {

    public Reason {
        args = List.copyOf(args);
    }

    /** One {@code <name>} placeholder in the reason message. */
    public sealed interface Arg {
        String name();
    }

    /** Plain text, e.g. a player name. */
    public record Text(String name, String value) implements Arg {}

    /** Another message, by key, e.g. {@code period.great-lent}. */
    public record Message(String name, String key) implements Arg {}
}
