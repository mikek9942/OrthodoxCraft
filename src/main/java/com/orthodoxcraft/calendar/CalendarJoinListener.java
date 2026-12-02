package com.orthodoxcraft.calendar;

import static com.orthodoxcraft.core.Messages.arg;

import com.orthodoxcraft.OrthodoxCraft;
import com.orthodoxcraft.calendar.OrthodoxCalendar.Day;
import com.orthodoxcraft.calendar.OrthodoxCalendar.Fast;
import com.orthodoxcraft.core.Feature;
import net.kyori.adventure.title.Title;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

/** On join: the Paschal greeting, today's feast and today's fast. */
public final class CalendarJoinListener implements Listener {

    private static final long DELAY_TICKS = 40;

    private final OrthodoxCraft plugin;

    public CalendarJoinListener(OrthodoxCraft plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player p = event.getPlayer();
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> announce(p), DELAY_TICKS);
    }

    private void announce(Player p) {
        if (!p.isOnline()) return;
        var msg = plugin.messages();
        var cal = plugin.calendar();
        Day today = cal.todayInfo();
        if (cal.isPaschalSeason(cal.today())) {
            p.showTitle(Title.title(msg.get("join.paschal-title"), msg.get("join.paschal-subtitle")));
        }
        if (today.feast() != null) msg.send(p, "join.feast", arg("feast", today.feast()));
        if (plugin.settings().enabled(Feature.FASTING) && (today.fast() == Fast.STRICT || today.fast() == Fast.MEAT)) {
            msg.send(
                    p,
                    "join.fast",
                    arg("reason", today.reason()),
                    arg("rule", msg.get("fast." + today.fast().key())));
        }
    }
}
