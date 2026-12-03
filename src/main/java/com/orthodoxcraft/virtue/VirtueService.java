package com.orthodoxcraft.virtue;

import com.orthodoxcraft.core.Messages;
import com.orthodoxcraft.core.Settings;
import java.time.Clock;
import java.util.function.Supplier;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.Player;

/** Paper glue for {@link VirtueRules}: loads and saves through the store, reports through the view. Main thread only. */
public final class VirtueService {

    private final Supplier<Settings> settings;
    private final VirtueStore store;
    private final Messages messages;
    private final VirtueView view;
    private final Clock clock;

    public VirtueService(
            Supplier<Settings> settings, VirtueStore store, Messages messages, VirtueView view, Clock clock) {
        this.settings = settings;
        this.store = store;
        this.messages = messages;
        this.view = view;
        this.clock = clock;
    }

    public int score(Player p) {
        return store.score(p);
    }

    public void setScore(Player p, int score) {
        store.setScore(p, score);
    }

    public VirtueSnapshot snapshot(Player p) {
        int score = store.score(p);
        return new VirtueSnapshot(score, VirtueRules.title(settings.get().titles(), score));
    }

    /**
     * Applies a deed's configured points and tells the player. {@code reasonArgs} fill placeholders in
     * {@code reasons.<deed>}.
     */
    public void deed(Player p, Deed deed, TagResolver... reasonArgs) {
        Settings s = settings.get();
        int points = s.points(deed);
        if (points == 0) return;
        DeedOutcome outcome = VirtueRules.apply(s.titles(), store.score(p), points);
        store.setScore(p, outcome.after());
        view.deedApplied(p, outcome, messages.get("reasons." + deed.key(), reasonArgs));
    }

    /** Starts the cooldown and returns 0 if it has expired; otherwise returns the whole seconds left. */
    public long tryCooldown(Player p, Cooldown c) {
        long now = clock.millis();
        long left = VirtueRules.secondsLeft(now, store.readyAt(p, c));
        if (left == 0) store.setReadyAt(p, c, now + settings.get().cooldown(c).toMillis());
        return left;
    }
}
