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
    void emptyIsEmpty() {
        assertEquals(List.of(), Leaderboard.top(List.of(), 10));
    }
}
