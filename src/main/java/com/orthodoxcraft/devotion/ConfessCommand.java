package com.orthodoxcraft.devotion;

import static com.orthodoxcraft.core.Messages.arg;

import com.orthodoxcraft.OrthodoxCraft;
import com.orthodoxcraft.core.Actors;
import com.orthodoxcraft.core.Durations;
import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

/** {@code /confess}: chat view of {@link DevotionService#confess}. */
public final class ConfessCommand implements BasicCommand {

    private final OrthodoxCraft plugin;

    public ConfessCommand(OrthodoxCraft plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(CommandSourceStack source, String[] args) {
        var msg = plugin.messages();
        Player p = Actors.player(source);
        if (p == null) {
            msg.send(source.getSender(), "general.players-only");
            return;
        }
        switch (plugin.devotion().confess(p)) {
            case ConfessResult.Disabled _ -> msg.send(p, "general.feature-disabled");
            case ConfessResult.NoLectern _ -> msg.send(p, "confess.no-lectern");
            case ConfessResult.NothingToConfess _ -> msg.send(p, "confess.nothing");
            case ConfessResult.Wait w -> msg.send(p, "confess.cooldown", arg("time", Durations.format(w.seconds())));
            case ConfessResult.Confessed c -> {
                p.playSound(p.getLocation(), Sound.BLOCK_BELL_RESONATE, 1f, 1f);
                msg.send(p, "confess.done", arg("points", c.recovered()), arg("score", c.after()));
            }
        }
    }
}
