package com.orthodoxcraft.virtue;

import com.orthodoxcraft.OrthodoxCraft;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

/** Title effects and the display are transient, so they go back on at every join. */
public final class VirtueJoinListener implements Listener {

    private final OrthodoxCraft plugin;

    public VirtueJoinListener(OrthodoxCraft plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        plugin.virtue().refresh(event.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        plugin.virtue().clearDisplay(event.getPlayer());
    }
}
