package com.orthodoxcraft.virtue;

import com.orthodoxcraft.OrthodoxCraft;
import com.orthodoxcraft.core.Feature;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.Tameable;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerQuitEvent;

/** Killing villagers, tamed animals and players. Killing a player who attacked you first is self-defence. */
public final class SinListener implements Listener {

    private final OrthodoxCraft plugin;
    private final SelfDefence selfDefence = new SelfDefence();

    public SinListener(OrthodoxCraft plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player victim)) return;
        Player attacker = switch (event.getDamager()) {
            case Player p -> p;
            case Projectile pr when pr.getShooter() instanceof Player p -> p;
            default -> null;
        };
        if (attacker != null)
            selfDefence.hit(
                    attacker.getUniqueId(), victim.getUniqueId(), plugin.clock().millis());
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
        } else if (victim instanceof Player && !selfDefence(killer, victim)) {
            plugin.virtue().deed(killer, Deed.KILL_PLAYER);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        selfDefence.forget(event.getPlayer().getUniqueId());
    }

    private boolean selfDefence(Player killer, LivingEntity victim) {
        return selfDefence.isDefence(
                killer.getUniqueId(),
                victim.getUniqueId(),
                plugin.clock().millis(),
                plugin.settings().virtue().selfDefence().toMillis());
    }
}
