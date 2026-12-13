/*
 * Author: Hugo Chavez
 * Date: 12/10/2026
 * Course: CIS171
 * IDE: IntelliJ IDEA
 * Description: JUnit tests for the business logic methods.
 * I have not used unauthorized source code, either modified or unmodified
 * Resources:
 */

package logic;

import model.Allocation;
import model.BattlegroundState;
import model.Campaign;
import model.DirectMail;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class BattlegroundLogicTest {

    private BattlegroundState closeRace;
    private BattlegroundState leadingState;
    private Campaign campaign;

    @BeforeEach
    void setUp() {
        closeRace = new BattlegroundState("NV", "Nevada", 10, -0.2, 1.0);
        leadingState = new BattlegroundState("WI", "Wisconsin", 5, 1.0, 1.0);
        campaign = new Campaign(2_000_000);
        campaign.addState(closeRace);
        campaign.addState(leadingState);
        ArrayList<Allocation> allocations = new ArrayList<>();
        allocations.add(new Allocation(closeRace, new DirectMail("Direct Mail", 40000, 800), 2_000_000));
        campaign.setAllocations(allocations);
    }

    @Test
    void cleanStateCodeTrimsAndUppercases() {
        assertEquals("PA", BattlegroundLogic.cleanStateCode("  pa "));
        assertEquals("PA", BattlegroundLogic.cleanStateCode("p a"));
        assertEquals("", BattlegroundLogic.cleanStateCode(null));
    }

    @Test
    void splitStateCodesRemovesDuplicatesAndBlanks() {
        ArrayList<String> codes = BattlegroundLogic.splitStateCodes("pa, ga  mi,PA,,");
        assertEquals(3, codes.size());
        assertEquals("PA", codes.get(0));
        assertEquals("GA", codes.get(1));
        assertEquals("MI", codes.get(2));
        assertTrue(BattlegroundLogic.splitStateCodes("   ").isEmpty());
    }

    @Test
    void findStateReturnsMatchOrNull() {
        assertSame(closeRace, BattlegroundLogic.findState(" nv", campaign.getStates()));
        assertNull(BattlegroundLogic.findState("ZZ", campaign.getStates()));
    }

    @Test
    void isValidBudgetChecksRange() {
        assertTrue(BattlegroundLogic.isValidBudget(5_000_000));
        assertTrue(BattlegroundLogic.isValidBudget(BattlegroundLogic.MIN_BUDGET));
        assertFalse(BattlegroundLogic.isValidBudget(0));
        assertFalse(BattlegroundLogic.isValidBudget(-50));
        assertFalse(BattlegroundLogic.isValidBudget(2_000_000_000.0));
        assertFalse(BattlegroundLogic.isValidBudget(Double.NaN));
    }

    @Test
    void totalsAddUpAcrossAllocations() {
        assertEquals(2_000_000, BattlegroundLogic.getTotalSpent(campaign), 0.01);
        assertEquals(36000, BattlegroundLogic.getTotalVotes(campaign), 0.01);
        assertEquals(2_000_000, BattlegroundLogic.getStateSpent(campaign, closeRace), 0.01);
        assertEquals(0, BattlegroundLogic.getStateSpent(campaign, leadingState), 0.01);
        assertEquals(36000, BattlegroundLogic.getStateVotes(campaign, closeRace), 0.01);
    }

    @Test
    void newMarginAndFlipsReflectProjectedVotes() {
        assertEquals(0.8909, BattlegroundLogic.getNewMargin(campaign, closeRace), 0.001);
        assertEquals(1.0, BattlegroundLogic.getNewMargin(campaign, leadingState), 0.001);
        assertEquals(1, BattlegroundLogic.countFlippedStates(campaign));
        assertEquals(15, BattlegroundLogic.getProjectedElectoralVotes(campaign));
    }

    @Test
    void calculateEfficiencyIsVotesPerThousandDollars() {
        assertEquals(18.0, BattlegroundLogic.calculateEfficiency(36000, 2_000_000), 0.0001);
        assertEquals(0, BattlegroundLogic.calculateEfficiency(100, 0), 0.0001);
    }

    @Test
    void calculateRatingUsesEfficiencyAndFlips() {
        assertEquals("Strong", BattlegroundLogic.calculateRating(16, 2));
        assertEquals("Moderate", BattlegroundLogic.calculateRating(16, 1));
        assertEquals("Moderate", BattlegroundLogic.calculateRating(10, 0));
        assertEquals("Weak", BattlegroundLogic.calculateRating(9.9, 0));
        assertEquals("Moderate", BattlegroundLogic.calculateRating(20, 1));
    }

    @Test
    void buildScenarioSummaryCleansNameAndIncludesResults() {
        String summary = BattlegroundLogic.buildScenarioSummary("Test|Run", "Margin Weighted", campaign);
        assertTrue(summary.startsWith("Test/Run | Margin Weighted"));
        assertTrue(summary.contains("EV 15"));
        assertTrue(summary.contains("Rating Moderate"));
    }
}
