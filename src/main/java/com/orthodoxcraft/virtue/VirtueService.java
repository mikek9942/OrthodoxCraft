package com.orthodoxcraft.virtue;

import com.orthodoxcraft.core.Messages;
import com.orthodoxcraft.core.Settings;
import java.time.Clock;
import java.util.function.Supplier;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.Player;

/** Scores, titles and cooldowns. Main thread only. */
public final class VirtueService {

    private final Supplier<Settings> settings;
    private final VirtueStore store;
    private final Messages messages;
    private final Clock clock;

    public VirtueService(Supplier<Settings> settings, VirtueStore store, Messages messages, Clock clock) {
        this.settings = settings;
        this.store = store;
        this.messages = messages;
        this.clock = clock;
    }

    public int score(Player p) {
        return store.score(p);
    }

    public void setScore(Player p, int score) {
        store.setScore(p, score);
    }

    public String title(int score) {
        return settings.get().title(score);
    }

    /**
     * Applies a deed's configured points and tells the player. {@code reasonArgs} fill placeholders in
     * {@code reasons.<deed>}.
     */
    public void deed(Player p, Deed deed, TagResolver... reasonArgs) {
        int delta = settings.get().points(deed);
        if (delta == 0) return;
        int before = store.score(p);
        int after = before + delta;
        store.setScore(p, after);

        Component reason = messages.get("reasons." + deed.key(), reasonArgs);
        p.sendActionBar(messages.get(
                delta > 0 ? "virtue.gain" : "virtue.loss",
                Messages.arg("points", Math.abs(delta)),
                Messages.arg("reason", reason)));
        String newTitle = title(after);
        if (!title(before).equals(newTitle)) {
            messages.send(p, "virtue.new-title", Messages.arg("title", newTitle));
        }
    }

    /** Starts the cooldown and returns 0 if it has expired; otherwise returns the whole seconds left. */
    public long tryCooldown(Player p, Cooldown c) {
        long now = clock.millis();
        long readyAt = store.readyAt(p, c);
        if (now < readyAt) return (readyAt - now + 999) / 1000;
        store.setReadyAt(p, c, now + settings.get().cooldown(c).toMillis());
        return 0;
    }
}
