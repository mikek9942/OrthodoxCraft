package com.orthodoxcraft.virtue;

import com.orthodoxcraft.OrthodoxCraft;
import com.orthodoxcraft.core.Feature;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Tameable;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;

/** Killing villagers, tamed animals and players. */
public final class SinListener implements Listener {

    private final OrthodoxCraft plugin;

    public SinListener(OrthodoxCraft plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onKill(EntityDeathEvent event) {
        if (!plugin.settings().enabled(Feature.SINS)) return;
        LivingEntity victim = event.getEntity();
        Player killer = victim.getKiller();
        if (killer == null || killer.equals(victim)) return;

        if (victim instanceof Villager) {
            plugin.virtue().deed(killer, Deed.KILL_VILLAGER);
        } else if (victim instanceof Tameable pet && pet.isTamed()) {
            plugin.virtue().deed(killer, Deed.KILL_PET);
        } else if (victim instanceof Player) {
            plugin.virtue().deed(killer, Deed.KILL_PLAYER);
        }
    }
}
