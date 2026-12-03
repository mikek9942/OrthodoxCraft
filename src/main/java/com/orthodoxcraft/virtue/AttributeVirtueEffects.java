package com.orthodoxcraft.virtue;

import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

/**
 * Vanilla attribute modifiers: max health and luck. Transient, so they're never saved to the player file; the plugin
 * re-applies them on join.
 */
public final class AttributeVirtueEffects implements VirtueEffects {

    private final NamespacedKey healthKey;
    private final NamespacedKey luckKey;

    public AttributeVirtueEffects(Plugin plugin) {
        healthKey = new NamespacedKey(plugin, "virtue-health");
        luckKey = new NamespacedKey(plugin, "virtue-luck");
    }

    @Override
    public void apply(Player p, Title title) {
        remove(p);
        set(p, Attribute.MAX_HEALTH, healthKey, title.hearts() * 2.0);
        set(p, Attribute.LUCK, luckKey, title.luck());
        clampHealth(p);
    }

    @Override
    public void clear(Player p) {
        remove(p);
        clampHealth(p);
    }

    private void remove(Player p) {
        AttributeInstance health = p.getAttribute(Attribute.MAX_HEALTH);
        if (health != null) health.removeModifier(healthKey);
        AttributeInstance luck = p.getAttribute(Attribute.LUCK);
        if (luck != null) luck.removeModifier(luckKey);
    }

    private static void clampHealth(Player p) {
        AttributeInstance max = p.getAttribute(Attribute.MAX_HEALTH);
        if (max != null && p.getHealth() > max.getValue()) p.setHealth(max.getValue());
    }

    private static void set(Player p, Attribute attribute, NamespacedKey key, double amount) {
        if (amount == 0) return;
        AttributeInstance a = p.getAttribute(attribute);
        if (a != null)
            a.addTransientModifier(new AttributeModifier(key, amount, AttributeModifier.Operation.ADD_NUMBER));
    }
}
