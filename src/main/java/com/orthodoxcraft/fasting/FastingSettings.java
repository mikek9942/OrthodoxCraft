package com.orthodoxcraft.fasting;

import com.orthodoxcraft.core.ConfigReader;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.logging.Logger;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;

/** {@code fasting-foods} in config.yml: which items count as meat, dairy and fish. */
public record FastingSettings(Set<Material> meat, Set<Material> dairy, Set<Material> fish) {

    static final List<Material> DEFAULT_MEAT = List.of(
            Material.BEEF,
            Material.COOKED_BEEF,
            Material.PORKCHOP,
            Material.COOKED_PORKCHOP,
            Material.CHICKEN,
            Material.COOKED_CHICKEN,
            Material.MUTTON,
            Material.COOKED_MUTTON,
            Material.RABBIT,
            Material.COOKED_RABBIT,
            Material.RABBIT_STEW);
    static final List<Material> DEFAULT_DAIRY = List.of(Material.MILK_BUCKET, Material.PUMPKIN_PIE);
    static final List<Material> DEFAULT_FISH = List.of(
            Material.COD,
            Material.COOKED_COD,
            Material.SALMON,
            Material.COOKED_SALMON,
            Material.TROPICAL_FISH,
            Material.PUFFERFISH);

    /** Most restrictive kind first, so an item listed twice counts as the stricter one. */
    public FoodKind foodKind(Material m) {
        if (meat.contains(m)) return FoodKind.MEAT;
        if (dairy.contains(m)) return FoodKind.DAIRY;
        if (fish.contains(m)) return FoodKind.FISH;
        return FoodKind.OTHER;
    }

    public static FastingSettings load(ConfigurationSection c, Logger log) {
        return load(new ConfigReader(c, log));
    }

    public static FastingSettings load(ConfigReader r) {
        return new FastingSettings(
                materials(r, "fasting-foods.meat", DEFAULT_MEAT),
                materials(r, "fasting-foods.dairy", DEFAULT_DAIRY),
                materials(r, "fasting-foods.fish", DEFAULT_FISH));
    }

    private static Set<Material> materials(ConfigReader r, String path, List<Material> def) {
        Set<Material> set = EnumSet.noneOf(Material.class);
        set.addAll(r.list(path, Material::matchMaterial, def));
        return Collections.unmodifiableSet(set);
    }
}
