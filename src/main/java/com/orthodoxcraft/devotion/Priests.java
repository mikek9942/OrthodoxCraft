package com.orthodoxcraft.devotion;

import java.util.Comparator;
import java.util.Optional;
import net.kyori.adventure.text.Component;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Mannequin;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

/** Priest NPCs: vanilla mannequins in black, tagged in their persistent data. Main thread only. */
public final class Priests {

    private final NamespacedKey key;

    public Priests(Plugin plugin) {
        key = new NamespacedKey(plugin, "priest");
    }

    public boolean isPriest(Entity e) {
        return e instanceof Mannequin && e.getPersistentDataContainer().has(key, PersistentDataType.BYTE);
    }

    /** Places a priest at {@code at}, turned around to face whoever stood there. */
    public Mannequin spawn(Location at, Component name, Component description) {
        Location loc = at.clone();
        loc.setYaw(loc.getYaw() + 180);
        loc.setPitch(0);
        return loc.getWorld().spawn(loc, Mannequin.class, m -> {
            m.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
            m.customName(name);
            m.setCustomNameVisible(true);
            m.setDescription(description);
            m.setInvulnerable(true);
            m.setImmovable(true);
            m.setCollidable(false);
            m.setSilent(true);
            m.setPersistent(true);
            dress(m.getEquipment());
        });
    }

    /** The nearest priest within {@code radius} blocks, if any. */
    public Optional<Entity> nearest(Location at, double radius) {
        return at.getWorld().getNearbyEntities(at, radius, radius, radius, this::isPriest).stream()
                .min(Comparator.comparingDouble(e -> e.getLocation().distanceSquared(at)));
    }

    private static void dress(EntityEquipment eq) {
        eq.setItem(EquipmentSlot.CHEST, black(Material.LEATHER_CHESTPLATE));
        eq.setItem(EquipmentSlot.LEGS, black(Material.LEATHER_LEGGINGS));
        eq.setItem(EquipmentSlot.FEET, black(Material.LEATHER_BOOTS));
    }

    private static ItemStack black(Material m) {
        ItemStack item = new ItemStack(m);
        item.editMeta(LeatherArmorMeta.class, meta -> meta.setColor(Color.BLACK));
        return item;
    }
}
