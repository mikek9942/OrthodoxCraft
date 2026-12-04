package com.orthodoxcraft.calendar;

import com.orthodoxcraft.Settings;
import java.time.LocalDate;
import java.util.OptionalInt;
import java.util.function.Supplier;
import org.bukkit.Server;
import org.bukkit.entity.Player;

/** Run every so often: when a great feast begins, tells everyone online through the {@link CalendarView}. */
public final class FeastAnnouncer implements Runnable {

    private final Supplier<OrthodoxCalendar> calendar;
    private final Supplier<Settings> settings;
    private final Supplier<OptionalInt> raisedCap;
    private final Server server;
    private final CalendarView view;
    private final DayRollover rollover;

    /** {@code raisedCap}: the feast-day virtue cap, if it's above the daily one. */
    public FeastAnnouncer(
            Supplier<OrthodoxCalendar> calendar,
            Supplier<Settings> settings,
            Supplier<OptionalInt> raisedCap,
            Server server,
            CalendarView view) {
        this.calendar = calendar;
        this.settings = settings;
        this.raisedCap = raisedCap;
        this.server = server;
        this.view = view;
        this.rollover = new DayRollover(calendar.get().today());
    }

    @Override
    public void run() {
        OrthodoxCalendar cal = calendar.get();
        LocalDate today = cal.today();
        if (!rollover.advance(today)) return;
        FeastEvents.greatFeast(settings.get(), cal, today).ifPresent(feast -> {
            OptionalInt cap = raisedCap.get();
            for (Player p : server.getOnlinePlayers()) view.feastBegins(p, feast, cap);
        });
    }
}
