package com.orthodoxcraft.virtue;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.orthodoxcraft.OrthodoxCraft;
import com.orthodoxcraft.TestSources;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;

/** Non-admins asking for {@code /virtue set} hear "no", not the admin usage. */
class VirtueSetPermissionTest {

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void permissionIsCheckedBeforeArguments() {
        var server = MockBukkit.mock();
        var plugin = MockBukkit.load(OrthodoxCraft.class);
        var player = server.addPlayer();
        server.getScheduler().performTicks(40); // join greeting
        while (player.nextComponentMessage() != null) {}
        new VirtueCommand(plugin.virtue(), plugin.scores(), plugin.messages(), plugin::settings, plugin.getServer())
                .execute(TestSources.of(player), new String[] {"set"});
        assertEquals(
                "Only the bishop may do that.",
                PlainTextComponentSerializer.plainText().serialize(player.nextComponentMessage()));
    }
}
