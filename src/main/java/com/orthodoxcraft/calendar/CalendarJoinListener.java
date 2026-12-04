package com.orthodoxcraft.calendar;

import com.orthodoxcraft.Settings;
import com.orthodoxcraft.calendar.CalendarView.JoinGreeting;
import com.orthodoxcraft.calendar.OrthodoxCalendar.Day;
import com.orthodoxcraft.core.Feature;
import java.time.LocalDate;
import java.util.OptionalInt;
import java.util.function.Supplier;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.Plugin;

/** On join: the Paschal greeting, today's feast (and its virtue cap) and today's fast. */
public final class CalendarJoinListener implements Listener {

    private static final long DELAY_TICKS = 40;

    private final Plugin plugin;
    private final Supplier<OrthodoxCalendar> calendar;
    private final Supplier<Settings> settings;
    private final Supplier<OptionalInt> raisedCap;
    private final CalendarView view;

    /** {@code raisedCap}: the feast-day virtue cap, if it's above the daily one. */
    public CalendarJoinListener(
            Plugin plugin,
            Supplier<OrthodoxCalendar> calendar,
            Supplier<Settings> settings,
            Supplier<OptionalInt> raisedCap,
            CalendarView view) {
        this.plugin = plugin;
        this.calendar = calendar;
        this.settings = settings;
        this.raisedCap = raisedCap;
        this.view = view;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player p = event.getPlayer();
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> announce(p), DELAY_TICKS);
    }

    private void announce(Player p) {
        if (!p.isOnline()) return;
        OrthodoxCalendar cal = calendar.get();
        Settings s = settings.get();
        LocalDate date = cal.today();
        Day today = cal.of(date);
        boolean fast = s.enabled(Feature.FASTING) && today.fast().isFast() && today.period() != null;
        view.joinGreeting(
                p,
                new JoinGreeting(
                        cal.isPaschalSeason(date),
                        today.feast(),
                        FeastEvents.on(s, cal, date) ? raisedCap.get() : OptionalInt.empty(),
                        fast ? today.fast() : null,
                        fast ? today.period() : null));
    }
}
