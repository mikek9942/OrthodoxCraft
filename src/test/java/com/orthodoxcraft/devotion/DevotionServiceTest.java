package com.orthodoxcraft.devotion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.orthodoxcraft.MutableClock;
import com.orthodoxcraft.OrthodoxCraft;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Mannequin;
import org.bukkit.inventory.EquipmentSlot;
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
        new MutableClock().useIn(plugin); // an ordinary day, not a feast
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
    void aNearbyPriestCountsAsAPlaceToConfess() {
        plugin.virtue().setScore(player, -30);
        Mannequin priest = spawnPriest(new Location(world, 3, 64, 0));
        assertTrue(plugin.priests().isPriest(priest));
        assertInstanceOf(ConfessResult.Confessed.class, plugin.devotion().confess(player));
    }

    @Test
    void confessingToAPriestSkipsThePlaceCheckButKeepsTheCooldown() {
        plugin.virtue().setScore(player, -80);
        assertEquals(new ConfessResult.Confessed(-80, -55), plugin.devotion().confessToPriest(player));
        assertInstanceOf(ConfessResult.Wait.class, plugin.devotion().confessToPriest(player));
    }

    @Test
    void anUntaggedMannequinIsNotAPriest() {
        Mannequin m = world.spawn(new Location(world, 3, 64, 0), Mannequin.class);
        assertFalse(plugin.priests().isPriest(m));
        plugin.virtue().setScore(player, -30);
        assertInstanceOf(ConfessResult.NoLectern.class, plugin.devotion().confess(player));
    }

    @Test
    void priestsAreDressedAndCannotBeHurt() {
        Mannequin priest = spawnPriest(new Location(world, 3, 64, 0));
        assertTrue(priest.isInvulnerable());
        assertTrue(priest.isImmovable());
        assertEquals(
                Material.LEATHER_CHESTPLATE,
                priest.getEquipment().getItem(EquipmentSlot.CHEST).getType());
        assertEquals(priest, plugin.priests().nearest(player.getLocation(), 5).orElseThrow());
    }

    private Mannequin spawnPriest(Location at) {
        return plugin.priests().spawn(at, Component.text("Priest"), Component.text("Right-click to confess"));
    }

    @Test
    void prayIsRateLimited() {
        assertInstanceOf(PrayResult.Prayed.class, plugin.devotion().pray(player));
        assertInstanceOf(PrayResult.Wait.class, plugin.devotion().pray(player));
    }

    @Test
    void prayHealsForTheConfiguredTime() {
        plugin.devotion().pray(player);
        var regen = player.getPotionEffect(org.bukkit.potion.PotionEffectType.REGENERATION);
        assertEquals(20 * 10, regen.getDuration());
        assertEquals(0, regen.getAmplifier());
    }

    @Test
    void zeroRegenSecondsMeansNoHeal() {
        plugin.getConfig().set("prayer.regen-seconds", 0);
        plugin.saveConfig();
        plugin.reload();
        plugin.devotion().pray(player);
        assertEquals(null, player.getPotionEffect(org.bukkit.potion.PotionEffectType.REGENERATION));
    }

    @Test
    void lecternRadiusAlsoLimitsPriests() {
        plugin.getConfig().set("confession.lectern-radius", 2);
        plugin.saveConfig();
        plugin.reload();
        plugin.virtue().setScore(player, -30);
        spawnPriest(new Location(world, 4, 64, 0));
        assertInstanceOf(ConfessResult.NoLectern.class, plugin.devotion().confess(player));
    }
}
