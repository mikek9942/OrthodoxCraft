package com.orthodoxcraft.integrations;

import com.orthodoxcraft.calendar.OrthodoxCalendar;
import com.orthodoxcraft.core.Messages;
import com.orthodoxcraft.virtue.ScoreLookup;
import com.orthodoxcraft.virtue.Title;
import com.orthodoxcraft.virtue.VirtueSnapshot;
import com.orthodoxcraft.virtue.VirtueStatus;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.Supplier;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.jspecify.annotations.Nullable;

/**
 * Values for {@code %orthodoxcraft_<name>%}. Uses no PlaceholderAPI types, so it's testable and safe to load without
 * it. Safe from any thread: PlaceholderAPI may ask off the main thread, so this reads only what the main thread
 * published (statuses, the score index), never player data.
 */
public final class PlaceholderValues {

    /** One placeholder; its name is the constant's, lower-cased. Add a constant to add a placeholder. */
    enum Placeholder {
        SCORE(standing(v -> String.valueOf(v.score()))),
        TITLE(standing(v -> v.title().name())),
        NEXT(standing(v -> titleName(v.next()))),
        NEXT_POINTS(standing(v -> v.next() == null ? "" : String.valueOf(v.pointsToNext()))),
        TODAY(online(s -> String.valueOf(s.gainedToday()))),
        CAP(online(s -> String.valueOf(s.dailyCap()))),
        FAST((values, id) -> values.fast());

        private final Resolver resolver;

        Placeholder(Resolver resolver) {
            this.resolver = resolver;
        }

        String key() {
            return name().toLowerCase(Locale.ROOT);
        }

        /** Needs only the score, so it works offline from the index. */
        private static Resolver standing(Function<VirtueSnapshot, String> f) {
            return (values, id) -> id == null ? "" : values.standing(id).map(f).orElse("");
        }

        /** Today's gain and cap aren't known offline. */
        private static Resolver online(Function<VirtueStatus, String> f) {
            return (values, id) ->
                    id == null ? "" : values.online.apply(id).map(f).orElse("");
        }
    }

    private interface Resolver {
        String resolve(PlaceholderValues values, @Nullable UUID player);
    }

    /** Placeholder names, as typed after {@code orthodoxcraft_}. */
    public static final List<String> NAMES =
            Arrays.stream(Placeholder.values()).map(Placeholder::key).toList();

    private final Function<UUID, Optional<VirtueStatus>> online;
    private final ScoreLookup scores;
    private final IntFunction<VirtueSnapshot> snapshot;
    private final Supplier<OrthodoxCalendar> calendar;
    private final Messages messages;

    /**
     * {@code online} gives an online player's published status; {@code snapshot} turns an offline score into a title.
     * All must be safe from any thread.
     */
    public PlaceholderValues(
            Function<UUID, Optional<VirtueStatus>> online,
            ScoreLookup scores,
            IntFunction<VirtueSnapshot> snapshot,
            Supplier<OrthodoxCalendar> calendar,
            Messages messages) {
        this.online = online;
        this.scores = scores;
        this.snapshot = snapshot;
        this.calendar = calendar;
        this.messages = messages;
    }

    /**
     * The value of {@code name} for the player: "" when it doesn't apply (unknown player, offline, no next title),
     * null for an unknown name.
     */
    public @Nullable String resolve(@Nullable UUID player, String name) {
        String key = name.toLowerCase(Locale.ROOT);
        for (Placeholder p : Placeholder.values()) {
            if (p.key().equals(key)) return p.resolver.resolve(this, player);
        }
        return null;
    }

    /** Online: the published status. Offline: the index. */
    private Optional<VirtueSnapshot> standing(UUID id) {
        return online.apply(id)
                .map(VirtueStatus::virtue)
                .or(() -> scores.byId(id).map(e -> snapshot.apply(e.score())));
    }

    private String fast() {
        var day = calendar.get().todayInfo();
        return PlainTextComponentSerializer.plainText()
                .serialize(messages.get("fast." + day.fast().key()));
    }

    private static String titleName(@Nullable Title t) {
        return t == null ? "" : t.name();
    }
}
