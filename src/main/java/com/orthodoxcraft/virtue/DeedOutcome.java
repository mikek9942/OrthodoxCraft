package com.orthodoxcraft.virtue;

/**
 * What a deed did to a score. {@code requested} is the deed's configured points, {@code points} what actually
 * applied after halving and limits; {@code limit} says which limit cut it short.
 */
public record DeedOutcome(
        int before, int after, int requested, int points, VirtueSnapshot now, Title previousTitle, Limit limit) {

    public enum Limit {
        NONE,
        DAILY_CAP,
        CEILING,
        FLOOR
    }

    public boolean titleChanged() {
        return !previousTitle.name().equals(now.title().name());
    }
}
