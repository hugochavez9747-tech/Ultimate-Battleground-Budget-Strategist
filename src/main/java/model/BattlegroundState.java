/*
 * Author: Hugo Chavez
 * Date: 12/10/2026
 * Course: CIS171
 * IDE: IntelliJ IDEA
 * Description: Represents one battleground state: its electoral votes, current margin, and cost multiplier.
 * I have not used unauthorized source code, either modified or unmodified
 * Resources:
 */

package model;

import java.util.Objects;

public class BattlegroundState {

    private static final double VOTERS_PER_ELECTORAL_VOTE = 330000;

    private final String code;
    private final String name;
    private final int electoralVotes;
    private final double margin;
    private final double costMultiplier;

    public BattlegroundState(String code, String name, int electoralVotes, double margin, double costMultiplier) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("State code is required");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("State name is required");
        }
        if (electoralVotes <= 0) {
            throw new IllegalArgumentException("Electoral votes must be positive");
        }
        if (costMultiplier <= 0) {
            throw new IllegalArgumentException("Cost multiplier must be positive");
        }
        this.code = code.trim().toUpperCase();
        this.name = name.trim();
        this.electoralVotes = electoralVotes;
        this.margin = margin;
        this.costMultiplier = costMultiplier;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public int getElectoralVotes() {
        return electoralVotes;
    }

    public double getMargin() {
        return margin;
    }

    public double getCostMultiplier() {
        return costMultiplier;
    }

    // estimateTurnout - rough number of voters, scaled from the electoral votes
    // none -> double
    public double estimateTurnout() {
        return electoralVotes * VOTERS_PER_ELECTORAL_VOTE;
    }

    // applyVotes - margin (in points) after adding the projected net votes
    // double -> double
    public double applyVotes(double votes) {
        return margin + votes / estimateTurnout() * 100;
    }

    // isFlipped - true when the campaign trails now but leads after the votes are added
    // double -> boolean
    public boolean isFlipped(double votes) {
        return margin < 0 && applyVotes(votes) > 0;
    }

    // votesNeededToSecure - votes required to reach the secure margin, 0 if already there
    // double -> double
    public double votesNeededToSecure(double secureMargin) {
        double pointsNeeded = secureMargin - margin;
        if (pointsNeeded <= 0) {
            return 0;
        }
        return pointsNeeded / 100 * estimateTurnout();
    }

    @Override
    public String toString() {
        return String.format("%s (%s) - %d electoral votes, margin %+.1f", name, code, electoralVotes, margin);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        BattlegroundState otherState = (BattlegroundState) other;
        return code.equals(otherState.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }
}
