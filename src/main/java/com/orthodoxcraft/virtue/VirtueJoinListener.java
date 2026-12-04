package com.orthodoxcraft.virtue;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.plugin.Plugin;

/** Title effects and the display are transient, so they go back on at every join and after death. */
public final class VirtueJoinListener implements Listener {

    private final Plugin plugin;
    private final VirtueService virtue;

    /** {@code plugin}: for the scheduler only. */
    public VirtueJoinListener(Plugin plugin, VirtueService virtue) {
        this.plugin = plugin;
        this.virtue = virtue;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        virtue.refresh(event.getPlayer());
    }

    /** Death resets attributes; put the title's effects back once the new body exists. */
    @EventHandler(priority = EventPriority.MONITOR)
    public void onRespawn(PlayerRespawnEvent event) {
        var p = event.getPlayer();
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            if (!p.isOnline()) return;
            virtue.refreshEffects(p);
            virtue.refreshDisplay(p);
        });
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        virtue.quit(event.getPlayer());
    }
}
