/*
 * Author: Hugo Chavez
 * Date: 12/10/2026
 * Course: CIS171 (Java)
 * IDE: IntelliJ IDEA
 * Description: Strategy that gives closer races and larger states more of the budget.
 * I have not used unauthorized source code, either modified or unmodified
 * Resources:
 */

package strategy;

import model.Allocation;
import model.BattlegroundState;
import model.Campaign;
import model.SpendingChannel;

import java.util.ArrayList;

public class MarginWeightedStrategy implements AllocationStrategy {

    // allocate - closer races and bigger states get more money, split evenly across channels
    // Campaign, ArrayList<SpendingChannel> -> ArrayList<Allocation>
    @Override
    public ArrayList<Allocation> allocate(Campaign campaign, ArrayList<SpendingChannel> channels) {
        ArrayList<Allocation> allocations = new ArrayList<>();
        ArrayList<BattlegroundState> states = campaign.getStates();
        if (states.isEmpty() || channels.isEmpty()) {
            return allocations;
        }

        double totalWeight = 0;
        for (BattlegroundState state : states) {
            totalWeight += weightOf(state);
        }

        for (BattlegroundState state : states) {
            double stateDollars = campaign.getBudget() * weightOf(state) / totalWeight;
            double channelDollars = stateDollars / channels.size();
            for (SpendingChannel channel : channels) {
                allocations.add(new Allocation(state, channel, channelDollars));
            }
        }
        return allocations;
    }

    @Override
    public String getName() {
        return "Margin Weighted";
    }

    // weightOf - electoral votes divided by how far the race is from tied
    // BattlegroundState -> double
    private double weightOf(BattlegroundState state) {
        return state.getElectoralVotes() / (1 + Math.abs(state.getMargin()));
    }
}
