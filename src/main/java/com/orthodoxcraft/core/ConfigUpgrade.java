package com.orthodoxcraft.core;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import org.bukkit.configuration.ConfigurationSection;

/**
 * Bukkit never adds new keys to a server's existing config.yml. This compares it with the jar's default config and
 * says what's missing, without rewriting the admin's file.
 */
public final class ConfigUpgrade {

    /** The {@code config-version} of the bundled config.yml. Raise it when keys are added, renamed or removed. */
    public static final int CURRENT_VERSION = 1;

    private static final String VERSION_KEY = "config-version";

    private ConfigUpgrade() {}

    /** The file's {@code config-version}; 0 for a file from before versioning. */
    public static int version(ConfigurationSection config) {
        return config.get(VERSION_KEY, null) instanceof Number n ? n.intValue() : 0;
    }

    /** Leaf keys set in {@code defaults} but not in {@code config}, in file order. Ignores Bukkit's in-jar defaults. */
    public static List<String> missingKeys(ConfigurationSection defaults, ConfigurationSection config) {
        List<String> missing = new ArrayList<>();
        for (String key : defaults.getKeys(true)) {
            if (!defaults.isConfigurationSection(key) && config.get(key, null) == null) missing.add(key);
        }
        return missing;
    }

    /** Logs one warning for missing keys and one for an old file. Returns the file's version. */
    public static int check(ConfigurationSection defaults, ConfigurationSection config, Logger log) {
        List<String> missing = missingKeys(defaults, config);
        if (!missing.isEmpty()) {
            log.warning("config.yml is missing " + missing.size() + " key(s); using defaults for: "
                    + String.join(", ", missing) + ". Copy them from the default config.yml to change them.");
        }
        int version = version(config);
        if (version < CURRENT_VERSION) {
            log.warning("config.yml is version " + version + "; this plugin's is " + CURRENT_VERSION
                    + ". It still works; compare it with the default config.yml for new options.");
        }
        return version;
    }
}
