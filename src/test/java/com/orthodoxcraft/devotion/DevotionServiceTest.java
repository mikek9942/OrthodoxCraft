package com.orthodoxcraft.devotion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import com.orthodoxcraft.OrthodoxCraft;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

class DevotionServiceTest {

    private OrthodoxCraft plugin;
    private PlayerMock player;
    private World world;

    @BeforeEach
    void setUp() {
        ServerMock server = MockBukkit.mock();
        plugin = MockBukkit.load(OrthodoxCraft.class);
        world = server.addSimpleWorld("world");
        player = server.addPlayer();
        player.teleport(new Location(world, 0, 64, 0));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void confessNeedsALectern() {
        plugin.virtue().setScore(player, -30);
        assertInstanceOf(ConfessResult.NoLectern.class, plugin.devotion().confess(player));
        assertEquals(-30, plugin.virtue().score(player));
    }

    @Test
    void confessRecoversPartOfANegativeScoreOncePerDay() {
        world.getBlockAt(2, 64, 0).setType(Material.LECTERN);
        plugin.virtue().setScore(player, -80);
        assertEquals(new ConfessResult.Confessed(-80, -55), plugin.devotion().confess(player));
        assertEquals(-55, plugin.virtue().score(player));

        plugin.virtue().setScore(player, -5);
        assertInstanceOf(ConfessResult.Wait.class, plugin.devotion().confess(player));
    }

    @Test
    void nothingToConfessAtZero() {
        world.getBlockAt(2, 64, 0).setType(Material.LECTERN);
        assertInstanceOf(ConfessResult.NothingToConfess.class, plugin.devotion().confess(player));
    }

    @Test
    void prayIsRateLimited() {
        assertInstanceOf(PrayResult.Prayed.class, plugin.devotion().pray(player));
        assertInstanceOf(PrayResult.Wait.class, plugin.devotion().pray(player));
    }
}
