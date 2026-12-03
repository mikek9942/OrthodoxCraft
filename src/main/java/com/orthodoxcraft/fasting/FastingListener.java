package com.orthodoxcraft.fasting;

import static com.orthodoxcraft.core.Messages.arg;

import com.orthodoxcraft.OrthodoxCraft;
import com.orthodoxcraft.calendar.OrthodoxCalendar.Day;
import com.orthodoxcraft.core.Feature;
import com.orthodoxcraft.core.Settings;
import com.orthodoxcraft.virtue.Deed;
import org.bukkit.Material;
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
        Material food = event.getItem().getType();
        boolean broke = switch (today.fast()) {
            case STRICT, WINE_OIL ->
                s.meat().contains(food) || s.dairy().contains(food) || s.fish().contains(food);
            case FISH -> s.meat().contains(food) || s.dairy().contains(food);
            case DAIRY -> s.meat().contains(food);
            case NONE, FAST_FREE -> false;
        };
        if (broke) plugin.virtue().deed(event.getPlayer(), Deed.BREAK_FAST, arg("reason", today.reason()));
    }
}
