/*
 * Author: Hugo Chavez
 * Date: 12/14/2026
 * Course: CIS171 (Java)
 * Operating System: Mac
 * IDE: IntelliJ IDEA
 * Description: Driver class: console menu, validated user input, and the formatted scenario report.
 * I have not used unauthorized source code, either modified or unmodified
 * Resources: AI assistance with Claude, Full chat attached with submission
 * APA Citation:
 * Anthropic. (2026). Claude (December 14, 2026) [Large language model].
 *     https://claude.ai/
 */

package driver;

import logic.BattlegroundLogic;
import model.*;
import storage.DataFileManager;
import strategy.*;

import java.util.ArrayList;
import java.util.Scanner;

public class BattlegroundApp {

    private static final String STATES_FILE = "data/states.txt";
    private static final String CHANNELS_FILE = "data/channels.txt";
    private static final String SCENARIOS_FILE = "data/scenarios.txt";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        DataFileManager files = new DataFileManager();
        ArrayList<BattlegroundState> states = files.loadStates(STATES_FILE);
        ArrayList<SpendingChannel> channels = files.loadChannels(CHANNELS_FILE);
        if (files.getSkippedLines() > 0) {
            System.out.println(files.getSkippedLines() + " invalid data line(s) were skipped.");
        }
        if (states.isEmpty() || channels.isEmpty()) {
            System.out.println("Could not load state and channel data from the data folder.");
            return;
        }

        System.out.println("=== Ultimate Battleground Budget Strategist ===");
        int choice = 0;
        while (choice != 3) {
            choice = readMenuChoice(scanner);
            if (choice == 1) {
                runScenario(scanner, files, states, channels);
            } else if (choice == 2) {
                showSavedScenarios(files);
            }
        }
        System.out.println("Goodbye.");
    }

    // readMenuChoice - shows the menu and repeats until 1, 2, or 3 is entered
    // Scanner -> int
    private static int readMenuChoice(Scanner scanner) {
        while (true) {
            System.out.print("\n1. Run a new scenario\n2. View saved scenarios\n3. Exit\nChoose an option: ");
            try {
                int choice = Integer.parseInt(scanner.nextLine().trim());
                if (choice >= 1 && choice <= 3) {
                    return choice;
                }
                System.out.println("Please choose 1, 2, or 3.");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }

    // readBudget - asks for a budget until a number in the allowed range is entered
    // Scanner -> double
    private static double readBudget(Scanner scanner) {
        while (true) {
            System.out.print("Total budget in dollars: ");
            try {
                double budget = Double.parseDouble(scanner.nextLine().trim().replace(",", "").replace("$", ""));
                if (BattlegroundLogic.isValidBudget(budget)) {
                    return budget;
                }
                System.out.printf("Budget must be between %,.0f and %,.0f.%n",
                        BattlegroundLogic.MIN_BUDGET, BattlegroundLogic.MAX_BUDGET);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number such as 5000000.");
            }
        }
    }

    // readStates - asks for state codes (or ALL) until every code matches a loaded state
    // Scanner, ArrayList<BattlegroundState> -> ArrayList<BattlegroundState>
    private static ArrayList<BattlegroundState> readStates(Scanner scanner, ArrayList<BattlegroundState> states) {
        for (BattlegroundState state : states) {
            System.out.println("  " + state);
        }
        while (true) {
            System.out.print("State codes separated by commas or spaces, or ALL: ");
            ArrayList<String> codes = BattlegroundLogic.splitStateCodes(scanner.nextLine());
            if (codes.contains("ALL")) {
                return new ArrayList<>(states);
            }
            ArrayList<BattlegroundState> selected = new ArrayList<>();
            for (String code : codes) {
                BattlegroundState match = BattlegroundLogic.findState(code, states);
                if (match == null) {
                    System.out.println("Unknown state code: " + code);
                    selected.clear();
                    break;
                }
                selected.add(match);
            }
            if (!selected.isEmpty()) {
                return selected;
            }
        }
    }

    // runScenario - collects the inputs, allocates the budget, prints the report, and saves a summary
    // Scanner, DataFileManager, ArrayList<BattlegroundState>, ArrayList<SpendingChannel> -> void
    private static void runScenario(Scanner scanner, DataFileManager files,
                                    ArrayList<BattlegroundState> states, ArrayList<SpendingChannel> channels) {
        Campaign campaign = new Campaign(readBudget(scanner));
        for (BattlegroundState state : readStates(scanner, states)) {
            campaign.addState(state);
        }
        AllocationStrategy strategy = new MarginWeightedStrategy();
        campaign.setAllocations(strategy.allocate(campaign, channels));
        printReport(campaign);

        String name = "Scenario " + (files.loadScenarios(SCENARIOS_FILE).size() + 1);
        String summary = BattlegroundLogic.buildScenarioSummary(name, strategy.getName(), campaign);
        System.out.println(files.saveScenario(summary, SCENARIOS_FILE) ? "Saved: " + summary : "Could not save the scenario.");
    }

    // showSavedScenarios - prints every saved summary line
    // DataFileManager -> void
    private static void showSavedScenarios(DataFileManager files) {
        ArrayList<String> summaries = files.loadScenarios(SCENARIOS_FILE);
        if (summaries.isEmpty()) {
            System.out.println("No saved scenarios yet.");
        }
        for (String summary : summaries) {
            System.out.println(summary);
        }
    }

    // printReport - per-state table followed by totals, efficiency, and rating
    // Campaign -> void
    private static void printReport(Campaign campaign) {
        System.out.printf("%n%-6s %14s %12s %11s %8s%n", "State", "Spent", "Votes", "New Margin", "Flipped");
        for (BattlegroundState state : campaign.getStates()) {
            double votes = BattlegroundLogic.getStateVotes(campaign, state);
            System.out.printf("%-6s $%,13.0f %,12.0f %+11.1f %8s%n", state.getCode(),
                    BattlegroundLogic.getStateSpent(campaign, state), votes,
                    BattlegroundLogic.getNewMargin(campaign, state), state.isFlipped(votes) ? "YES" : "no");
        }
        double votes = BattlegroundLogic.getTotalVotes(campaign);
        double efficiency = BattlegroundLogic.calculateEfficiency(votes, BattlegroundLogic.getTotalSpent(campaign));
        int flipped = BattlegroundLogic.countFlippedStates(campaign);
        System.out.printf("%nProjected votes: %,.0f | Efficiency: %.1f per $1,000%n", votes, efficiency);
        System.out.printf("Flipped states: %d | Projected electoral votes: %d | Rating: %s%n", flipped,
                BattlegroundLogic.getProjectedElectoralVotes(campaign),
                BattlegroundLogic.calculateRating(efficiency, flipped));
    }
}
