/*
 * Author: Hugo Chavez
 * Date: 12/10/2026
 * Course: CIS171
 * IDE: IntelliJ IDEA
 * Description: Abstract parent for the ways a campaign can spend money; subclasses define their own vote projection.
 * I have not used unauthorized source code, either modified or unmodified
 * Resources:
 */

package model;

import java.util.Objects;

public abstract class SpendingChannel {

    private final String name;
    private final double costPerUnit;
    private final double votesPerUnit;

    public SpendingChannel(String name, double costPerUnit, double votesPerUnit) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Channel name is required");
        }
        if (costPerUnit <= 0) {
            throw new IllegalArgumentException("Cost per unit must be positive");
        }
        if (votesPerUnit < 0) {
            throw new IllegalArgumentException("Votes per unit cannot be negative");
        }
        this.name = name.trim();
        this.costPerUnit = costPerUnit;
        this.votesPerUnit = votesPerUnit;
    }

    public String getName() {
        return name;
    }

    public double getCostPerUnit() {
        return costPerUnit;
    }

    public double getVotesPerUnit() {
        return votesPerUnit;
    }

    // projectedVotes - net votes this channel is expected to produce for the dollars spent
    // double -> double
    public abstract double projectedVotes(double dollars);

    // unitsFor - how many units of this channel the dollars buy, never negative
    // double -> double
    protected double unitsFor(double dollars) {
        return Math.max(0, dollars) / costPerUnit;
    }

    @Override
    public String toString() {
        return String.format("%s ($%,.0f per unit, %,.0f votes per unit)", name, costPerUnit, votesPerUnit);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        SpendingChannel otherChannel = (SpendingChannel) other;
        return name.equals(otherChannel.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), name);
    }
}
