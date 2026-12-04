package com.orthodoxcraft.virtue;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class LeaderboardTest {

    private static IndexEntry e(String name, int score) {
        return new IndexEntry(UUID.nameUUIDFromBytes(name.getBytes()), name, score);
    }

    private static List<String> names(List<IndexEntry> entries) {
        return entries.stream().map(IndexEntry::name).toList();
    }

    @Test
    void highestFirstTiesByName() {
        var all = List.of(e("carol", 10), e("alice", 40), e("Bob", 10), e("dave", -50));
        assertEquals(List.of("alice", "Bob", "carol", "dave"), names(Leaderboard.top(all, 10)));
    }

    @Test
    void limitsToN() {
        var all = List.of(e("a", 1), e("b", 2), e("c", 3));
        assertEquals(List.of("c", "b"), names(Leaderboard.top(all, 2)));
        assertEquals(List.of(), Leaderboard.top(all, 0));
    }

    @Test
    void zeroIsLeftOut() {
        var all = List.of(e("a", 0), e("b", 5), e("c", -5));
        assertEquals(List.of("b", "c"), names(Leaderboard.top(all, 10)));
    }

    @Test
    void tiesShareARank() {
        var top = Leaderboard.top(List.of(e("a", 9), e("b", 9), e("c", 5), e("d", 3), e("e", 3)), 10);
        assertEquals(
                List.of(1, 1, 3, 4, 4),
                Leaderboard.ranked(top).stream().map(Leaderboard.Ranked::rank).toList());
    }

    @Test
    void emptyIsEmpty() {
        assertEquals(List.of(), Leaderboard.top(List.of(), 10));
    }
}
