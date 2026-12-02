package com.orthodoxcraft.devotion;

import static com.orthodoxcraft.core.Messages.arg;

import com.orthodoxcraft.OrthodoxCraft;
import com.orthodoxcraft.core.Actors;
import com.orthodoxcraft.core.Feature;
import com.orthodoxcraft.virtue.Cooldown;
import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

/** {@code /confess}: near a lectern, resets a negative score to 0. */
public final class ConfessCommand implements BasicCommand {

    private final OrthodoxCraft plugin;

    public ConfessCommand(OrthodoxCraft plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(CommandSourceStack source, String[] args) {
        var msg = plugin.messages();
        if (!plugin.settings().enabled(Feature.CONFESSION)) {
            msg.send(source.getSender(), "general.feature-disabled");
            return;
        }
        Player p = Actors.player(source);
        if (p == null) {
            msg.send(source.getSender(), "general.players-only");
            return;
        }
        if (!nearLectern(p.getLocation().getBlock(), plugin.settings().lecternRadius())) {
            msg.send(p, "confess.no-lectern");
            return;
        }
        int score = plugin.virtue().score(p);
        if (score >= 0) {
            msg.send(p, "confess.nothing");
            return;
        }
        long wait = plugin.virtue().tryCooldown(p, Cooldown.CONFESS);
        if (wait > 0) {
            msg.send(p, "confess.cooldown", arg("minutes", wait / 60 + 1));
            return;
        }
        plugin.virtue().setScore(p, 0);
        p.playSound(p.getLocation(), Sound.BLOCK_BELL_RESONATE, 1f, 1f);
        msg.send(p, "confess.done", arg("score", score));
    }

    static boolean nearLectern(Block center, int r) {
        for (int x = -r; x <= r; x++) {
            for (int y = -r; y <= r; y++) {
                for (int z = -r; z <= r; z++) {
                    if (center.getRelative(x, y, z).getType() == Material.LECTERN) return true;
                }
            }
        }
        return false;
    }
}
