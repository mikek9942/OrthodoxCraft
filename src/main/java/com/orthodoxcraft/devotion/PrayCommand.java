package com.orthodoxcraft.devotion;

import static com.orthodoxcraft.core.Messages.arg;

import com.orthodoxcraft.OrthodoxCraft;
import com.orthodoxcraft.core.Actors;
import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

/** {@code /pray}: chat view of {@link DevotionService#pray}. */
public final class PrayCommand implements BasicCommand {

    private final OrthodoxCraft plugin;

    public PrayCommand(OrthodoxCraft plugin) {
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
        switch (plugin.devotion().pray(p)) {
            case PrayResult.Disabled _ -> msg.send(p, "general.feature-disabled");
            case PrayResult.Wait w -> msg.send(p, "pray.cooldown", arg("seconds", w.seconds()));
            case PrayResult.Prayed _ -> {
                msg.send(p, "pray.prayer");
                p.playSound(p.getLocation(), Sound.BLOCK_BELL_USE, 1f, 0.8f);
            }
        }
    }
}
