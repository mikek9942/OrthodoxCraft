package com.orthodoxcraft.virtue;

import com.orthodoxcraft.Settings;
import com.orthodoxcraft.core.Feature;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import java.util.function.Supplier;
import org.bukkit.entity.Player;

/**
 * Paper glue for {@link VirtueRules}: loads and saves through the store, keeps title effects, the display and the
 * index current, reports through the view. Main thread only, except {@link #published} and {@link #snapshot(int)}.
 */
public final class VirtueService {

    private final Supplier<Settings> settings;
    private final VirtueStore store;
    private final VirtueView view;
    private final VirtueEffects effects;
    private final VirtueDisplay display;
    private final ScoreIndex index;
    private final Clock clock;
    private final Predicate<LocalDate> feastDay;
    /** Each online player's latest status, for readers on other threads (PlaceholderAPI). */
    private final Map<UUID, VirtueStatus> published = new ConcurrentHashMap<>();

    /** {@code feastDay} says whether a date (in the config timezone) is a great feast, which raises the daily cap. */
    public VirtueService(
            Supplier<Settings> settings,
            VirtueStore store,
            VirtueView view,
            VirtueEffects effects,
            VirtueDisplay display,
            ScoreIndex index,
            Clock clock,
            Predicate<LocalDate> feastDay) {
        this.settings = settings;
        this.store = store;
        this.view = view;
        this.effects = effects;
        this.display = display;
        this.index = index;
        this.clock = clock;
        this.feastDay = feastDay;
    }

    /** The stored score, clamped to the configured range. */
    public int score(Player p) {
        return VirtueRules.clamp(settings.get().virtue().balance(), store.score(p));
    }

    /** Sets the score outright (confession, {@code /virtue set}); a new title is announced like a deed's. */
    public void setScore(Player p, int score) {
        Settings s = settings.get();
        Title before = VirtueRules.titleFor(s.virtue().titles(), score(p));
        store.setScore(p, VirtueRules.clamp(s.virtue().balance(), score));
        refresh(p);
        VirtueSnapshot now = snapshot(p);
        if (!now.title().name().equals(before.name())) view.titleChanged(p, now);
    }

    public VirtueSnapshot snapshot(Player p) {
        return snapshot(store.score(p));
    }

    /** Snapshot for a raw score, e.g. an offline player's from the index. Safe from any thread. */
    public VirtueSnapshot snapshot(int score) {
        Settings s = settings.get();
        return VirtueRules.snapshot(
                s.virtue().titles(), VirtueRules.clamp(s.virtue().balance(), score));
    }

    /** Snapshot plus today's gain, for displays. */
    public VirtueStatus status(Player p) {
        Settings s = settings.get();
        LocalDate date = date(s);
        int score = score(p);
        return new VirtueStatus(
                VirtueRules.snapshot(s.virtue().titles(), score),
                store.dailyGain(p).on(date.toEpochDay()),
                balanceOn(s, date).dailyGainCap(),
                VirtueRules.progress(s.virtue().titles(), s.virtue().balance(), score));
    }

    /**
     * An online player's status as of the last change, join or refresh; empty if they're offline. Safe from any
     * thread: it reads no player state.
     */
    public Optional<VirtueStatus> published(UUID id) {
        return Optional.ofNullable(published.get(id));
    }

    /** Applies a deed's configured points, within the daily cap and range, and tells the player. */
    public void deed(Player p, Deed deed, Reason.Arg... reasonArgs) {
        Settings s = settings.get();
        int points = s.virtue().points(deed);
        if (points == 0) return;
        LocalDate date = date(s);
        long today = date.toEpochDay();
        int gainedToday = store.dailyGain(p).on(today);
        DeedOutcome outcome =
                VirtueRules.apply(s.virtue().titles(), balanceOn(s, date), store.score(p), gainedToday, points);
        store.setScore(p, outcome.after());
        if (outcome.points() > 0) store.setDailyGain(p, new DailyGain(today, gainedToday + outcome.points()));
        if (outcome.titleChanged()) refreshEffects(p);
        refreshDisplay(p);
        record(p);
        view.deedApplied(p, outcome, new Reason(deed, List.of(reasonArgs)));
    }

    /** Effects, display and index, after a score change, join, respawn or reload. */
    public void refresh(Player p) {
        refreshEffects(p);
        refreshDisplay(p);
        record(p);
    }

    private void record(Player p) {
        index.put(new IndexEntry(p.getUniqueId(), p.getName(), score(p)));
    }

    /** Shows the player's virtue in the tab list (and HUD), or removes what it showed if the feature is off. */
    public void refreshDisplay(Player p) {
        VirtueStatus status = status(p);
        published.put(p.getUniqueId(), status);
        if (settings.get().enabled(Feature.VIRTUE_DISPLAY)) display.show(p, status, store.hud(p));
        else display.clear(p);
    }

    public HudMode hud(Player p) {
        return store.hud(p);
    }

    /** Saves the player's HUD choice and starts it afresh (a suspended sidebar comes back). */
    public HudResult setHud(Player p, HudMode mode) {
        if (!settings.get().enabled(Feature.VIRTUE_DISPLAY)) return new HudResult.Disabled();
        store.setHud(p, mode);
        display.hideHud(p);
        refreshDisplay(p);
        return new HudResult.Changed(mode);
    }

    /** Off becomes the sidebar; anything else turns off. */
    public HudResult toggleHud(Player p) {
        return setHud(p, store.hud(p) == HudMode.OFF ? HudMode.SIDEBAR : HudMode.OFF);
    }

    public void clearDisplay(Player p) {
        display.clear(p);
    }

    /** The player left: removes their display and published status. */
    public void quit(Player p) {
        published.remove(p.getUniqueId());
        display.clear(p);
    }

    /** Puts the player's title effects in place, or removes them if the feature is off. */
    public void refreshEffects(Player p) {
        Settings s = settings.get();
        if (s.enabled(Feature.VIRTUE_EFFECTS))
            effects.apply(p, VirtueRules.titleFor(s.virtue().titles(), score(p)));
        else effects.clear(p);
    }

    public void clearEffects(Player p) {
        effects.clear(p);
    }

    /** Today in the config timezone. Read once per operation, so a deed at midnight sees one day. */
    private LocalDate date(Settings s) {
        return clock.instant().atZone(s.zone()).toLocalDate();
    }

    /** The balance with that day's cap: higher on a great feast. */
    private VirtueBalance balanceOn(Settings s, LocalDate date) {
        return s.virtue().balance().forDay(feastDay.test(date));
    }
}
