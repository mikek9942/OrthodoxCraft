package com.orthodoxcraft.integrations;

import com.orthodoxcraft.OrthodoxCraft;
import com.orthodoxcraft.virtue.Title;
import com.orthodoxcraft.virtue.VirtueSnapshot;
import com.orthodoxcraft.virtue.VirtueStatus;
import java.util.List;
import java.util.Locale;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

/**
 * Values for {@code %orthodoxcraft_<name>%}. Uses no PlaceholderAPI types, so it's testable and safe to load without
 * it. Main thread only.
 */
public final class PlaceholderValues {

    /** Placeholder names, as typed after {@code orthodoxcraft_}. */
    public static final List<String> NAMES = List.of("score", "title", "next", "next_points", "today", "cap", "fast");

    private final OrthodoxCraft plugin;

    public PlaceholderValues(OrthodoxCraft plugin) {
        this.plugin = plugin;
    }

    /**
     * The value of {@code name} for {@code player}: "" when it doesn't apply (unknown player, offline, no next title),
     * null for an unknown name.
     */
    public @Nullable String resolve(@Nullable OfflinePlayer player, String name) {
        String key = name.toLowerCase(Locale.ROOT);
        if (!NAMES.contains(key)) return null;
        if (key.equals("fast")) return fast();
        if (player == null) return "";
        if (player.getPlayer() instanceof Player online) return online(online, key);
        return plugin.virtue()
                .findById(player.getUniqueId())
                .map(e -> fromScore(plugin.virtue().snapshot(e.score()), key))
                .orElse("");
    }

    private String online(Player p, String key) {
        VirtueStatus s = plugin.virtue().status(p);
        return switch (key) {
            case "today" -> String.valueOf(s.gainedToday());
            case "cap" -> String.valueOf(s.dailyCap());
            default -> fromScore(s.virtue(), key);
        };
    }

    /** Values that only need the score; today's gain and cap aren't known offline. */
    private static String fromScore(VirtueSnapshot v, String key) {
        Title next = v.next();
        return switch (key) {
            case "score" -> String.valueOf(v.score());
            case "title" -> v.title().name();
            case "next" -> next == null ? "" : next.name();
            case "next_points" -> next == null ? "" : String.valueOf(next.min() - v.score());
            default -> "";
        };
    }

    private String fast() {
        var day = plugin.calendar().todayInfo();
        return PlainTextComponentSerializer.plainText()
                .serialize(plugin.messages().get("fast." + day.fast().key()));
    }
}
