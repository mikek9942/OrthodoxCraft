package com.orthodoxcraft.devotion;

import static com.orthodoxcraft.core.Messages.arg;

import com.orthodoxcraft.core.Durations;
import com.orthodoxcraft.core.Messages;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

/** Chat view of a {@link ConfessResult}, shared by {@code /confess} and the priest NPC. */
public final class ConfessView {

    private ConfessView() {}

    public static void show(Player p, ConfessResult result, Messages msg) {
        switch (result) {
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
