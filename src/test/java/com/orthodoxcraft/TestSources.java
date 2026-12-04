package com.orthodoxcraft;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.lang.reflect.Proxy;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;

/** Command sources for calling {@code BasicCommand}s directly in tests. */
public final class TestSources {

    private TestSources() {}

    /** {@code sender} both sends and executes the command. */
    public static CommandSourceStack of(CommandSender sender) {
        return (CommandSourceStack) Proxy.newProxyInstance(
                CommandSourceStack.class.getClassLoader(),
                new Class<?>[] {CommandSourceStack.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "getSender" -> sender;
                    case "getExecutor" -> sender instanceof Entity ? sender : null;
                    default -> throw new UnsupportedOperationException(method.getName());
                });
    }
}
