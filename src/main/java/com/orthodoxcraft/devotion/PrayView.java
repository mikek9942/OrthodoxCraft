package com.orthodoxcraft.devotion;

import static com.orthodoxcraft.core.Messages.arg;

import com.orthodoxcraft.core.Cue;
import com.orthodoxcraft.core.Durations;
import com.orthodoxcraft.core.Messages;
import com.orthodoxcraft.core.Sounds;
import org.bukkit.entity.Player;

/** Chat view of a {@link PrayResult}. */
public final class PrayView {

    private PrayView() {}

    public static void show(Player p, PrayResult result, Messages msg, Sounds sounds) {
        switch (result) {
            case PrayResult.Disabled _ -> msg.send(p, "general.feature-disabled");
            // <seconds> still filled for messages.yml files written before <time>.
            case PrayResult.Wait w ->
                msg.send(p, "pray.cooldown", arg("time", Durations.format(w.seconds())), arg("seconds", w.seconds()));
            case PrayResult.Prayed _ -> {
                msg.send(p, "pray.prayer");
                sounds.play(p, Cue.PRAY);
            }
        }
    }
}
