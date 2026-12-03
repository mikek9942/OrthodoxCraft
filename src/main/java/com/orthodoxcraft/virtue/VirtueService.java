package com.orthodoxcraft.virtue;

import com.orthodoxcraft.core.Feature;
import com.orthodoxcraft.core.Messages;
import com.orthodoxcraft.core.Settings;
import java.time.Clock;
import java.util.function.Supplier;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.Player;

/**
 * Paper glue for {@link VirtueRules}: loads and saves through the store, keeps title effects current, reports through
 * the view. Main thread only.
 */
public final class VirtueService {

    private final Supplier<Settings> settings;
    private final VirtueStore store;
    private final Messages messages;
    private final VirtueView view;
    private final VirtueEffects effects;
    private final Clock clock;

    public VirtueService(
            Supplier<Settings> settings,
            VirtueStore store,
            Messages messages,
            VirtueView view,
            VirtueEffects effects,
            Clock clock) {
        this.settings = settings;
        this.store = store;
        this.messages = messages;
        this.view = view;
        this.effects = effects;
        this.clock = clock;
    }

    /** The stored score, clamped to the configured range. */
    public int score(Player p) {
        return VirtueRules.clamp(settings.get().balance(), store.score(p));
    }

    public void setScore(Player p, int score) {
        store.setScore(p, VirtueRules.clamp(settings.get().balance(), score));
        refreshEffects(p);
    }

    public VirtueSnapshot snapshot(Player p) {
        return VirtueRules.snapshot(settings.get().titles(), score(p));
    }

    /**
     * Applies a deed's configured points, within the daily cap and range, and tells the player. {@code reasonArgs}
     * fill placeholders in {@code reasons.<deed>}.
     */
    public void deed(Player p, Deed deed, TagResolver... reasonArgs) {
        Settings s = settings.get();
        int points = s.points(deed);
        if (points == 0) return;
        long today = clock.instant().atZone(s.zone()).toLocalDate().toEpochDay();
        int gainedToday = store.dailyGain(p).on(today);
        DeedOutcome outcome = VirtueRules.apply(s.titles(), s.balance(), store.score(p), gainedToday, points);
        store.setScore(p, outcome.after());
        if (outcome.points() > 0) store.setDailyGain(p, new DailyGain(today, gainedToday + outcome.points()));
        if (outcome.titleChanged()) refreshEffects(p);
        view.deedApplied(p, outcome, messages.get("reasons." + deed.key(), reasonArgs));
    }

    /** Puts the player's title effects in place, or removes them if the feature is off. */
    public void refreshEffects(Player p) {
        Settings s = settings.get();
        if (s.enabled(Feature.VIRTUE_EFFECTS)) effects.apply(p, VirtueRules.titleFor(s.titles(), score(p)));
        else effects.clear(p);
    }

    public void clearEffects(Player p) {
        effects.clear(p);
    }

    /** Starts the cooldown and returns 0 if it has expired; otherwise returns the whole seconds left. */
    public long tryCooldown(Player p, Cooldown c) {
        long now = clock.millis();
        long left = VirtueRules.secondsLeft(now, store.readyAt(p, c));
        if (left == 0) store.setReadyAt(p, c, now + settings.get().cooldown(c).toMillis());
        return left;
    }
}
