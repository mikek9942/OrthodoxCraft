package com.orthodoxcraft.virtue;

/** What a deed did to a score. */
public record DeedOutcome(int before, int after, int points, VirtueSnapshot now, String previousTitle) {

    public boolean titleChanged() {
        return !previousTitle.equals(now.title());
    }
}
