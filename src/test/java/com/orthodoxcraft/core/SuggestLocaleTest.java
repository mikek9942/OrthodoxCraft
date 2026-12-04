package com.orthodoxcraft.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.orthodoxcraft.OrthodoxCraft;
import com.orthodoxcraft.virtue.VirtueCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.Locale;
import org.bukkit.command.CommandSender;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

/** Tab completion must not depend on the server's locale (Turkish lower-cases I to a dotless i). */
class SuggestLocaleTest {

    private OrthodoxCraft plugin;
    private PlayerMock player;
    private Locale before;

    @BeforeEach
    void setUp() {
        var server = MockBukkit.mock();
        plugin = MockBukkit.load(OrthodoxCraft.class);
        player = server.addPlayer();
        before = Locale.getDefault();
        Locale.setDefault(Locale.forLanguageTag("tr"));
    }

    @AfterEach
    void tearDown() {
        Locale.setDefault(before);
        MockBukkit.unmock();
    }

    @Test
    void adminSuggestionsIgnoreTheLocale() {
        var admin = new AdminCommand(plugin.messages(), () -> {}, () -> "1", () -> 1);
        assertEquals(List.of("version"), List.copyOf(admin.suggest(source(player), new String[] {"VERSI"})));
    }

    @Test
    void capitalisedOptionsMatchALowerCasePrefix() {
        var admin = new AdminCommand(plugin.messages(), () -> {}, () -> "1", () -> 1)
                .register("kick", new AdminSubcommand() {
                    @Override
                    public void execute(CommandSourceStack source, String[] args) {}

                    @Override
                    public List<String> suggest(String[] args) {
                        return List.of("Ivan", "Irene", "bob");
                    }
                });
        assertEquals(List.of("Ivan", "Irene"), List.copyOf(admin.suggest(source(player), new String[] {"kick", "i"})));
        assertEquals(List.of("Ivan"), List.copyOf(admin.suggest(source(player), new String[] {"kick", "IV"})));
    }

    @Test
    void virtueSuggestionsIgnoreTheLocale() {
        var virtue = new VirtueCommand(
                plugin.virtue(), plugin.scores(), plugin.messages(), plugin::settings, plugin.getServer());
        assertEquals(List.of("hud"), List.copyOf(virtue.suggest(source(player), new String[] {"HU"})));
        assertEquals(List.of("sidebar"), List.copyOf(virtue.suggest(source(player), new String[] {"hud", "SI"})));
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
