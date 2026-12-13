/*
 * Author: Hugo Chavez
 * Date: 12/10/2026
 * Course: CIS171
 * IDE: IntelliJ IDEA
 * Description: JUnit tests for the spending channel classes and their polymorphic behavior.
 * I have not used unauthorized source code, either modified or unmodified
 * Resources:
 */

package model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class SpendingChannelTest {

    private final MediaAdBuy media = new MediaAdBuy("TV & Digital Media", 100000, 1800);
    private final DirectMail mail = new DirectMail("Direct Mail", 40000, 800);
    private final CampaignRally rally = new CampaignRally("Campaign Rally", 150000, 2200);

    @Test
    void mediaHasDiminishingReturns() {
        assertEquals(25714.2857, media.projectedVotes(2_000_000), 0.01);
        double firstMillion = media.projectedVotes(1_000_000);
        double secondMillion = media.projectedVotes(2_000_000) - firstMillion;
        assertTrue(secondMillion < firstMillion);
    }

    @Test
    void mailScalesInAStraightLineWithDeliveryLoss() {
        assertEquals(36000, mail.projectedVotes(2_000_000), 0.01);
        assertEquals(mail.projectedVotes(1_000_000) * 2, mail.projectedVotes(2_000_000), 0.01);
    }

    @Test
    void rallyOnlyCountsFullyFundedEvents() {
        assertEquals(35750, rally.projectedVotes(2_000_000), 0.01);
        assertEquals(0, rally.projectedVotes(100_000), 0.0001);
    }

    @Test
    void noVotesFromZeroOrNegativeDollars() {
        ArrayList<SpendingChannel> channels = new ArrayList<>();
        channels.add(media);
        channels.add(mail);
        channels.add(rally);
        for (SpendingChannel channel : channels) {
            assertEquals(0, channel.projectedVotes(0), 0.0001);
            assertEquals(0, channel.projectedVotes(-500), 0.0001);
        }
    }

    @Test
    void parentReferencesUseEachSubclassFormula() {
        ArrayList<SpendingChannel> channels = new ArrayList<>();
        channels.add(media);
        channels.add(mail);
        channels.add(rally);
        double first = channels.get(0).projectedVotes(2_000_000);
        double second = channels.get(1).projectedVotes(2_000_000);
        double third = channels.get(2).projectedVotes(2_000_000);
        assertNotEquals(first, second, 0.01);
        assertNotEquals(second, third, 0.01);
    }

    @Test
    void constructorRejectsBadValues() {
        assertThrows(IllegalArgumentException.class, () -> new DirectMail("Mail", 0, 800));
        assertThrows(IllegalArgumentException.class, () -> new DirectMail("", 40000, 800));
        assertThrows(IllegalArgumentException.class, () -> new DirectMail("Mail", 40000, -1));
    }

    @Test
    void equalsComparesTypeAndName() {
        assertEquals(mail, new DirectMail("Direct Mail", 1, 1));
        assertNotEquals(mail, new MediaAdBuy("Direct Mail", 1, 1));
        assertEquals(mail.hashCode(), new DirectMail("Direct Mail", 1, 1).hashCode());
        assertTrue(mail.toString().contains("Direct Mail"));
    }
}
