/*
 * Author: Hugo Chavez
 * Date: 12/10/2026
 * Course: CIS171
 * IDE: IntelliJ IDEA
 * Description: JUnit tests for BattlegroundState.
 * I have not used unauthorized source code, either modified or unmodified
 * Resources:
 */

package model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BattlegroundStateTest {

    private final BattlegroundState pennsylvania =
            new BattlegroundState("pa", "Pennsylvania", 19, -0.6, 1.2);

    @Test
    void constructorCleansCodeAndStoresFields() {
        assertEquals("PA", pennsylvania.getCode());
        assertEquals(19, pennsylvania.getElectoralVotes());
        assertEquals(-0.6, pennsylvania.getMargin(), 0.0001);
    }

    @Test
    void constructorRejectsBadValues() {
        assertThrows(IllegalArgumentException.class, () -> new BattlegroundState(" ", "Name", 5, 0, 1));
        assertThrows(IllegalArgumentException.class, () -> new BattlegroundState("AA", "Name", 0, 0, 1));
        assertThrows(IllegalArgumentException.class, () -> new BattlegroundState("AA", "Name", 5, 0, 0));
    }

    @Test
    void applyVotesMovesMarginByShareOfTurnout() {
        assertEquals(0.4, pennsylvania.applyVotes(62700), 0.0001);
        assertEquals(-0.6, pennsylvania.applyVotes(0), 0.0001);
    }

    @Test
    void isFlippedOnlyWhenTrailingStateStartsLeading() {
        assertTrue(pennsylvania.isFlipped(62700));
        assertFalse(pennsylvania.isFlipped(10000));

        BattlegroundState leading = new BattlegroundState("WI", "Wisconsin", 10, 2.0, 1.0);
        assertFalse(leading.isFlipped(100000));
    }

    @Test
    void votesNeededToSecureIsZeroWhenAlreadySecure() {
        assertEquals(100320, pennsylvania.votesNeededToSecure(1.0), 0.5);
        BattlegroundState safe = new BattlegroundState("WI", "Wisconsin", 10, 3.0, 1.0);
        assertEquals(0, safe.votesNeededToSecure(1.0), 0.0001);
    }

    @Test
    void equalsAndHashCodeUseStateCode() {
        BattlegroundState sameCode = new BattlegroundState("PA", "Other Name", 5, 1.0, 1.0);
        assertEquals(pennsylvania, sameCode);
        assertEquals(pennsylvania.hashCode(), sameCode.hashCode());
        assertNotEquals(pennsylvania, new BattlegroundState("GA", "Georgia", 16, -1.1, 1.0));
    }

    @Test
    void toStringShowsNameAndCode() {
        assertTrue(pennsylvania.toString().contains("Pennsylvania (PA)"));
    }
}
