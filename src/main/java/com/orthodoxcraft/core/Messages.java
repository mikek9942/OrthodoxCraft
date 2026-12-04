package com.orthodoxcraft.core;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Player-facing text from messages.yml (MiniMessage). Missing keys fall back to the copy bundled in the jar.
 * Placeholders such as {@code <player>} are filled with {@link #arg}, which never parses tags in the value.
 */
public final class Messages {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    private final JavaPlugin plugin;
    private volatile YamlConfiguration yaml = new YamlConfiguration();
    /** Missing keys already logged since the last reload; displays refresh every minute. */
    private final Set<String> warned = ConcurrentHashMap.newKeySet();

    public Messages(JavaPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        File file = new File(plugin.getDataFolder(), "messages.yml");
        if (!file.exists()) plugin.saveResource("messages.yml", false);
        YamlConfiguration loaded = YamlConfiguration.loadConfiguration(file);
        try (InputStream in = plugin.getResource("messages.yml")) {
            if (in != null) {
                loaded.setDefaults(
                        YamlConfiguration.loadConfiguration(new InputStreamReader(in, StandardCharsets.UTF_8)));
            }
        } catch (IOException e) {
            plugin.getLogger().warning("Couldn't read bundled messages.yml: " + e.getMessage());
        }
        yaml = loaded;
        warned.clear();
    }

    public Component get(String key, TagResolver... args) {
        String raw = yaml.getString(key);
        if (raw == null) {
            if (warned.add(key)) plugin.getLogger().warning("Missing message: " + key);
            return Component.text(key);
        }
        return MM.deserialize(raw, args);
    }

    public void send(Audience to, String key, TagResolver... args) {
        to.sendMessage(get(key, args));
    }

    /** A placeholder whose value is shown literally. */
    public static TagResolver arg(String name, Object value) {
        return Placeholder.unparsed(name, String.valueOf(value));
    }

    /** A placeholder whose value is already a component. */
    public static TagResolver arg(String name, Component value) {
        return Placeholder.component(name, value);
    }
}
