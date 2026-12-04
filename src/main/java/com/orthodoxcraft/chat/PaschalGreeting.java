package com.orthodoxcraft.chat;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import org.jspecify.annotations.Nullable;

/**
 * Tracks "Christ is Risen!" / "Truly He is Risen!" exchanges. Only the latest greeting counts; each player may answer
 * it once within the window, and never their own. Thread-safe (chat is async).
 */
public final class PaschalGreeting {

    private static final int FLAGS = Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE;
    /** The patterns chat is matched against; the wiki lists them. */
    public static final Pattern GREETING =
            Pattern.compile("christ is risen|χριστ[οὸό]ς [αἀ]ν[εέ]στη|христос воскресе", FLAGS);

    public static final Pattern REPLY =
            Pattern.compile("(truly|indeed) he is risen|[αἀ]ληθ[ωῶ]ς [αἀ]ν[εέ]στη|воистину воскресе", FLAGS);

    private final long windowMillis;

    private @Nullable UUID lastGreeter;
    private long lastGreetingAt;
    private final Set<UUID> answered = new HashSet<>();

    public PaschalGreeting(long windowMillis) {
        this.windowMillis = windowMillis;
    }

    public static boolean isGreeting(String text) {
        return GREETING.matcher(text).find();
    }

    public static boolean isReply(String text) {
        return REPLY.matcher(text).find();
    }

    public synchronized void greet(UUID who, long now) {
        lastGreeter = who;
        lastGreetingAt = now;
        answered.clear();
    }

    /** @return true if this reply earns a reward */
    public synchronized boolean reply(UUID who, long now) {
        return lastGreeter != null
                && !lastGreeter.equals(who)
                && now - lastGreetingAt <= windowMillis
                && answered.add(who);
    }
}
