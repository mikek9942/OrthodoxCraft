package com.orthodoxcraft.virtue;

import com.orthodoxcraft.core.Feature;
import com.orthodoxcraft.core.Messages;
import com.orthodoxcraft.core.Settings;
import java.time.Clock;
import java.time.LocalDate;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.Player;

/**
 * Paper glue for {@link VirtueRules}: loads and saves through the store, keeps title effects and the display current,
 * reports through the view. Main thread only.
 */
public final class VirtueService {

    private final Supplier<Settings> settings;
    private final VirtueStore store;
    private final Messages messages;
    private final VirtueView view;
    private final VirtueEffects effects;
    private final VirtueDisplay display;
    private final Clock clock;
    private final Predicate<LocalDate> feastDay;

    public VirtueService(
            Supplier<Settings> settings,
            VirtueStore store,
            Messages messages,
            VirtueView view,
            VirtueEffects effects,
            VirtueDisplay display,
            Clock clock) {
        this(settings, store, messages, view, effects, display, clock, day -> false);
    }

    /** {@code feastDay} says whether a date (in the config timezone) is a great feast, which raises the daily cap. */
    public VirtueService(
            Supplier<Settings> settings,
            VirtueStore store,
            Messages messages,
            VirtueView view,
            VirtueEffects effects,
            VirtueDisplay display,
            Clock clock,
            Predicate<LocalDate> feastDay) {
        this.settings = settings;
        this.store = store;
        this.messages = messages;
        this.view = view;
        this.effects = effects;
        this.display = display;
        this.clock = clock;
        this.feastDay = feastDay;
    }

    /** The stored score, clamped to the configured range. */
    public int score(Player p) {
        return VirtueRules.clamp(settings.get().balance(), store.score(p));
    }

    public void setScore(Player p, int score) {
        store.setScore(p, VirtueRules.clamp(settings.get().balance(), score));
        refresh(p);
    }

    public VirtueSnapshot snapshot(Player p) {
        return VirtueRules.snapshot(settings.get().titles(), score(p));
    }

    /** Snapshot plus today's gain, for displays. */
    public VirtueStatus status(Player p) {
        Settings s = settings.get();
        return new VirtueStatus(
                snapshot(p), store.dailyGain(p).on(today(s)), balanceToday(s).dailyGainCap());
    }

    /**
     * Applies a deed's configured points, within the daily cap and range, and tells the player. {@code reasonArgs}
     * fill placeholders in {@code reasons.<deed>}.
     */
    public void deed(Player p, Deed deed, TagResolver... reasonArgs) {
        Settings s = settings.get();
        int points = s.points(deed);
        if (points == 0) return;
        long today = today(s);
        int gainedToday = store.dailyGain(p).on(today);
        DeedOutcome outcome = VirtueRules.apply(s.titles(), balanceToday(s), store.score(p), gainedToday, points);
        store.setScore(p, outcome.after());
        if (outcome.points() > 0) store.setDailyGain(p, new DailyGain(today, gainedToday + outcome.points()));
        if (outcome.titleChanged()) refreshEffects(p);
        refreshDisplay(p);
        view.deedApplied(p, outcome, messages.get("reasons." + deed.key(), reasonArgs));
    }

    /** Effects and display, after a score change, join or reload. */
    public void refresh(Player p) {
        refreshEffects(p);
        refreshDisplay(p);
    }

    /** Shows the player's virtue in the tab list (and sidebar), or removes it if the feature is off. */
    public void refreshDisplay(Player p) {
        if (settings.get().enabled(Feature.VIRTUE_DISPLAY)) display.show(p, status(p), store.sidebar(p));
        else display.clear(p);
    }

    /** Flips the player's sidebar and returns the new state. */
    public boolean toggleSidebar(Player p) {
        boolean on = !store.sidebar(p);
        store.setSidebar(p, on);
        refreshDisplay(p);
        return on;
    }

    public void clearDisplay(Player p) {
        display.clear(p);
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

    private long today(Settings s) {
        return date(s).toEpochDay();
    }

    private LocalDate date(Settings s) {
        return clock.instant().atZone(s.zone()).toLocalDate();
    }

    /** The balance with today's cap: higher on a great feast. */
    private VirtueBalance balanceToday(Settings s) {
        return s.balance().forDay(feastDay.test(date(s)));
    }

    /** Starts the cooldown and returns 0 if it has expired; otherwise returns the whole seconds left. */
    public long tryCooldown(Player p, Cooldown c) {
        long now = clock.millis();
        long left = VirtueRules.secondsLeft(now, store.readyAt(p, c));
        if (left == 0) store.setReadyAt(p, c, now + settings.get().cooldown(c).toMillis());
        return left;
    }
}
