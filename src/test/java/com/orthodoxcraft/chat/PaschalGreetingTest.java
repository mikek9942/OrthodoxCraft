package com.orthodoxcraft.chat;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PaschalGreetingTest {

    private final UUID alice = UUID.randomUUID();
    private final UUID bob = UUID.randomUUID();
    private final PaschalGreeting g = new PaschalGreeting(60_000);

    @ParameterizedTest
    @ValueSource(strings = {"Christ is Risen!", "christ is risen", "Χριστὸς ἀνέστη!", "ХРИСТОС ВОСКРЕСЕ"})
    void recognisesGreetings(String text) {
        assertTrue(PaschalGreeting.isGreeting(text));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Truly He is Risen!", "indeed he is risen", "Ἀληθῶς ἀνέστη!", "Воистину воскресе!"})
    void recognisesReplies(String text) {
        assertTrue(PaschalGreeting.isReply(text));
    }

    @Test
    void replyWithinWindowIsRewardedOnce() {
        g.greet(alice, 0);
        assertTrue(g.reply(bob, 30_000));
        assertFalse(g.reply(bob, 31_000));
    }

    @Test
    void cannotAnswerOwnGreeting() {
        g.greet(alice, 0);
        assertFalse(g.reply(alice, 1_000));
    }

    @Test
    void lateReplyIsNotRewarded() {
        g.greet(alice, 0);
        assertFalse(g.reply(bob, 60_001));
    }

    @Test
    void noGreetingNoReward() {
        assertFalse(g.reply(bob, 0));
    }

    @Test
    void newGreetingResetsWhoAnswered() {
        g.greet(alice, 0);
        assertTrue(g.reply(bob, 1_000));
        g.greet(alice, 2_000);
        assertTrue(g.reply(bob, 3_000));
    }
}
