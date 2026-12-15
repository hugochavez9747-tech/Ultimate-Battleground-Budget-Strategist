/*
Hugo Chavez
Fall 2026
 */

package model;

public class Allocation {

    private final BattlegroundState state;
    private final SpendingChannel channel;
    private final double dollars;

    public Allocation(BattlegroundState state, SpendingChannel channel, double dollars) {
        if (state == null || channel == null) {
            throw new IllegalArgumentException("State and channel are required");
        }
        if (dollars < 0) {
            throw new IllegalArgumentException("Dollars cannot be negative");
        }
        this.state = state;
        this.channel = channel;
        this.dollars = dollars;
    }

    public BattlegroundState getState() {
        return state;
    }

    public SpendingChannel getChannel() {
        return channel;
    }

    public double getDollars() {
        return dollars;
    }

    // getProjectedVotes - votes from this spending, after the state's cost multiplier
    // none -> double
    public double getProjectedVotes() {
        return channel.projectedVotes(dollars / state.getCostMultiplier());
    }

    @Override
    public String toString() {
        return String.format("%s / %s: $%,.0f", state.getCode(), channel.getName(), dollars);
    }
}
