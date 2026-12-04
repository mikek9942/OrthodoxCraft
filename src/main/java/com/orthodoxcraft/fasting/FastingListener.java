package com.orthodoxcraft.fasting;

import com.orthodoxcraft.OrthodoxCraft;
import com.orthodoxcraft.Settings;
import com.orthodoxcraft.calendar.OrthodoxCalendar.Day;
import com.orthodoxcraft.core.Feature;
import com.orthodoxcraft.virtue.Deed;
import com.orthodoxcraft.virtue.Reason;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemConsumeEvent;

/** Eating forbidden food on a fast day costs virtue. The food isn't blocked. */
public final class FastingListener implements Listener {

    private final OrthodoxCraft plugin;

    public FastingListener(OrthodoxCraft plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEat(PlayerItemConsumeEvent event) {
        Settings s = plugin.settings();
        if (!s.enabled(Feature.FASTING)) return;
        Day today = plugin.calendar().todayInfo();
        if (today.period() != null
                && FastRules.breaks(
                        today.fast(), s.fasting().foodKind(event.getItem().getType()))) {
            plugin.virtue()
                    .deed(
                            event.getPlayer(),
                            Deed.BREAK_FAST,
                            new Reason.Message(
                                    "reason", "period." + today.period().key()));
        }
    }
}
