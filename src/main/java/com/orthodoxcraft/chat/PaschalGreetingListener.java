package com.orthodoxcraft.chat;

import com.orthodoxcraft.OrthodoxCraft;
import com.orthodoxcraft.core.Cooldown;
import com.orthodoxcraft.core.Feature;
import com.orthodoxcraft.virtue.Deed;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

/** Rewards answering the Paschal greeting during Paschal season. Async chat; score changes hop to the main thread. */
public final class PaschalGreetingListener implements Listener {

    /** How long after a greeting a reply counts. */
    public static final long REPLY_WINDOW_MS = 60_000;

    private final OrthodoxCraft plugin;
    private final PaschalGreeting greeting = new PaschalGreeting(REPLY_WINDOW_MS);

    public PaschalGreetingListener(OrthodoxCraft plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onChat(AsyncChatEvent event) {
        if (!plugin.settings().enabled(Feature.PASCHAL_GREETING)) return;
        var cal = plugin.calendar();
        if (!cal.isPaschalSeason(cal.today())) return;

        Player p = event.getPlayer();
        String text = PlainTextComponentSerializer.plainText().serialize(event.message());
        long now = plugin.clock().millis();
        if (PaschalGreeting.isGreeting(text)) {
            greeting.greet(p.getUniqueId(), now);
        } else if (PaschalGreeting.isReply(text) && greeting.reply(p.getUniqueId(), now)) {
            plugin.getServer().getScheduler().runTask(plugin, () -> {
                if (p.isOnline() && plugin.cooldowns().tryStart(p, Cooldown.PASCHAL_REPLY) == 0) {
                    plugin.virtue().deed(p, Deed.PASCHAL_REPLY);
                }
            });
        }
    }
}
