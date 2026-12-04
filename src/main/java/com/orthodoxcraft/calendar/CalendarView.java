package com.orthodoxcraft.calendar;

import com.orthodoxcraft.calendar.OrthodoxCalendar.Fast;
import com.orthodoxcraft.calendar.OrthodoxCalendar.Feast;
import com.orthodoxcraft.calendar.OrthodoxCalendar.Period;
import java.util.OptionalInt;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

/** How calendar events reach a player. {@link ChatCalendarView} uses chat, titles and sounds. */
public interface CalendarView {

    /** A great feast began at midnight. {@code raisedCap}: the day's higher virtue cap, if any. */
    void feastBegins(Player p, Feast feast, OptionalInt raisedCap);

    /** Shown shortly after joining. */
    void joinGreeting(Player p, JoinGreeting greeting);

    /**
     * What to tell a joining player.
     *
     * @param paschalSeason show the Paschal greeting
     * @param feast today's feast, null if none
     * @param raisedCap today's higher virtue cap, if a great feast raises it
     * @param fast today's fast, null when there's nothing to announce
     * @param fastReason why it applies; set whenever {@code fast} is
     */
    record JoinGreeting(
            boolean paschalSeason,
            @Nullable Feast feast,
            OptionalInt raisedCap,
            @Nullable Fast fast,
            @Nullable Period fastReason) {}
}
