package com.orthodoxcraft.virtue;

import com.orthodoxcraft.core.Messages;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;

/** Vanilla view: action bar for points, chat for a new title. */
public final class ChatVirtueView implements VirtueView {

    private final Messages messages;

    public ChatVirtueView(Messages messages) {
        this.messages = messages;
    }

    @Override
    public void deedApplied(Player p, DeedOutcome outcome, Component reason) {
        if (outcome.points() != 0) {
            p.sendActionBar(messages.get(
                    outcome.points() > 0 ? "virtue.gain" : "virtue.loss",
                    Messages.arg("points", Math.abs(outcome.points())),
                    Messages.arg("reason", reason)));
        } else if (outcome.limit() == DeedOutcome.Limit.DAILY_CAP) {
            p.sendActionBar(messages.get("virtue.daily-cap", Messages.arg("reason", reason)));
        }
        if (outcome.titleChanged()) {
            messages.send(
                    p,
                    "virtue.new-title",
                    Messages.arg("title", outcome.now().title().name()));
        }
    }
}
