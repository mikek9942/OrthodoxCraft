package com.orthodoxcraft.virtue;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class SelfDefenceTest {

    private final UUID a = UUID.randomUUID();
    private final UUID b = UUID.randomUUID();
    private final SelfDefence sd = new SelfDefence();

    @Test
    void killingSomeoneWhoHitYouRecentlyIsDefence() {
        sd.hit(b, a, 1_000);
        assertTrue(sd.isDefence(a, b, 31_000, 30_000));
        assertFalse(sd.isDefence(a, b, 31_001, 30_000));
    }

    @Test
    void theAttackerGetsNoExcuse() {
        sd.hit(a, b, 1_000);
        assertFalse(sd.isDefence(a, b, 2_000, 30_000));
    }

    @Test
    void forgottenOnQuit() {
        sd.hit(b, a, 1_000);
        sd.forget(b);
        assertFalse(sd.isDefence(a, b, 2_000, 30_000));
    }
}
