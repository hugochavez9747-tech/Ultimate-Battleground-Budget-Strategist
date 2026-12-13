/*
 * Author: Hugo Chavez
 * Date: 12/10/2026
 * Course: CIS171 (Java)
 * IDE: IntelliJ IDEA
 * Description: Business logic for validation, totals, efficiency, ratings, and scenario summaries.
* I have not used unauthorized source code, either modified or unmodified
 * Resources:
 */

package logic;

import model.Allocation;
import model.BattlegroundState;
import model.Campaign;

import java.util.ArrayList;

public class BattlegroundLogic {

    public static final double MIN_BUDGET = 1000;
    public static final double MAX_BUDGET = 1_000_000_000;

    private BattlegroundLogic() {
    }

    // cleanStateCode - trims, removes spaces, and uppercases a typed state code
    // String -> String
    public static String cleanStateCode(String rawCode) {
        if (rawCode == null) {
            return "";
        }
        return rawCode.replaceAll("\\s+", "").toUpperCase();
    }

    // splitStateCodes - turns "pa, ga mi" into a list of unique cleaned codes
    // String -> ArrayList<String>
    public static ArrayList<String> splitStateCodes(String input) {
        ArrayList<String> codes = new ArrayList<>();
        if (input == null) {
            return codes;
        }
        for (String piece : input.split("[,\\s]+")) {
            String code = cleanStateCode(piece);
            if (!code.isEmpty() && !codes.contains(code)) {
                codes.add(code);
            }
        }
        return codes;
    }

    // findState - looks up a state by code, or null when there is no match
    // String, ArrayList<BattlegroundState> -> BattlegroundState
    public static BattlegroundState findState(String code, ArrayList<BattlegroundState> states) {
        String cleanCode = cleanStateCode(code);
        for (BattlegroundState state : states) {
            if (state.getCode().equals(cleanCode)) {
                return state;
            }
        }
        return null;
    }

    // isValidBudget - checks the budget is inside the allowed range
    // double -> boolean
    public static boolean isValidBudget(double budget) {
        return budget >= MIN_BUDGET && budget <= MAX_BUDGET;
    }

    // getTotalSpent - sum of all dollars allocated in the campaign
    // Campaign -> double
    public static double getTotalSpent(Campaign campaign) {
        double total = 0;
        for (Allocation allocation : campaign.getAllocations()) {
            total += allocation.getDollars();
        }
        return total;
    }

    // getTotalVotes - sum of projected votes across every allocation
    // Campaign -> double
    public static double getTotalVotes(Campaign campaign) {
        double total = 0;
        for (Allocation allocation : campaign.getAllocations()) {
            total += allocation.getProjectedVotes();
        }
        return total;
    }

    // getStateSpent - dollars allocated to one state
    // Campaign, BattlegroundState -> double
    public static double getStateSpent(Campaign campaign, BattlegroundState state) {
        double total = 0;
        for (Allocation allocation : campaign.getAllocations()) {
            if (allocation.getState().equals(state)) {
                total += allocation.getDollars();
            }
        }
        return total;
    }

    // getStateVotes - projected votes gained in one state
    // Campaign, BattlegroundState -> double
    public static double getStateVotes(Campaign campaign, BattlegroundState state) {
        double total = 0;
        for (Allocation allocation : campaign.getAllocations()) {
            if (allocation.getState().equals(state)) {
                total += allocation.getProjectedVotes();
            }
        }
        return total;
    }

    // getNewMargin - a state's margin after its projected votes are applied
    // Campaign, BattlegroundState -> double
    public static double getNewMargin(Campaign campaign, BattlegroundState state) {
        return state.applyVotes(getStateVotes(campaign, state));
    }

    // countFlippedStates - how many trailing states end up leading
    // Campaign -> int
    public static int countFlippedStates(Campaign campaign) {
        int flipped = 0;
        for (BattlegroundState state : campaign.getStates()) {
            if (state.isFlipped(getStateVotes(campaign, state))) {
                flipped++;
            }
        }
        return flipped;
    }

    // getProjectedElectoralVotes - electoral votes from states the campaign leads after spending
    // Campaign -> int
    public static int getProjectedElectoralVotes(Campaign campaign) {
        int electoralVotes = 0;
        for (BattlegroundState state : campaign.getStates()) {
            if (getNewMargin(campaign, state) > 0) {
                electoralVotes += state.getElectoralVotes();
            }
        }
        return electoralVotes;
    }

    // calculateEfficiency - projected votes per $1,000 spent, 0 when nothing was spent
    // double, double -> double
    public static double calculateEfficiency(double votes, double dollars) {
        if (dollars <= 0) {
            return 0;
        }
        return votes / (dollars / 1000);
    }

    // calculateRating - overall grade based on efficiency and flipped states
    // double, int -> String
    public static String calculateRating(double efficiency, int flippedStates) {
        if (flippedStates >= 2 && efficiency >= 15) {
            return "Strong";
        } else if (flippedStates >= 1 || efficiency >= 10) {
            return "Moderate";
        }
        return "Weak";
    }

    // buildScenarioSummary - one formatted line describing a finished scenario
    // String, String, Campaign -> String
    public static String buildScenarioSummary(String scenarioName, String strategyName, Campaign campaign) {
        double spent = getTotalSpent(campaign);
        double votes = getTotalVotes(campaign);
        double efficiency = calculateEfficiency(votes, spent);
        String rating = calculateRating(efficiency, countFlippedStates(campaign));
        String safeName = scenarioName.trim().replace("|", "/");
        return String.format("%s | %s | Budget $%,.0f | Votes %,.0f | Efficiency %.1f per $1k | EV %d | Rating %s",
                safeName, strategyName, campaign.getBudget(), votes, efficiency,
                getProjectedElectoralVotes(campaign), rating);
    }
}
