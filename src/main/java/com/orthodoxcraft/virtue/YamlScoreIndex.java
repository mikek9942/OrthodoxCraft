package com.orthodoxcraft.virtue;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Clock;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;

/**
 * {@link ScoreIndex} in a YAML file. Changes are held in memory until written; a write goes to a temporary file that
 * then replaces scores.yml, so a crash mid-write never leaves it half written. If scores.yml can't be read, it's
 * copied aside and never overwritten. A name passing to another UUID deletes the old holder's entry by design: names
 * are unique, and that player shows up again under their new name when they next join.
 */
public final class YamlScoreIndex implements ScoreIndex {

    private static final Comparator<IndexEntry> BY_NAME =
            Comparator.comparing(IndexEntry::name, String.CASE_INSENSITIVE_ORDER);

    private final Path file;
    private final Path tmp;
    private final Logger log;
    private final Clock clock;
    private final Map<UUID, IndexEntry> entries = new ConcurrentHashMap<>();
    private final Object writeLock = new Object();
    private final boolean writable;
    /** Bumped on every change. Main thread only. */
    private long version;
    /** The last version written to disk. Guarded by {@link #writeLock}. */
    private long savedVersion;

    public YamlScoreIndex(File file, Logger log, Clock clock) {
        this.file = file.toPath();
        this.tmp = this.file.resolveSibling(file.getName() + ".tmp");
        this.log = log;
        this.clock = clock;
        this.writable = load();
    }

    /** False if the file exists but couldn't be read. */
    private boolean load() {
        if (!Files.exists(file)) return true;
        YamlConfiguration yaml = new YamlConfiguration();
        try {
            yaml.load(file.toFile());
        } catch (IOException | InvalidConfigurationException e) {
            Path broken = file.resolveSibling(
                    file.getFileName() + ".broken-" + clock.instant().getEpochSecond());
            try {
                Files.copy(file, broken, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException copy) {
                log.log(Level.WARNING, "Couldn't copy scores.yml aside", copy);
            }
            log.log(
                    Level.SEVERE,
                    "Couldn't read scores.yml; it won't be saved until fixed. Copy kept as " + broken.getFileName(),
                    e);
            return false;
        }
        for (String key : yaml.getKeys(false)) {
            ConfigurationSection s = yaml.getConfigurationSection(key);
            if (s == null) continue;
            try {
                UUID id = UUID.fromString(key);
                put(new IndexEntry(id, s.getString("name", key), s.getInt("score")));
            } catch (IllegalArgumentException e) {
                log.warning("scores.yml: skipping " + key + " (not a UUID)");
            }
        }
        version = 0;
        return true;
    }

    @Override
    public void put(IndexEntry entry) {
        if (entry.equals(entries.put(entry.id(), entry))) return;
        // A name belongs to one player: whoever had it before has since been renamed.
        entries.values().removeIf(e -> !e.id().equals(entry.id()) && e.name().equalsIgnoreCase(entry.name()));
        version++;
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
    public Optional<Runnable> pendingWrite() {
        long v = version;
        synchronized (writeLock) {
            if (!writable || v == savedVersion) return Optional.empty();
        }
        YamlConfiguration yaml = new YamlConfiguration();
        for (IndexEntry e : entries.values().stream().sorted(BY_NAME).toList()) {
            yaml.set(e.id() + ".name", e.name());
            yaml.set(e.id() + ".score", e.score());
        }
        String text = yaml.saveToString();
        return Optional.of(() -> write(v, text));
    }

    private void write(long v, String text) {
        synchronized (writeLock) {
            if (v <= savedVersion) return; // a newer snapshot already went out
            try {
                Path dir = file.toAbsolutePath().getParent();
                if (dir != null) Files.createDirectories(dir);
                Files.writeString(tmp, text, StandardCharsets.UTF_8);
                try {
                    Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
                } catch (AtomicMoveNotSupportedException e) {
                    Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
                }
                savedVersion = v;
            } catch (IOException e) {
                log.warning("Couldn't save scores.yml: " + e.getMessage());
            }
        }
    }
}
