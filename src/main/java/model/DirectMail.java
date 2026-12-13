/*
 * Author: Hugo Chavez
 * Date: 12/10/2026
 * Course: CIS171 (Java)
 * IDE: IntelliJ IDEA
 * Description: Direct mail channel with steady, linear returns reduced by a delivery rate.
 * I have not used unauthorized source code, either modified or unmodified
 * Resources:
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
