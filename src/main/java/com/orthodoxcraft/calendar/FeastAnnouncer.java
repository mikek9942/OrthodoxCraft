package com.orthodoxcraft.calendar;

import static com.orthodoxcraft.core.Messages.arg;

import com.orthodoxcraft.Settings;
import com.orthodoxcraft.calendar.OrthodoxCalendar.Feast;
import com.orthodoxcraft.core.Feature;
import com.orthodoxcraft.core.Messages;
import java.time.LocalDate;
import java.util.function.Supplier;
import org.bukkit.Server;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

/** Run every so often: when a great feast begins, rings a bell for everyone online and names the feast. */
public final class FeastAnnouncer implements Runnable {

    private final Supplier<OrthodoxCalendar> calendar;
    private final Supplier<Settings> settings;
    private final Messages messages;
    private final Server server;
    private final DayRollover rollover;

    public FeastAnnouncer(
            Supplier<OrthodoxCalendar> calendar, Supplier<Settings> settings, Messages messages, Server server) {
        this.calendar = calendar;
        this.settings = settings;
        this.messages = messages;
        this.server = server;
        this.rollover = new DayRollover(calendar.get().today());
    }

    @Override
    public void run() {
        OrthodoxCalendar cal = calendar.get();
        LocalDate today = cal.today();
        if (!rollover.advance(today)) return;
        Feast feast = cal.of(today).feast();
        if (feast == null || !feast.isGreat()) return;
        Settings s = settings.get();
        if (!s.enabled(Feature.FEAST_EVENTS)) return;
        for (Player p : server.getOnlinePlayers()) {
            messages.send(p, "feast-events.begins", arg("feast", messages.get("feast." + feast.key())));
            sendCap(messages, s, p);
            p.playSound(p.getLocation(), Sound.BLOCK_BELL_USE, 1f, 1f);
        }
    }

    /** Tells the player today's higher virtue cap, if the feast raises it. */
    static void sendCap(Messages messages, Settings s, Player p) {
        var b = s.virtue().balance();
        if (b.feastDailyGainCap() > b.dailyGainCap()) {
            messages.send(p, "feast-events.cap", arg("cap", b.feastDailyGainCap()));
        }
    }
}
