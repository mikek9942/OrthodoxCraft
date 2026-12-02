package com.orthodoxcraft.devotion;

import static com.orthodoxcraft.core.Messages.arg;

import com.orthodoxcraft.OrthodoxCraft;
import com.orthodoxcraft.core.Feature;
import com.orthodoxcraft.virtue.Cooldown;
import com.orthodoxcraft.virtue.Deed;
import java.util.UUID;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;

/** A dropped item picked up by another player counts as alms for the thrower. */
public final class AlmsListener implements Listener {

    private final OrthodoxCraft plugin;

    public AlmsListener(OrthodoxCraft plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPickup(EntityPickupItemEvent event) {
        if (!plugin.settings().enabled(Feature.ALMS)) return;
        if (!(event.getEntity() instanceof Player receiver)) return;
        UUID throwerId = event.getItem().getThrower();
        if (throwerId == null || throwerId.equals(receiver.getUniqueId())) return;

        Player giver = plugin.getServer().getPlayer(throwerId);
        if (giver == null) return;
        if (plugin.virtue().tryCooldown(giver, Cooldown.ALMS) == 0) {
            plugin.virtue().deed(giver, Deed.ALMS, arg("player", receiver.getName()));
        }
    }
}
