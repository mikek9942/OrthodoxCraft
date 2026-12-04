package com.orthodoxcraft.devotion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.orthodoxcraft.MutableClock;
import com.orthodoxcraft.OrthodoxCraft;
import com.orthodoxcraft.TestSources;
import com.orthodoxcraft.core.AdminCommand;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Mannequin;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.util.Vector;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

/** The priest NPC: clicking, protection, and {@code /oc priest}. */
class PriestTest {

    private ServerMock server;
    private OrthodoxCraft plugin;
    private PlayerMock player;
    private World world;
    private AdminCommand admin;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(OrthodoxCraft.class);
        new MutableClock().useIn(plugin); // an ordinary day, not a feast
        world = server.addSimpleWorld("world");
        player = server.addPlayer();
        player.teleport(new Location(world, 0, 64, 0));
        server.getScheduler().performTicks(40); // join greeting
        drain();
        admin = new AdminCommand(plugin.messages(), () -> {}, () -> "1", () -> 7)
                .register("priest", new PriestSubcommand(plugin.messages(), plugin.priests()));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void rightClickingAPriestConfessesAndCancelsTheClick() {
        plugin.virtue().setScore(player, -80);
        var event = new PlayerInteractEntityEvent(player, priest(), EquipmentSlot.HAND);
        server.getPluginManager().callEvent(event);
        assertTrue(event.isCancelled());
        assertEquals(-55, plugin.virtue().score(player));
        assertTrue(player.getHeardSounds().getFirst().getSound().contains("block.bell.resonate"));
    }

    @Test
    void theOffHandClickIsCancelledButDoesNotConfess() {
        plugin.virtue().setScore(player, -80);
        drain(); // the new title is announced
        var event = new PlayerInteractEntityEvent(player, priest(), EquipmentSlot.OFF_HAND);
        server.getPluginManager().callEvent(event);
        assertTrue(event.isCancelled());
        assertEquals(-80, plugin.virtue().score(player));
        assertNull(player.nextComponentMessage());
    }

    @Test
    void aClickCancelledByAProtectionPluginStillConfesses() {
        plugin.virtue().setScore(player, -80);
        var event = new PlayerInteractEntityEvent(player, priest(), EquipmentSlot.HAND);
        event.setCancelled(true);
        server.getPluginManager().callEvent(event);
        assertEquals(-55, plugin.virtue().score(player));
    }

    @Test
    void clicksOnOtherMannequinsAreLeftAlone() {
        Mannequin m = world.spawn(new Location(world, 2, 64, 0), Mannequin.class);
        var event = new PlayerInteractEntityEvent(player, m, EquipmentSlot.HAND);
        server.getPluginManager().callEvent(event);
        assertFalse(event.isCancelled());
    }

    @Test
    void thePositionedClickIsCancelled() {
        var event = new PlayerInteractAtEntityEvent(player, priest(), new Vector(), EquipmentSlot.HAND);
        server.getPluginManager().callEvent(event);
        assertTrue(event.isCancelled());
    }

    @Test
    @SuppressWarnings("removal") // the event constructor; servers build it internally
    void priestsTakeNoDamage() {
        var event = new EntityDamageEvent(
                priest(),
                EntityDamageEvent.DamageCause.ENTITY_ATTACK,
                DamageSource.builder(DamageType.GENERIC).build(),
                5);
        server.getPluginManager().callEvent(event);
        assertTrue(event.isCancelled());
    }

    @Test
    void removeWithNoPriestNearbyNamesTheRadius() {
        admin.execute(TestSources.of(player), new String[] {"priest", "remove"});
        assertEquals("No priest within 5 blocks.", plain(player.nextComponentMessage()));
    }

    @Test
    void removeTakesTheNearestPriest() {
        Mannequin priest = priest();
        admin.execute(TestSources.of(player), new String[] {"PRIEST", "remove"});
        assertFalse(priest.isValid());
    }

    @Test
    void theConsoleCannotPlaceAPriest() {
        var console = server.getConsoleSender();
        admin.execute(TestSources.of(console), new String[] {"priest"});
        assertEquals("Only players can do that.", plain(console.nextComponentMessage()));
    }

    @Test
    void unknownSubcommandShowsUsage() {
        admin.execute(TestSources.of(player), new String[] {"smite"});
        assertEquals("Usage: /oc reload|version|priest", plain(player.nextComponentMessage()));
        admin.execute(TestSources.of(player), new String[] {});
        assertTrue(plain(player.nextComponentMessage()).startsWith("Usage: /oc"));
    }

    @Test
    void versionShowsTheConfigVersion() {
        admin.execute(TestSources.of(player), new String[] {"version"});
        assertEquals("☦ OrthodoxCraft 1 (config-version 7)", plain(player.nextComponentMessage()));
    }

    @Test
    void tabCompletionComesFromTheRegistry() {
        var source = TestSources.of(player);
        assertEquals(
                java.util.List.of("reload", "version", "priest"),
                java.util.List.copyOf(admin.suggest(source, new String[] {""})));
        assertEquals(
                java.util.List.of("remove"),
                java.util.List.copyOf(admin.suggest(source, new String[] {"priest", "r"})));
        assertEquals(java.util.List.of(), java.util.List.copyOf(admin.suggest(source, new String[] {"smite", ""})));
    }

    private Mannequin priest() {
        return plugin.priests()
                .spawn(new Location(world, 3, 64, 0), Component.text("Priest"), Component.text("Right-click"));
    }

    private void drain() {
        while (player.nextComponentMessage() != null) {}
    }

    private static String plain(Component c) {
        return c == null ? "" : PlainTextComponentSerializer.plainText().serialize(c);
    }
}
