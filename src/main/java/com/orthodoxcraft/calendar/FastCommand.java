package com.orthodoxcraft.calendar;

import static com.orthodoxcraft.core.Messages.arg;

import com.orthodoxcraft.OrthodoxCraft;
import com.orthodoxcraft.calendar.OrthodoxCalendar.Day;
import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.time.LocalDate;

/** {@code /fast}: today's rule, feast and this year's Pascha. */
public final class FastCommand implements BasicCommand {

    private final OrthodoxCraft plugin;

    public FastCommand(OrthodoxCraft plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(CommandSourceStack source, String[] args) {
        var msg = plugin.messages();
        var s = source.getSender();
        LocalDate date = plugin.calendar().today();
        Day day = plugin.calendar().of(date);

        if (day.period() == null) msg.send(s, "fast-command.date", arg("date", date));
        else {
            msg.send(
                    s,
                    "fast-command.date-reason",
                    arg("date", date),
                    arg("reason", msg.get("period." + day.period().key())));
        }
        msg.send(
                s, "fast-command.rule", arg("rule", msg.get("fast." + day.fast().key())));
        if (day.feast() != null)
            msg.send(
                    s,
                    "fast-command.feast",
                    arg("feast", msg.get("feast." + day.feast().key())));
        msg.send(s, "fast-command.pascha", arg("date", OrthodoxCalendar.pascha(date.getYear())));
    }
}
