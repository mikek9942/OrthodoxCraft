package com.orthodoxcraft.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.orthodoxcraft.OrthodoxCraft;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;

class MessagesTest {

    private OrthodoxCraft plugin;
    private final List<String> warnings = new ArrayList<>();
    private final Handler handler = new Handler() {
        @Override
        public void publish(LogRecord r) {
            if (r.getLevel() == Level.WARNING) warnings.add(r.getMessage());
        }

        @Override
        public void flush() {}

        @Override
        public void close() {}
    };

    @BeforeEach
    void setUp() {
        MockBukkit.mock();
        plugin = MockBukkit.load(OrthodoxCraft.class);
        plugin.getLogger().addHandler(handler);
    }

    @AfterEach
    void tearDown() {
        plugin.getLogger().removeHandler(handler);
        MockBukkit.unmock();
    }

    @Test
    void missingKeyWarnsOncePerReload() {
        Messages messages = new Messages(plugin);
        for (int i = 0; i < 3; i++) messages.get("no.such-key");
        assertEquals(List.of("Missing message: no.such-key"), warnings);
        messages.reload();
        messages.get("no.such-key");
        assertEquals(2, warnings.size());
    }
}
