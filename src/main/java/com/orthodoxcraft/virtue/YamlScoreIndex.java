package com.orthodoxcraft.virtue;

import java.io.File;
import java.io.IOException;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.logging.Logger;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

/** {@link ScoreIndex} in a YAML file. Changes are held in memory until {@link #flush}. */
public final class YamlScoreIndex implements ScoreIndex {

    private final File file;
    private final Logger log;
    private final Map<UUID, IndexEntry> entries = new LinkedHashMap<>();
    private boolean dirty;

    public YamlScoreIndex(File file, Logger log) {
        this.file = file;
        this.log = log;
        load();
    }

    private void load() {
        if (!file.exists()) return;
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        for (String key : yaml.getKeys(false)) {
            ConfigurationSection s = yaml.getConfigurationSection(key);
            if (s == null) continue;
            try {
                UUID id = UUID.fromString(key);
                entries.put(id, new IndexEntry(id, s.getString("name", key), s.getInt("score")));
            } catch (IllegalArgumentException e) {
                log.warning("scores.yml: skipping " + key + " (not a UUID)");
            }
        }
    }

    @Override
    public void put(IndexEntry entry) {
        if (!entry.equals(entries.put(entry.id(), entry))) dirty = true;
    }

    @Override
    public Optional<IndexEntry> byId(UUID id) {
        return Optional.ofNullable(entries.get(id));
    }

    @Override
    public Optional<IndexEntry> byName(String name) {
        return entries.values().stream()
                .filter(e -> e.name().equalsIgnoreCase(name))
                .findFirst();
    }

    @Override
    public Collection<IndexEntry> all() {
        return List.copyOf(entries.values());
    }

    @Override
    public void flush() {
        if (!dirty) return;
        YamlConfiguration yaml = new YamlConfiguration();
        for (IndexEntry e : entries.values()) {
            yaml.set(e.id() + ".name", e.name());
            yaml.set(e.id() + ".score", e.score());
        }
        try {
            yaml.save(file); // creates the parent folder
            dirty = false;
        } catch (IOException e) {
            log.warning("Couldn't save scores.yml: " + e.getMessage());
        }
    }
}
