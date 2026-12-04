package com.orthodoxcraft.virtue;

import java.util.List;
import org.jspecify.annotations.Nullable;

/** Virtue math. Plain Java, no Bukkit: platform code calls these and decides how to show the result. */
public final class VirtueRules {

    private VirtueRules() {}

    public static int clamp(VirtueBalance b, int score) {
        return Math.clamp(score, b.min(), b.max());
    }

    /** The first (highest) title whose minimum the score meets. {@code titles} is sorted highest first. */
    public static Title titleFor(List<Title> titles, int score) {
        for (Title t : titles) {
            if (score >= t.min()) return t;
        }
        return titles.getLast();
    }

    public static String title(List<Title> titles, int score) {
        return titleFor(titles, score).name();
    }

    /** The lowest title above the score's, or {@code null} at the top. */
    public static @Nullable Title next(List<Title> titles, int score) {
        Title next = null;
        for (Title t : titles) {
            if (t.min() > score) next = t;
            else break;
        }
        return next;
    }

    public static VirtueSnapshot snapshot(List<Title> titles, int score) {
        return new VirtueSnapshot(score, titleFor(titles, score), next(titles, score));
    }

    /**
     * The score after a deed worth {@code points}. Losses apply in full down to the floor. Gains are halved (rounded
     * up) from {@code halveGainsFrom}, then limited by what's left of today's cap and the ceiling.
     */
    public static DeedOutcome apply(List<Title> titles, VirtueBalance b, int scoreBefore, int gainedToday, int points) {
        int before = clamp(b, scoreBefore);
        int applied;
        DeedOutcome.Limit limit = DeedOutcome.Limit.NONE;
        if (points < 0) {
            applied = Math.max(points, b.min() - before);
            if (applied != points) limit = DeedOutcome.Limit.FLOOR;
        } else {
            int wanted = before >= b.halveGainsFrom() ? (points + 1) / 2 : points;
            int capLeft = Math.max(0, b.dailyGainCap() - gainedToday);
            int roomLeft = b.max() - before;
            applied = Math.min(wanted, Math.min(capLeft, roomLeft));
            if (applied < wanted) limit = capLeft <= roomLeft ? DeedOutcome.Limit.DAILY_CAP : DeedOutcome.Limit.CEILING;
        }
        int after = before + applied;
        return new DeedOutcome(
                before, after, points, applied, snapshot(titles, after), titleFor(titles, before), limit);
    }

    /**
     * How far the score is through its title's band toward the next title, 0 to 1. The lowest band starts at the
     * range's minimum; the top title is always 1.
     */
    public static double progress(List<Title> titles, VirtueBalance b, int score) {
        int s = clamp(b, score);
        Title next = next(titles, s);
        if (next == null) return 1.0;
        int from = Math.max(titleFor(titles, s).min(), b.min());
        int span = next.min() - from;
        if (span <= 0) return 1.0;
        return Math.clamp((double) (s - from) / span, 0.0, 1.0);
    }

    /** Only a negative score has anything to confess. */
    public static boolean canConfess(int score) {
        return score < 0;
    }

    /** The score after confessing: a share of the debt recovered, capped, never above 0. */
    public static int confessed(VirtueBalance b, int score) {
        if (!canConfess(score)) return score;
        int recovered = Math.min(b.confessMax(), Math.ceilDiv(-score * b.confessPercent(), 100));
        return Math.min(0, score + recovered);
    }

    /** Whole seconds until {@code readyAt}, rounded up; 0 once it has passed. */
    public static long secondsLeft(long nowMillis, long readyAtMillis) {
        return nowMillis < readyAtMillis ? (readyAtMillis - nowMillis + 999) / 1000 : 0;
    }
}
