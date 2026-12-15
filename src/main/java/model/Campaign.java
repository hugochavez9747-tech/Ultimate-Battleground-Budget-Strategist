/*
Hugo Chavez
Fall 2026
 */

package model;

import java.util.ArrayList;

public class Campaign {

    private final double budget;
    private final ArrayList<BattlegroundState> states = new ArrayList<>();
    private ArrayList<Allocation> allocations = new ArrayList<>();

    public Campaign(double budget) {
        if (budget <= 0) {
            throw new IllegalArgumentException("Budget must be positive");
        }
        this.budget = budget;
    }

    public double getBudget() {
        return budget;
    }

    public ArrayList<BattlegroundState> getStates() {
        return states;
    }

    public ArrayList<Allocation> getAllocations() {
        return allocations;
    }

    public void addState(BattlegroundState state) {
        if (state != null && !states.contains(state)) {
            states.add(state);
        }
    }

    public void setAllocations(ArrayList<Allocation> allocations) {
        this.allocations = allocations;
    }
}
