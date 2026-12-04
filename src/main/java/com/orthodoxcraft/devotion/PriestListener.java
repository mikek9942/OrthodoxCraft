package com.orthodoxcraft.devotion;

import com.orthodoxcraft.core.Messages;
import com.orthodoxcraft.core.Sounds;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;

/** Right-click a priest to confess. Priests can't be hurt or stripped. */
public final class PriestListener implements Listener {

    private final Priests priests;
    private final DevotionService devotion;
    private final Messages messages;
    private final Sounds sounds;

    public PriestListener(Priests priests, DevotionService devotion, Messages messages, Sounds sounds) {
        this.priests = priests;
        this.devotion = devotion;
        this.messages = messages;
        this.sounds = sounds;
    }

    /**
     * LOWEST and not ignoring cancelled events: priests are our NPCs, placed by an admin, usually at spawn. A
     * spawn-protection plugin that cancels entity clicks there would otherwise block confession. Running first and
     * cancelling also stops other plugins (which mostly skip cancelled events) from acting on the click.
     */
    @EventHandler(priority = EventPriority.LOWEST)
    public void onInteract(PlayerInteractEntityEvent event) {
        if (!priests.isPriest(event.getRightClicked())) return;
        event.setCancelled(true);
        if (event.getHand() != EquipmentSlot.HAND) return; // the off-hand click repeats the main one
        var p = event.getPlayer();
        ConfessView.show(p, devotion.confessToPriest(p), messages, sounds);
    }

    /** The precise-position click that comes with every right-click; cancelled so nothing is taken from a priest. */
    @EventHandler(priority = EventPriority.LOWEST)
    public void onInteractAt(PlayerInteractAtEntityEvent event) {
        if (priests.isPriest(event.getRightClicked())) event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (priests.isPriest(event.getEntity())) event.setCancelled(true);
    }
}
