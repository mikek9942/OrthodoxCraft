package com.orthodoxcraft.virtue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.orthodoxcraft.MutableClock;
import com.orthodoxcraft.OrthodoxCraft;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.command.CommandSender;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

class VirtueCommandTest {

    private ServerMock server;
    private OrthodoxCraft plugin;
    private PlayerMock viewer;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(OrthodoxCraft.class);
        new MutableClock().useIn(plugin); // an ordinary day, not a feast
        viewer = server.addPlayer("viewer");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void topRanksTiesTogetherAndSkipsZero() {
        score("alice", 50);
        score("Bob", 50);
        score("carol", 20, true);
        run("top");
        List<String> lines = drain();
        assertEquals(4, lines.size(), lines.toString()); // header + 3; viewer is at 0
        assertTrue(lines.get(1).startsWith("1. alice"), lines.get(1));
        assertTrue(lines.get(2).startsWith("1. Bob"), lines.get(2));
        assertTrue(lines.get(3).startsWith("3. carol"), lines.get(3));
    }

    @Test
    void anOfflinePlayerIsFoundInTheIndex() {
        score("Dave", -30, true);
        run("dave");
        String line = drain().getFirst();
        assertTrue(line.contains("Dave") && line.contains("-30"), line);
    }

    @Test
    void anOnlinePlayerIsShown() {
        score("erin", 30);
        run("erin");
        String line = drain().getFirst();
        assertTrue(line.contains("erin") && line.contains("Pious") && line.contains("30"), line);
    }

    @Test
    void anUnknownPlayerHasNoScore() {
        run("nobody");
        assertEquals(List.of("No score on record for nobody."), drain());
    }

    private void score(String name, int score) {
        score(name, score, false);
    }

    private void score(String name, int score, boolean leave) {
        PlayerMock p = server.addPlayer(name);
        plugin.virtue().setScore(p, score);
        if (leave) p.disconnect();
    }

    private void run(String... args) {
        drain();
        new VirtueCommand(plugin.virtue(), plugin.scores(), plugin.messages(), plugin::settings, plugin.getServer())
                .execute(source(viewer), args);
    }

    private List<String> drain() {
        List<String> out = new ArrayList<>();
        Component c;
        while ((c = viewer.nextComponentMessage()) != null) {
            out.add(PlainTextComponentSerializer.plainText().serialize(c));
        }
        return out;
    }

    private static CommandSourceStack source(CommandSender sender) {
        return (CommandSourceStack) Proxy.newProxyInstance(
                CommandSourceStack.class.getClassLoader(),
                new Class<?>[] {CommandSourceStack.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "getSender", "getExecutor" -> sender;
                    default -> throw new UnsupportedOperationException(method.getName());
                });
    }
}
