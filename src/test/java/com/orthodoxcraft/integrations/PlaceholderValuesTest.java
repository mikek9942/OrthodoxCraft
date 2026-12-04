package com.orthodoxcraft.integrations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.orthodoxcraft.OrthodoxCraft;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

class PlaceholderValuesTest {

    private ServerMock server;
    private OrthodoxCraft plugin;
    private PlaceholderValues values;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(OrthodoxCraft.class);
        values = new PlaceholderValues(plugin);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void onlinePlayerValues() {
        PlayerMock p = server.addPlayer();
        plugin.virtue().setScore(p, 30);
        assertEquals("30", values.resolve(p, "score"));
        assertEquals("Pious", values.resolve(p, "title"));
        assertEquals("Righteous", values.resolve(p, "next"));
        assertEquals("30", values.resolve(p, "next_points"));
        assertEquals("0", values.resolve(p, "today"));
        assertFalse(values.resolve(p, "cap").isEmpty());
    }

    @Test
    void topTitleHasNoNext() {
        PlayerMock p = server.addPlayer();
        plugin.virtue().setScore(p, 100);
        assertEquals("", values.resolve(p, "next"));
        assertEquals("", values.resolve(p, "next_points"));
    }

    @Test
    void offlinePlayerFallsBackToTheIndex() {
        PlayerMock p = server.addPlayer();
        plugin.virtue().setScore(p, -30);
        p.disconnect();
        assertEquals("-30", values.resolve(p, "score"));
        assertEquals("Lukewarm", values.resolve(p, "title"));
        assertEquals("", values.resolve(p, "today"));
    }

    @Test
    void unknownNamesAreNullAndFastNeedsNoPlayer() {
        assertNull(values.resolve(null, "nope"));
        assertEquals("", values.resolve(null, "score"));
        assertFalse(values.resolve(null, "fast").isEmpty());
    }
}
