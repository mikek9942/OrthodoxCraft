package com.orthodoxcraft.virtue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.orthodoxcraft.OrthodoxCraft;
import com.orthodoxcraft.core.Messages;
import com.orthodoxcraft.core.Settings;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.function.Supplier;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

class VirtueServiceTest {

    private ServerMock server;
    private OrthodoxCraft plugin;
    private PlayerMock player;
    private MutableClock clock;
    private VirtueService virtue;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(OrthodoxCraft.class);
        player = server.addPlayer();
        clock = new MutableClock();
        Supplier<Settings> settings = () -> Settings.load(new YamlConfiguration(), plugin.getLogger());
        virtue = new VirtueService(
                settings, new PdcVirtueStore(plugin), messages(), new ChatVirtueView(messages()), clock);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void deedAddsConfiguredPoints() {
        virtue.deed(player, Deed.PRAY);
        virtue.deed(player, Deed.KILL_VILLAGER);
        assertEquals(Deed.PRAY.defaultPoints() + Deed.KILL_VILLAGER.defaultPoints(), virtue.score(player));
    }

    @Test
    void crossingAThresholdAnnouncesTheNewTitle() {
        virtue.setScore(player, 49);
        virtue.deed(player, Deed.PRAY);
        String chat = net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText()
                .serialize(player.nextComponentMessage());
        assertTrue(chat.contains("Pious"), chat);
    }

    @Test
    void cooldownBlocksUntilItExpires() {
        assertEquals(0, virtue.tryCooldown(player, Cooldown.PRAY));
        clock.advance(Duration.ofSeconds(100));
        assertEquals(200, virtue.tryCooldown(player, Cooldown.PRAY));
        clock.advance(Duration.ofSeconds(200));
        assertEquals(0, virtue.tryCooldown(player, Cooldown.PRAY));
    }

    @Test
    void cooldownIsStoredOnThePlayerSoItSurvivesRestarts() {
        virtue.tryCooldown(player, Cooldown.CONFESS);
        var fresh = new VirtueService(
                () -> Settings.load(new YamlConfiguration(), plugin.getLogger()),
                new PdcVirtueStore(plugin),
                messages(),
                new ChatVirtueView(messages()),
                clock);
        assertTrue(fresh.tryCooldown(player, Cooldown.CONFESS) > 0);
    }

    private Messages messages() {
        return new Messages(plugin);
    }

    private static final class MutableClock extends Clock {
        private Instant now = Instant.parse("2026-12-01T12:00:00Z");

        void advance(Duration d) {
            now = now.plus(d);
        }

        @Override
        public ZoneOffset getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(java.time.ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }
    }
}
