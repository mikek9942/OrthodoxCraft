package com.orthodoxcraft.virtue;

import com.orthodoxcraft.Settings;
import com.orthodoxcraft.core.Feature;
import com.orthodoxcraft.core.Messages;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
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
    private final ScoreIndex index;
    private final Clock clock;
    private final Predicate<LocalDate> feastDay;

    /** {@code feastDay} says whether a date (in the config timezone) is a great feast, which raises the daily cap. */
    public VirtueService(
            Supplier<Settings> settings,
            VirtueStore store,
            Messages messages,
            VirtueView view,
            VirtueEffects effects,
            VirtueDisplay display,
            ScoreIndex index,
            Clock clock,
            Predicate<LocalDate> feastDay) {
        this.settings = settings;
        this.store = store;
        this.messages = messages;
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

    public void setScore(Player p, int score) {
        store.setScore(p, VirtueRules.clamp(settings.get().virtue().balance(), score));
        refresh(p);
    }

    public VirtueSnapshot snapshot(Player p) {
        return snapshot(store.score(p));
    }

    /** Snapshot for a raw score, e.g. an offline player's from the index. */
    public VirtueSnapshot snapshot(int score) {
        Settings s = settings.get();
        return VirtueRules.snapshot(
                s.virtue().titles(), VirtueRules.clamp(s.virtue().balance(), score));
    }

    /** A player's last known score by name, online or not. */
    public Optional<IndexEntry> find(String name) {
        return index.byName(name);
    }

    /** A player's last known score by UUID, online or not. */
    public Optional<IndexEntry> findById(UUID id) {
        return index.byId(id);
    }

    /** The {@code n} highest scores ever recorded. */
    public List<IndexEntry> top(int n) {
        return index.top(n);
    }

    /** Writes the score index, if it changed. */
    public void saveIndex() {
        index.flush();
    }

    /** Snapshot plus today's gain, for displays. */
    public VirtueStatus status(Player p) {
        Settings s = settings.get();
        int score = score(p);
        return new VirtueStatus(
                VirtueRules.snapshot(s.virtue().titles(), score),
                store.dailyGain(p).on(today(s)),
                balanceToday(s).dailyGainCap(),
                VirtueRules.progress(s.virtue().titles(), s.virtue().balance(), score));
    }

    /**
     * Applies a deed's configured points, within the daily cap and range, and tells the player. {@code reasonArgs}
     * fill placeholders in {@code reasons.<deed>}.
     */
    public void deed(Player p, Deed deed, TagResolver... reasonArgs) {
        Settings s = settings.get();
        int points = s.virtue().points(deed);
        if (points == 0) return;
        long today = today(s);
        int gainedToday = store.dailyGain(p).on(today);
        DeedOutcome outcome =
                VirtueRules.apply(s.virtue().titles(), balanceToday(s), store.score(p), gainedToday, points);
        store.setScore(p, outcome.after());
        if (outcome.points() > 0) store.setDailyGain(p, new DailyGain(today, gainedToday + outcome.points()));
        if (outcome.titleChanged()) refreshEffects(p);
        refreshDisplay(p);
        record(p);
        view.deedApplied(p, outcome, messages.get("reasons." + deed.key(), reasonArgs));
    }

    /** Effects, display and index, after a score change, join or reload. */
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
        if (settings.get().enabled(Feature.VIRTUE_DISPLAY)) display.show(p, status(p), store.hud(p));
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

    private long today(Settings s) {
        return date(s).toEpochDay();
    }

    private LocalDate date(Settings s) {
        return clock.instant().atZone(s.zone()).toLocalDate();
    }

    /** The balance with today's cap: higher on a great feast. */
    private VirtueBalance balanceToday(Settings s) {
        return s.virtue().balance().forDay(feastDay.test(date(s)));
    }
}
