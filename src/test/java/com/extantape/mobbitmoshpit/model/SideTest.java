package com.extantape.mobbitmoshpit.model;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SideTest {
    private static FighterSpec f(String name, double hp) {
        return new FighterSpec(UUID.randomUUID(), "fox", "FOX", name, 10, hp, 2, 1, 2.5, 1000);
    }

    @Test
    void theNextMobbitJumpsInFullyHealedAndRunningOutLoses() {
        Side s = new Side(UUID.randomUUID(), List.of(f("a", 5), f("b", 8)));
        assertEquals("a", s.current().name());
        assertFalse(s.hit(3));
        assertEquals(2, s.health());
        assertTrue(s.hit(3), "tuckered out");
        assertEquals(0, s.health());
        assertTrue(s.next());
        assertEquals("b", s.current().name());
        assertEquals(8, s.health());
        assertEquals(1, s.left());
        assertTrue(s.hit(100));
        assertFalse(s.next());
        assertTrue(s.lost());
        assertNull(s.current());
        assertFalse(s.hit(1), "no hits after losing");
    }

    @Test
    void zeroOrNegativeDamageDoesNothing() {
        Side s = new Side(UUID.randomUUID(), List.of(f("a", 5)));
        assertFalse(s.hit(0));
        assertFalse(s.hit(-4));
        assertEquals(5, s.health());
    }

    @Test
    void aSideNeedsAMobbit() {
        assertThrows(IllegalArgumentException.class, () -> new Side(UUID.randomUUID(), List.of()));
    }

    @Test
    void theSkeletonShootsFromRangeAndTheCreeperBlastsSlowly() {
        assertTrue(FighterSpec.reachFor("skeleton") > 6);
        assertTrue(FighterSpec.reachFor("fox") < 3);
        assertTrue(FighterSpec.cooldownFor("creeper") > FighterSpec.cooldownFor("fox"));
    }
}
