package com.orthodoxcraft.calendar;

import static com.orthodoxcraft.core.Messages.arg;

import com.orthodoxcraft.calendar.OrthodoxCalendar.Feast;
import com.orthodoxcraft.core.Cue;
import com.orthodoxcraft.core.Messages;
import com.orthodoxcraft.core.Sounds;
import java.util.OptionalInt;
import net.kyori.adventure.title.Title;
import org.bukkit.entity.Player;

/** Calendar events as chat lines, a title and a bell. */
public final class ChatCalendarView implements CalendarView {

    private final Messages msg;
    private final Sounds sounds;

    public ChatCalendarView(Messages msg, Sounds sounds) {
        this.msg = msg;
        this.sounds = sounds;
    }

    @Override
    public void feastBegins(Player p, Feast feast, OptionalInt raisedCap) {
        msg.send(p, "feast-events.begins", arg("feast", msg.get("feast." + feast.key())));
        cap(p, raisedCap);
        sounds.play(p, Cue.FEAST_BEGINS);
    }

    @Override
    public void joinGreeting(Player p, JoinGreeting g) {
        if (g.paschalSeason()) {
            p.showTitle(Title.title(msg.get("join.paschal-title"), msg.get("join.paschal-subtitle")));
        }
        if (g.feast() != null) {
            msg.send(p, "join.feast", arg("feast", msg.get("feast." + g.feast().key())));
            cap(p, g.raisedCap());
        }
        if (g.fast() != null && g.fastReason() != null) {
            msg.send(
                    p,
                    "join.fast",
                    arg("reason", msg.get("period." + g.fastReason().key())),
                    arg("rule", msg.get("fast." + g.fast().key())));
        }
    }

    private void cap(Player p, OptionalInt raisedCap) {
        raisedCap.ifPresent(cap -> msg.send(p, "feast-events.cap", arg("cap", cap)));
    }
}
