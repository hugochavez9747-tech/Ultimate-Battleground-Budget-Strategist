/*
 * Author: Hugo Chavez
 * Date: 12/10/2026
 * Course: CIS171
 * IDE: IntelliJ IDEA
 * Description: Paid TV and digital media channel with diminishing returns as spending grows.
 * I have not used unauthorized source code, either modified or unmodified
 * Resources:
 */

package model;

public class MediaAdBuy extends SpendingChannel {

    private static final double SATURATION_UNITS = 50;

    public MediaAdBuy(String name, double costPerUnit, double votesPerUnit) {
        super(name, costPerUnit, votesPerUnit);
    }

    // projectedVotes - paid media has diminishing returns as more units are bought
    // double -> double
    @Override
    public double projectedVotes(double dollars) {
        double units = unitsFor(dollars);
        return units * getVotesPerUnit() / (1 + units / SATURATION_UNITS);
    }
}
