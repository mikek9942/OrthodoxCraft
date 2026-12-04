package com.orthodoxcraft.devotion;

import com.orthodoxcraft.OrthodoxCraft;
import com.orthodoxcraft.core.Actors;
import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.entity.Player;

/** {@code /confess}: chat view of {@link DevotionService#confess}. */
public final class ConfessCommand implements BasicCommand {

    private final OrthodoxCraft plugin;

    public ConfessCommand(OrthodoxCraft plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(CommandSourceStack source, String[] args) {
        Player p = Actors.player(source);
        if (p == null) {
            plugin.messages().send(source.getSender(), "general.players-only");
            return;
        }
        ConfessView.show(p, plugin.devotion().confess(p), plugin.messages());
    }
}
