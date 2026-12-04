package com.orthodoxcraft.virtue;

import com.orthodoxcraft.core.Messages;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.Player;

/** Vanilla view: action bar for points, chat for a new title. */
public final class ChatVirtueView implements VirtueView {

    private final Messages messages;

    public ChatVirtueView(Messages messages) {
        this.messages = messages;
    }

    @Override
    public void deedApplied(Player p, DeedOutcome outcome, Reason reason) {
        Component why = text(reason);
        if (outcome.points() != 0) {
            p.sendActionBar(messages.get(
                    outcome.points() > 0 ? "virtue.gain" : "virtue.loss",
                    Messages.arg("points", Math.abs(outcome.points())),
                    Messages.arg("reason", why)));
        } else if (outcome.limit() == DeedOutcome.Limit.DAILY_CAP) {
            p.sendActionBar(messages.get("virtue.daily-cap", Messages.arg("reason", why)));
        }
        if (outcome.titleChanged()) titleChanged(p, outcome.now());
    }

    @Override
    public void titleChanged(Player p, VirtueSnapshot now) {
        messages.send(p, "virtue.new-title", Messages.arg("title", now.title().name()));
    }

    private Component text(Reason reason) {
        TagResolver[] args = reason.args().stream()
                .map(a -> switch (a) {
                    case Reason.Text t -> Messages.arg(t.name(), t.value());
                    case Reason.Message m -> Messages.arg(m.name(), messages.get(m.key()));
                })
                .toArray(TagResolver[]::new);
        return messages.get("reasons." + reason.deed().key(), args);
    }
}
