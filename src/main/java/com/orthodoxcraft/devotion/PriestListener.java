package com.orthodoxcraft.devotion;

import com.orthodoxcraft.OrthodoxCraft;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;

/** Right-click a priest to confess. Priests can't be hurt. */
public final class PriestListener implements Listener {

    private final OrthodoxCraft plugin;

    public PriestListener(OrthodoxCraft plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onInteract(PlayerInteractEntityEvent event) {
        if (!plugin.priests().isPriest(event.getRightClicked())) return;
        event.setCancelled(true);
        if (event.getHand() != EquipmentSlot.HAND) return;
        var p = event.getPlayer();
        ConfessView.show(p, plugin.devotion().confessToPriest(p), plugin.messages());
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (plugin.priests().isPriest(event.getEntity())) event.setCancelled(true);
    }
}
