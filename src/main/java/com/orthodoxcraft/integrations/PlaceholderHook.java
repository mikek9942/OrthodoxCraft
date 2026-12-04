package com.orthodoxcraft.integrations;

import com.orthodoxcraft.OrthodoxCraft;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.jspecify.annotations.Nullable;

/**
 * {@code %orthodoxcraft_<name>%} for PlaceholderAPI. Only loaded when PlaceholderAPI is enabled. PlaceholderAPI may
 * call {@link #onRequest} off the main thread; {@link PlaceholderValues} is safe there.
 */
public final class PlaceholderHook extends PlaceholderExpansion {

    private final OrthodoxCraft plugin;
    private final PlaceholderValues values;

    private PlaceholderHook(OrthodoxCraft plugin) {
        this.plugin = plugin;
        var virtue = plugin.virtue();
        this.values = new PlaceholderValues(
                virtue::published, plugin.scores(), virtue::snapshot, plugin::calendar, plugin.messages());
    }

    /** Registers the expansion and returns how to unregister it. */
    public static Runnable register(OrthodoxCraft plugin) {
        var hook = new PlaceholderHook(plugin);
        hook.register();
        return hook::unregister;
    }

    @Override
    public String getIdentifier() {
        return "orthodoxcraft";
    }

    @Override
    public String getAuthor() {
        return String.join(", ", plugin.getPluginMeta().getAuthors());
    }

    @Override
    public String getVersion() {
        return plugin.getPluginMeta().getVersion();
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public @Nullable String onRequest(@Nullable OfflinePlayer player, String params) {
        return values.resolve(player == null ? null : player.getUniqueId(), params);
    }
}
