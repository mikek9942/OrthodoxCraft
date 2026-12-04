package com.orthodoxcraft.integrations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.orthodoxcraft.MutableClock;
import com.orthodoxcraft.OrthodoxCraft;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import org.bukkit.persistence.PersistentDataContainer;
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
        new MutableClock().useIn(plugin); // an ordinary day, not a feast
        var virtue = plugin.virtue();
        values = new PlaceholderValues(
                virtue::published, plugin.scores(), virtue::snapshot, plugin::calendar, plugin.messages());
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private String resolve(PlayerMock p, String name) {
        return values.resolve(p.getUniqueId(), name);
    }

    @Test
    void namesAreUnchanged() {
        assertEquals(List.of("score", "title", "next", "next_points", "today", "cap", "fast"), PlaceholderValues.NAMES);
    }

    @Test
    void onlinePlayerValues() {
        PlayerMock p = server.addPlayer();
        plugin.virtue().setScore(p, 30);
        assertEquals("30", resolve(p, "score"));
        assertEquals("Pious", resolve(p, "title"));
        assertEquals("Righteous", resolve(p, "next"));
        assertEquals("30", resolve(p, "next_points"));
        assertEquals("0", resolve(p, "today"));
        assertFalse(resolve(p, "cap").isEmpty());
        assertEquals("30", resolve(p, "SCORE"));
    }

    @Test
    void topTitleHasNoNext() {
        PlayerMock p = server.addPlayer();
        plugin.virtue().setScore(p, 100);
        assertEquals("", resolve(p, "next"));
        assertEquals("", resolve(p, "next_points"));
    }

    @Test
    void offlinePlayerFallsBackToTheIndex() {
        PlayerMock p = server.addPlayer();
        plugin.virtue().setScore(p, -30);
        p.disconnect();
        assertEquals("-30", resolve(p, "score"));
        assertEquals("Lukewarm", resolve(p, "title"));
        assertEquals("", resolve(p, "today"));
    }

    @Test
    void unknownNamesAreNullAndFastNeedsNoPlayer() {
        assertNull(values.resolve(null, "nope"));
        assertEquals("", values.resolve(null, "score"));
        assertEquals("", values.resolve(UUID.randomUUID(), "score"));
        assertFalse(values.resolve(null, "fast").isEmpty());
    }

    /** PlaceholderAPI may ask from any thread while the main thread changes scores. */
    @Test
    void resolvesOffTheMainThreadWithoutTouchingPlayerData() throws Exception {
        Thread main = Thread.currentThread();
        AtomicBoolean offThreadRead = new AtomicBoolean();
        PlayerMock p = new PlayerMock(server, "Guarded", UUID.randomUUID()) {
            @Override
            public PersistentDataContainer getPersistentDataContainer() {
                if (Thread.currentThread() != main) offThreadRead.set(true);
                return super.getPersistentDataContainer();
            }
        };
        server.addPlayer(p);
        PlayerMock gone = server.addPlayer();
        plugin.virtue().setScore(gone, 40);
        gone.disconnect();

        ExecutorService papi = Executors.newSingleThreadExecutor();
        AtomicBoolean stop = new AtomicBoolean();
        try {
            Future<List<String>> reads = papi.submit(() -> {
                List<String> bad = new ArrayList<>();
                while (!stop.get()) {
                    for (String name : PlaceholderValues.NAMES) {
                        String v = values.resolve(p.getUniqueId(), name);
                        if (v == null
                                || (!name.equals("fast")
                                        && !name.equals("title")
                                        && !name.equals("next")
                                        && !v.matches("-?\\d*"))) bad.add(name + "=" + v);
                    }
                    String offline = values.resolve(gone.getUniqueId(), "score");
                    if (!"40".equals(offline)) bad.add("offline=" + offline);
                }
                return bad;
            });
            for (int i = 0; i < 500; i++) plugin.virtue().setScore(p, (i % 200) - 100);
            stop.set(true);
            assertEquals(List.of(), reads.get(10, TimeUnit.SECONDS));
        } finally {
            papi.shutdownNow();
        }
        assertFalse(offThreadRead.get(), "read player data off the main thread");
        assertTrue(plugin.virtue().published(p.getUniqueId()).isPresent());
    }
}
