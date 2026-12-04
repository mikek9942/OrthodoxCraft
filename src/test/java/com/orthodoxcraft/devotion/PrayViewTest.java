package com.orthodoxcraft.devotion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.orthodoxcraft.MutableClock;
import com.orthodoxcraft.OrthodoxCraft;
import com.orthodoxcraft.TestSources;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

class PrayViewTest {

    private OrthodoxCraft plugin;
    private PlayerMock player;
    private PrayCommand pray;

    @BeforeEach
    void setUp() {
        ServerMock server = MockBukkit.mock();
        plugin = MockBukkit.load(OrthodoxCraft.class);
        new MutableClock().useIn(plugin); // an ordinary day, not a feast
        player = server.addPlayer();
        server.getScheduler().performTicks(40); // join greeting
        while (player.nextComponentMessage() != null) {}
        pray = new PrayCommand(plugin.devotion(), plugin.messages(), plugin.sounds());
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void prayingRingsTheConfiguredBell() {
        pray.execute(TestSources.of(player), new String[0]);
        assertTrue(plain(player.nextComponentMessage()).contains("have mercy on me"));
        var heard = player.getHeardSounds().getFirst();
        assertTrue(heard.getSound().contains("block.bell.use"), heard.getSound());
        assertEquals(0.8f, heard.getPitch());
    }

    @Test
    void theCooldownIsShownAsADuration() {
        pray.execute(TestSources.of(player), new String[0]);
        player.nextComponentMessage();
        pray.execute(TestSources.of(player), new String[0]);
        assertTrue(plain(player.nextComponentMessage()).endsWith("again in 5m."));
    }

    private static String plain(Component c) {
        return c == null ? "" : PlainTextComponentSerializer.plainText().serialize(c);
    }
}
