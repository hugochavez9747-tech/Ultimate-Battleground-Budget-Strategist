/*
Hugo Chavez
Fall 2026
 */

package model;

public class DirectMail extends SpendingChannel {

    private static final double DELIVERY_RATE = 0.9;

    public DirectMail(String name, double costPerUnit, double votesPerUnit) {
        super(name, costPerUnit, votesPerUnit);
    }

    // projectedVotes - mail scales in a straight line, minus pieces that never arrive
    // double -> double
    @Override
    public double projectedVotes(double dollars) {
        return unitsFor(dollars) * getVotesPerUnit() * DELIVERY_RATE;
    }
}
