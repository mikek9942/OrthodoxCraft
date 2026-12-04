package com.orthodoxcraft.devotion;

import com.orthodoxcraft.Settings;
import com.orthodoxcraft.core.Cooldown;
import com.orthodoxcraft.core.Cooldowns;
import com.orthodoxcraft.core.Feature;
import com.orthodoxcraft.virtue.Deed;
import com.orthodoxcraft.virtue.VirtueRules;
import com.orthodoxcraft.virtue.VirtueService;
import java.util.function.Supplier;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

/**
 * Prayer and confession as actions. Commands call these today; an NPC click or a dialog button calls the same
 * methods and shows the result its own way. Main thread only.
 */
public final class DevotionService {

    /** What {@code /pray} gives, for {@code prayer.regen-seconds}; the wiki shows it. */
    public static final PotionEffectType PRAYER_EFFECT = PotionEffectType.REGENERATION;

    /** 0 is level I. */
    public static final int PRAYER_AMPLIFIER = 0;

    private final Supplier<Settings> settings;
    private final VirtueService virtue;
    private final Cooldowns cooldowns;
    private final Priests priests;

    public DevotionService(Supplier<Settings> settings, VirtueService virtue, Cooldowns cooldowns, Priests priests) {
        this.settings = settings;
        this.virtue = virtue;
        this.cooldowns = cooldowns;
        this.priests = priests;
    }

    /** Virtue and a short heal, rate-limited. */
    public PrayResult pray(Player p) {
        Settings s = settings.get();
        if (!s.enabled(Feature.PRAYER)) return new PrayResult.Disabled();
        long wait = cooldowns.tryStart(p, Cooldown.PRAY);
        if (wait > 0) return new PrayResult.Wait(wait);
        int regen = s.devotion().regenTicks();
        if (regen > 0) p.addPotionEffect(new PotionEffect(PRAYER_EFFECT, regen, PRAYER_AMPLIFIER));
        virtue.deed(p, Deed.PRAY);
        return new PrayResult.Prayed();
    }

    /** Near a lectern or a priest, recovers part of a negative score. */
    public ConfessResult confess(Player p) {
        Settings s = settings.get();
        if (!s.enabled(Feature.CONFESSION)) return new ConfessResult.Disabled();
        int r = s.devotion().confessRadius();
        boolean place = nearLectern(p.getLocation().getBlock(), r)
                || priests.nearest(p.getLocation(), r).isPresent();
        if (!place) return new ConfessResult.NoLectern();
        return recover(p, s);
    }

    /** Talking to a priest: the same rules, without the place check. */
    public ConfessResult confessToPriest(Player p) {
        Settings s = settings.get();
        if (!s.enabled(Feature.CONFESSION)) return new ConfessResult.Disabled();
        return recover(p, s);
    }

    private ConfessResult recover(Player p, Settings s) {
        int score = virtue.score(p);
        if (!VirtueRules.canConfess(score)) return new ConfessResult.NothingToConfess();
        long wait = cooldowns.tryStart(p, Cooldown.CONFESS);
        if (wait > 0) return new ConfessResult.Wait(wait);
        int after = VirtueRules.confessed(s.virtue().balance(), score);
        virtue.setScore(p, after);
        return new ConfessResult.Confessed(score, after);
    }

    static boolean nearLectern(Block center, int r) {
        for (int x = -r; x <= r; x++) {
            for (int y = -r; y <= r; y++) {
                for (int z = -r; z <= r; z++) {
                    if (center.getRelative(x, y, z).getType() == Material.LECTERN) return true;
                }
            }
        }
        return false;
    }
}
