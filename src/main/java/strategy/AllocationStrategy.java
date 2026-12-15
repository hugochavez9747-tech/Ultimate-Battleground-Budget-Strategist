/*
Hugo Chavez
Fall 2026
 */

package strategy;

import model.Allocation;
import model.Campaign;
import model.SpendingChannel;

import java.util.ArrayList;

public interface AllocationStrategy {

    // allocate - splits the campaign budget across its states and the spending channels
    // Campaign, ArrayList<SpendingChannel> -> ArrayList<Allocation>
    ArrayList<Allocation> allocate(Campaign campaign, ArrayList<SpendingChannel> channels);

    // getName - display name of the strategy
    // none -> String
    String getName();
}
