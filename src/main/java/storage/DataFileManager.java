/*
 * Author: Hugo Chavez
 * Date: 12/10/2026
 * Course: CIS171 (Java)
 * IDE: IntelliJ IDEA
 * Description: Reads states and channels from text files and saves and loads scenario summaries.
 * I have not used unauthorized source code, either modified or unmodified
 * Resources:
 */

package storage;

import model.*;

import java.io.*;
import java.util.ArrayList;

public class DataFileManager {

    private int skippedLines = 0;

    public int getSkippedLines() {
        return skippedLines;
    }

    // loadStates - reads states from "code,name,electoralVotes,margin,costMultiplier" lines
    // String -> ArrayList<BattlegroundState>
    public ArrayList<BattlegroundState> loadStates(String path) {
        ArrayList<BattlegroundState> states = new ArrayList<>();
        for (String line : readLines(path)) {
            String[] p = line.split(",");
            try {
                states.add(new BattlegroundState(p[0], p[1], Integer.parseInt(p[2].trim()),
                        Double.parseDouble(p[3].trim()), Double.parseDouble(p[4].trim())));
            } catch (ArrayIndexOutOfBoundsException | IllegalArgumentException e) {
                skippedLines++;
            }
        }
        return states;
    }

    // loadChannels - reads channels from "type,name,costPerUnit,votesPerUnit" lines
    // String -> ArrayList<SpendingChannel>
    public ArrayList<SpendingChannel> loadChannels(String path) {
        ArrayList<SpendingChannel> channels = new ArrayList<>();
        for (String line : readLines(path)) {
            String[] p = line.split(",");
            try {
                double cost = Double.parseDouble(p[2].trim());
                double votes = Double.parseDouble(p[3].trim());
                channels.add(switch (p[0].trim().toUpperCase()) {
                    case "MEDIA" -> new MediaAdBuy(p[1], cost, votes);
                    case "MAIL" -> new DirectMail(p[1], cost, votes);
                    case "RALLY" -> new CampaignRally(p[1], cost, votes);
                    default -> throw new IllegalArgumentException("Unknown channel type");
                });
            } catch (ArrayIndexOutOfBoundsException | IllegalArgumentException e) {
                skippedLines++;
            }
        }
        return channels;
    }

    // saveScenario - appends a summary line to the scenarios file, true if it worked
    // String, String -> boolean
    public boolean saveScenario(String summary, String path) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(path, true))) {
            writer.println(summary);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    // loadScenarios - reads the saved summary lines, empty if none have been saved
    // String -> ArrayList<String>
    public ArrayList<String> loadScenarios(String path) {
        return readLines(path);
    }

    // readLines - reads a file, skipping blank and # lines, and returns an empty list if it cannot be read
    // String -> ArrayList<String>
    private ArrayList<String> readLines(String path) {
        ArrayList<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.isBlank() && !line.startsWith("#")) {
                    lines.add(line.trim());
                }
            }
        } catch (IOException e) {
            return new ArrayList<>();
        }
        return lines;
    }
}
