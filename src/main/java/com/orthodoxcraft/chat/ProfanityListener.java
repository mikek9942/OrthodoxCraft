package com.orthodoxcraft.chat;

import com.orthodoxcraft.OrthodoxCraft;
import com.orthodoxcraft.core.Feature;
import com.orthodoxcraft.core.Settings;
import com.orthodoxcraft.virtue.Deed;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

/** Words from the configured list cost virtue, once per message. Async chat; penalty hops to the main thread. */
public final class ProfanityListener implements Listener {

    private final OrthodoxCraft plugin;

    public ProfanityListener(OrthodoxCraft plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onChat(AsyncChatEvent event) {
        Settings s = plugin.settings();
        if (!s.enabled(Feature.PROFANITY) || s.profanity().isEmpty()) return;
        String text = PlainTextComponentSerializer.plainText().serialize(event.message());
        if (!s.profanity().get().matcher(text).find()) return;

        Player p = event.getPlayer();
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            if (p.isOnline()) plugin.virtue().deed(p, Deed.PROFANITY);
        });
    }
}
