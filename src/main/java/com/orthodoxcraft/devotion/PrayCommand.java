package com.orthodoxcraft.devotion;

import static com.orthodoxcraft.core.Messages.arg;

import com.orthodoxcraft.OrthodoxCraft;
import com.orthodoxcraft.core.Actors;
import com.orthodoxcraft.core.Feature;
import com.orthodoxcraft.virtue.Cooldown;
import com.orthodoxcraft.virtue.Deed;
import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

/** {@code /pray}: virtue and a short heal, rate-limited. */
public final class PrayCommand implements BasicCommand {

    private static final int REGEN_TICKS = 20 * 10;

    private final OrthodoxCraft plugin;

    public PrayCommand(OrthodoxCraft plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(CommandSourceStack source, String[] args) {
        var msg = plugin.messages();
        if (!plugin.settings().enabled(Feature.PRAYER)) {
            msg.send(source.getSender(), "general.feature-disabled");
            return;
        }
        Player p = Actors.player(source);
        if (p == null) {
            msg.send(source.getSender(), "general.players-only");
            return;
        }
        long wait = plugin.virtue().tryCooldown(p, Cooldown.PRAY);
        if (wait > 0) {
            msg.send(p, "pray.cooldown", arg("seconds", wait));
            return;
        }
        msg.send(p, "pray.prayer");
        p.playSound(p.getLocation(), Sound.BLOCK_BELL_USE, 1f, 0.8f);
        p.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, REGEN_TICKS, 0));
        plugin.virtue().deed(p, Deed.PRAY);
    }
}
