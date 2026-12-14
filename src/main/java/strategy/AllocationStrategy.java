/*
 * Author: Hugo Chavez
 * Date: 12/10/2026
 * Course: CIS171 (Java)
 * IDE: IntelliJ IDEA
 * Description: Interface for the different ways a budget can be split across states and channels.
 * I have not used unauthorized source code, either modified or unmodified
 * Resources:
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
