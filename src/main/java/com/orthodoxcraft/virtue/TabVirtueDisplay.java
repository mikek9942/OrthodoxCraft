package com.orthodoxcraft.virtue;

import static com.orthodoxcraft.core.Messages.arg;

import com.orthodoxcraft.core.Messages;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;

/**
 * Vanilla display: score and title in the tab list footer, title after the name in the tab list (seen by everyone),
 * and the chosen HUD, one {@link HudRenderer} per {@link HudMode}. Clears only what it set, so other plugins' tab
 * names and scoreboards are left alone. Main thread only.
 */
public final class TabVirtueDisplay implements VirtueDisplay {

    private final Messages messages;
    private final Map<HudMode, HudRenderer> huds = new EnumMap<>(HudMode.class);
    private final Set<UUID> tabShown = new HashSet<>();

    public TabVirtueDisplay(Messages messages) {
        this(messages, SidebarHud.ScoreText.PAPER);
    }

    TabVirtueDisplay(Messages messages, SidebarHud.ScoreText sidebarText) {
        this.messages = messages;
        huds.put(HudMode.SIDEBAR, new SidebarHud(messages, sidebarText));
        huds.put(HudMode.BAR, new BossBarHud(messages));
        for (HudMode m : HudMode.values()) {
            if (m != HudMode.OFF && !huds.containsKey(m)) throw new IllegalStateException("no renderer for " + m);
        }
    }

    @Override
    public void show(Player p, VirtueStatus status, HudMode hud) {
        VirtueSnapshot v = status.virtue();
        p.sendPlayerListFooter(
                messages.get("display.footer", arg("title", v.title().name()), arg("score", v.score())));
        p.playerListName(messages.get(
                "display.list-name",
                arg("player", p.getName()),
                arg("title", v.title().name())));
        tabShown.add(p.getUniqueId());
        huds.forEach((mode, r) -> {
            if (mode != hud) r.hide(p);
        });
        HudRenderer active = huds.get(hud);
        if (active != null) active.show(p, status);
    }

    @Override
    public void hideHud(Player p) {
        huds.values().forEach(r -> r.restart(p));
    }

    @Override
    public void clear(Player p) {
        if (tabShown.remove(p.getUniqueId())) {
            p.sendPlayerListFooter(Component.empty());
            p.playerListName(null);
        }
        huds.values().forEach(r -> r.hide(p));
    }
}
