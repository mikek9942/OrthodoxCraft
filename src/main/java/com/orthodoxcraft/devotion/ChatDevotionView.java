package com.orthodoxcraft.devotion;

import static com.orthodoxcraft.core.Messages.arg;

import com.orthodoxcraft.core.Cue;
import com.orthodoxcraft.core.Durations;
import com.orthodoxcraft.core.Messages;
import com.orthodoxcraft.core.Sounds;
import org.bukkit.entity.Player;

/** Chat and sound: the message first, then its cue. */
public final class ChatDevotionView implements DevotionView {

    private final Messages msg;
    private final Sounds sounds;

    public ChatDevotionView(Messages msg, Sounds sounds) {
        this.msg = msg;
        this.sounds = sounds;
    }

    @Override
    public void prayed(Player p, PrayResult result) {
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

    @Override
    public void confessed(Player p, ConfessResult result) {
        switch (result) {
            case ConfessResult.Disabled _ -> msg.send(p, "general.feature-disabled");
            case ConfessResult.NoLectern _ -> msg.send(p, "confess.no-lectern");
            case ConfessResult.NothingToConfess _ -> msg.send(p, "confess.nothing");
            case ConfessResult.Wait w -> msg.send(p, "confess.cooldown", arg("time", Durations.format(w.seconds())));
            case ConfessResult.Confessed c -> {
                msg.send(p, "confess.done", arg("points", c.recovered()), arg("score", c.after()));
                sounds.play(p, Cue.CONFESS);
            }
        }
    }
}
