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
    private final Server server;
    private final CalendarView view;
    private final DayRollover rollover;

    public FeastAnnouncer(
            Supplier<OrthodoxCalendar> calendar, Supplier<Settings> settings, Server server, CalendarView view) {
        this.calendar = calendar;
        this.settings = settings;
        this.server = server;
        this.view = view;
        this.rollover = new DayRollover(calendar.get().today());
    }

    @Override
    public void run() {
        OrthodoxCalendar cal = calendar.get();
        LocalDate today = cal.today();
        if (!rollover.advance(today)) return;
        Settings s = settings.get();
        FeastEvents.greatFeast(s, cal, today).ifPresent(feast -> {
            OptionalInt cap = FeastEvents.raisedCap(s, cal, today);
            for (Player p : server.getOnlinePlayers()) view.feastBegins(p, feast, cap);
        });
    }
}
