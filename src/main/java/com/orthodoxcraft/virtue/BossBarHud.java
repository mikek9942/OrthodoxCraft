package com.orthodoxcraft.virtue;

import static com.orthodoxcraft.core.Messages.arg;

import com.orthodoxcraft.core.Messages;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;

/** Title and score in a boss bar that fills toward the next title. */
final class BossBarHud implements HudRenderer {

    private final Messages messages;
    private final Map<UUID, BossBar> bars = new HashMap<>();

    BossBarHud(Messages messages) {
        this.messages = messages;
    }

    @Override
    public void show(Player p, VirtueStatus status) {
        VirtueSnapshot v = status.virtue();
        Component name = messages.get("display.bar", arg("title", v.title().name()), arg("score", v.score()));
        float progress = (float) status.progress();
        BossBar.Color color = color(v.title());
        BossBar bar = bars.get(p.getUniqueId());
        if (bar == null) {
            bar = BossBar.bossBar(name, progress, color, BossBar.Overlay.PROGRESS);
            bars.put(p.getUniqueId(), bar);
            p.showBossBar(bar);
        } else {
            bar.name(name).progress(progress).color(color);
        }
    }

    @Override
    public void hide(Player p) {
        BossBar bar = bars.remove(p.getUniqueId());
        if (bar != null) p.hideBossBar(bar);
    }

    /** Green if the title's hearts and luck add up to a blessing, red for a burden, white otherwise. */
    static BossBar.Color color(Title t) {
        int net = t.hearts() + t.luck();
        if (net > 0) return BossBar.Color.GREEN;
        if (net < 0) return BossBar.Color.RED;
        return BossBar.Color.WHITE;
    }
}
