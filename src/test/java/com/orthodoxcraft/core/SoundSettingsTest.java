package com.orthodoxcraft.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

class SoundSettingsTest {

    @Test
    void defaultsAreTodaysBells() {
        var s = SoundSettings.load(new ConfigReader(new YamlConfiguration(), Logger.getLogger("test")));
        assertEquals(
                Sound.sound(Key.key("minecraft", "block.bell.use"), Sound.Source.MASTER, 1f, 0.8f), s.sound(Cue.PRAY));
        assertEquals(
                Key.key("minecraft", "block.bell.resonate"),
                s.sound(Cue.CONFESS).name());
        assertEquals(1f, s.sound(Cue.FEAST_BEGINS).pitch());
    }

    @Test
    void aResourcePackSoundIsAccepted() {
        var c = new YamlConfiguration();
        c.set("sounds.pray.key", "orthodoxcraft:pray");
        c.set("sounds.pray.source", "PLAYER");
        var log = new Captured();
        var s = SoundSettings.load(new ConfigReader(c, log.logger));
        assertEquals(Key.key("orthodoxcraft", "pray"), s.sound(Cue.PRAY).name());
        assertEquals(Sound.Source.PLAYER, s.sound(Cue.PRAY).source());
        assertEquals(List.of(), log.messages);
    }

    @Test
    void badValuesWarnAndFallBack() {
        var c = new YamlConfiguration();
        c.set("sounds.pray.key", "Not A Key");
        c.set("sounds.pray.source", "loud");
        c.set("sounds.confess.volume", 50);
        c.set("sounds.confess.pitch", "high");
        var log = new Captured();
        var s = SoundSettings.load(new ConfigReader(c, log.logger));
        assertEquals(Key.key("minecraft", "block.bell.use"), s.sound(Cue.PRAY).name());
        assertEquals(Sound.Source.MASTER, s.sound(Cue.PRAY).source());
        assertEquals(10f, s.sound(Cue.CONFESS).volume());
        assertEquals(1f, s.sound(Cue.CONFESS).pitch());
        for (String key :
                List.of("sounds.pray.key", "sounds.pray.source", "sounds.confess.volume", "sounds.confess.pitch")) {
            assertTrue(log.messages.stream().anyMatch(m -> m.contains(key)), "no warning for " + key);
        }
    }

    private static final class Captured {
        final List<String> messages = new ArrayList<>();
        final Logger logger = Logger.getAnonymousLogger();

        Captured() {
            logger.setUseParentHandlers(false);
            logger.addHandler(new Handler() {
                @Override
                public void publish(LogRecord r) {
                    messages.add(r.getMessage());
                }

                @Override
                public void flush() {}

                @Override
                public void close() {}
            });
        }
    }
}
