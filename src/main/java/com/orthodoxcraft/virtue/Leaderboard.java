package com.orthodoxcraft.virtue;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

/** Ranking for {@code /virtue top}. Pure. */
public final class Leaderboard {

    private static final Comparator<IndexEntry> ORDER = Comparator.comparingInt(IndexEntry::score)
            .reversed()
            .thenComparing(IndexEntry::name, String.CASE_INSENSITIVE_ORDER);

    /** An entry and its place; tied scores share a place (1, 1, 3). */
    public record Ranked(int rank, IndexEntry entry) {}

    private Leaderboard() {}

    /** The {@code n} highest nonzero scores, ties broken by name. A score of 0 is where everyone starts. */
    public static List<IndexEntry> top(Collection<IndexEntry> entries, int n) {
        return entries.stream()
                .filter(e -> e.score() != 0)
                .sorted(ORDER)
                .limit(Math.max(0, n))
                .toList();
    }

    /** Competition ranking of an already sorted list: tied scores share a rank, and the next rank skips. */
    public static List<Ranked> ranked(List<IndexEntry> sorted) {
        List<Ranked> out = new ArrayList<>(sorted.size());
        for (int i = 0; i < sorted.size(); i++) {
            IndexEntry e = sorted.get(i);
            int rank = i > 0 && sorted.get(i - 1).score() == e.score()
                    ? out.get(i - 1).rank()
                    : i + 1;
            out.add(new Ranked(rank, e));
        }
        return out;
    }
}
