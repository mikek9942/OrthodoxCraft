package com.orthodoxcraft.devotion;

import com.orthodoxcraft.core.Actors;
import com.orthodoxcraft.core.Messages;
import com.orthodoxcraft.core.Sounds;
import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.entity.Player;

/** {@code /confess}: chat view of {@link DevotionService#confess}. */
public final class ConfessCommand implements BasicCommand {

    private final DevotionService devotion;
    private final Messages messages;
    private final Sounds sounds;

    public ConfessCommand(DevotionService devotion, Messages messages, Sounds sounds) {
        this.devotion = devotion;
        this.messages = messages;
        this.sounds = sounds;
    }

    @Override
    public void execute(CommandSourceStack source, String[] args) {
        Player p = Actors.player(source);
        if (p == null) {
            messages.send(source.getSender(), "general.players-only");
            return;
        }
        ConfessView.show(p, devotion.confess(p), messages, sounds);
    }
}
