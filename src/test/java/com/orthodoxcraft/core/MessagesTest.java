package com.orthodoxcraft.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.orthodoxcraft.CapturedLog;
import com.orthodoxcraft.OrthodoxCraft;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;

class MessagesTest {

    private OrthodoxCraft plugin;
    private final CapturedLog log = new CapturedLog();

    @BeforeEach
    void setUp() {
        MockBukkit.mock();
        plugin = MockBukkit.load(OrthodoxCraft.class);
        log.attachTo(plugin.getLogger());
    }

    @AfterEach
    void tearDown() {
        log.detachFrom(plugin.getLogger());
        MockBukkit.unmock();
    }

    @Test
    void missingKeyWarnsOncePerReload() {
        Messages messages = new Messages(plugin);
        for (int i = 0; i < 3; i++) messages.get("no.such-key");
        assertEquals(List.of("Missing message: no.such-key"), log.warnings());
        messages.reload();
        messages.get("no.such-key");
        assertEquals(2, log.warnings().size());
    }
}
