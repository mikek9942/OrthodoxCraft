package com.orthodoxcraft.virtue;

import java.util.List;

/** Virtue math. Plain Java, no Bukkit: platform code calls these and decides how to show the result. */
public final class VirtueRules {

    /** The score confession resets to. */
    public static final int CONFESSED_SCORE = 0;

    private VirtueRules() {}

    /** Only a negative score has anything to confess. */
    public static boolean canConfess(int score) {
        return score < CONFESSED_SCORE;
    }

    /** The first (highest) title whose minimum the score meets. {@code titles} is sorted highest first. */
    public static String title(List<Title> titles, int score) {
        for (Title t : titles) {
            if (score >= t.min()) return t.name();
        }
        return titles.getLast().name();
    }

    /** The score after a deed worth {@code points}, and the titles either side of it. */
    public static DeedOutcome apply(List<Title> titles, int before, int points) {
        int after = before + points;
        return new DeedOutcome(
                before, after, points, new VirtueSnapshot(after, title(titles, after)), title(titles, before));
    }

    /** Whole seconds until {@code readyAt}, rounded up; 0 once it has passed. */
    public static long secondsLeft(long nowMillis, long readyAtMillis) {
        return nowMillis < readyAtMillis ? (readyAtMillis - nowMillis + 999) / 1000 : 0;
    }
}
