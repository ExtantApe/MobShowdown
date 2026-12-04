package com.extantape.mobbitmoshpit.model;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RulesTest {
    private static Rules.Ask ok() {
        return new Rules.Ask(false, true, true, true, true, true, true, false, true, true, false);
    }

    private static Rules.Ask with(int field, boolean value) {
        boolean[] f = {false, true, true, true, true, true, true, false, true, true, false};
        f[field] = value;
        return new Rules.Ask(f[0], f[1], f[2], f[3], f[4], f[5], f[6], f[7], f[8], f[9], f[10]);
    }

    @Test
    void aChallengeWithEverythingInPlaceGoesThrough() {
        assertTrue(Rules.isAttempt(ok()));
        assertNull(Rules.refusal(ok()));
    }

    @Test
    void crouchClickingWithoutAMobbitOutOrAtYourselfIsNothing() {
        assertFalse(Rules.isAttempt(with(3, false)));
        assertFalse(Rules.isAttempt(with(0, true)));
    }

    @Test
    void everyMissingConditionIsANo() {
        // challenger may challenge, target may be challenged, Mobbits on, Posse ready, reach both ways
        for (int field : new int[]{1, 2, 4, 5, 6, 8, 9}) assertNotNull(Rules.refusal(with(field, false)), "field " + field);
        // either busy, cooling down
        for (int field : new int[]{7, 10}) assertNotNull(Rules.refusal(with(field, true)), "field " + field);
    }

    @Test
    void withoutPosseChallengesStayOffAndSaySo() {
        assertEquals("Showdowns are off on this server right now.", Rules.refusal(with(5, false)));
    }

    @Test
    void someonePosseKeepsApartGetsTheSameAnswerAsAnyRefusalAboutThem() {
        // The message never says why, so a refusal doesn't reveal another player's chat settings.
        assertEquals(Rules.refusal(with(6, false)), Rules.refusal(with(2, false)));
    }

    @Test
    void theStrongestFightersArePickedWhenTimeRunsOut() {
        record C(String n, int level, boolean fights) {}
        List<C> all = List.of(new C("a", 3, true), new C("allay", 90, false), new C("b", 40, true), new C("c", 12, true));
        assertEquals(List.of("b", "c"), Rules.best(all, C::fights, C::level, 2).stream().map(C::n).toList());
        assertEquals(3, Rules.best(all, C::fights, C::level, 5).size());
        assertTrue(Rules.best(List.<C>of(), C::fights, C::level, 5).isEmpty());
    }

    @Test
    void aPairGetsTheSameDesignWhoeverChallengesAndItRotates() {
        UUID a = UUID.randomUUID(), b = UUID.randomUUID();
        assertEquals(-1, Rules.design(0, a, b, 100));
        for (long day = 0; day < 30; day++) {
            int d = Rules.design(7, a, b, day);
            assertTrue(d >= 0 && d < 7);
            assertEquals(d, Rules.design(7, b, a, day));
        }
        assertEquals(Rules.design(7, a, b, 300), Rules.design(7, a, b, 301), "kept for three days at a time");
        boolean changes = false;
        for (long day = 0; day < 300 && !changes; day += 3) changes = Rules.design(7, a, b, day) != Rules.design(7, a, b, day + 3);
        assertTrue(changes, "it rotates");
    }
}
