package com.orthodoxcraft.devotion;

import com.orthodoxcraft.core.Actors;
import com.orthodoxcraft.core.Messages;
import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.entity.Player;

/** {@code /pray}: {@link DevotionService#pray}, shown through the {@link DevotionView}. */
public final class PrayCommand implements BasicCommand {

    private final DevotionService devotion;
    private final DevotionView view;
    private final Messages messages;

    /** {@code messages}: only for telling the console it can't pray. */
    public PrayCommand(DevotionService devotion, DevotionView view, Messages messages) {
        this.devotion = devotion;
        this.view = view;
        this.messages = messages;
    }

    @Override
    public void execute(CommandSourceStack source, String[] args) {
        Player p = Actors.player(source);
        if (p == null) {
            messages.send(source.getSender(), "general.players-only");
            return;
        }
        view.prayed(p, devotion.pray(p));
    }
}
