/*
 * Author: Hugo Chavez
 * Date: 12/10/2026
 * Course: CIS171 (Java)
 * IDE: IntelliJ IDEA
 * Description: Campaign rally channel where only fully funded events count toward votes.
 * I have not used unauthorized source code, either modified or unmodified
 * Resources:
 */

package model;

public class CampaignRally extends SpendingChannel {

    private static final double ENTHUSIASM_BONUS = 1.25;

    public CampaignRally(String name, double costPerUnit, double votesPerUnit) {
        super(name, costPerUnit, votesPerUnit);
    }

    // projectedVotes - only fully funded rallies count, each with an enthusiasm bonus
    // double -> double
    @Override
    public double projectedVotes(double dollars) {
        double fullRallies = Math.floor(unitsFor(dollars));
        return fullRallies * getVotesPerUnit() * ENTHUSIASM_BONUS;
    }
}
