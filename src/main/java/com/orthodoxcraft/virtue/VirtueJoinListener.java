package com.orthodoxcraft.virtue;

import com.orthodoxcraft.OrthodoxCraft;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

/** Title effects and the display are transient, so they go back on at every join and after death. */
public final class VirtueJoinListener implements Listener {

    private final OrthodoxCraft plugin;

    public VirtueJoinListener(OrthodoxCraft plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        plugin.virtue().refresh(event.getPlayer());
    }

    /** Death resets attributes; put the title's effects back once the new body exists. */
    @EventHandler(priority = EventPriority.MONITOR)
    public void onRespawn(PlayerRespawnEvent event) {
        var p = event.getPlayer();
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            if (!p.isOnline()) return;
            plugin.virtue().refreshEffects(p);
            plugin.virtue().refreshDisplay(p);
        });
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        plugin.virtue().quit(event.getPlayer());
    }
}
