package com.orthodoxcraft.virtue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.orthodoxcraft.OrthodoxCraft;
import org.bukkit.attribute.Attribute;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

class VirtueJoinListenerTest {

    private ServerMock server;
    private OrthodoxCraft plugin;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(OrthodoxCraft.class);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void titleEffectsComeBackAfterDeath() {
        PlayerMock p = server.addPlayer();
        double base = p.getAttribute(Attribute.MAX_HEALTH).getValue();
        plugin.virtue().setScore(p, 95);
        p.setHealth(0);
        plugin.virtue().clearEffects(p); // what the server does to a dead player's attributes
        p.respawn();
        server.getScheduler().performTicks(1);
        assertEquals(base + 4, p.getAttribute(Attribute.MAX_HEALTH).getValue());
    }

    @Test
    void quittingForgetsThePublishedStatus() {
        PlayerMock p = server.addPlayer();
        assertTrue(plugin.virtue().published(p.getUniqueId()).isPresent());
        p.disconnect();
        assertTrue(plugin.virtue().published(p.getUniqueId()).isEmpty());
    }
}
