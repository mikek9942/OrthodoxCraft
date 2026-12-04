package com.orthodoxcraft.virtue;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;

/** Ranking for {@code /virtue top}. Pure. */
public final class Leaderboard {

    private static final Comparator<IndexEntry> ORDER = Comparator.comparingInt(IndexEntry::score)
            .reversed()
            .thenComparing(IndexEntry::name, String.CASE_INSENSITIVE_ORDER);

    private Leaderboard() {}

    /** The {@code n} highest scores, ties broken by name. */
    public static List<IndexEntry> top(Collection<IndexEntry> entries, int n) {
        return entries.stream().sorted(ORDER).limit(Math.max(0, n)).toList();
    }
}
