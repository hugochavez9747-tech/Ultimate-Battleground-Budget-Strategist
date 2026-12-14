/*
 * Author: Hugo Chavez
 * Date: 12/10/2026
 * Course: CIS171 (Java)
 * IDE: IntelliJ IDEA
 * Description: JUnit tests for reading and writing the text files.
 * I have not used unauthorized source code, either modified or unmodified
 * Resources:
 */

package storage;

import model.BattlegroundState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DataFileManagerTest {

    @TempDir
    Path tempDir;

    @Test
    void loadStatesKeepsGoodLinesAndCountsBadOnes() throws IOException {
        Path file = tempDir.resolve("states.txt");
        Files.write(file, List.of("# header", "PA,Pennsylvania,19,-0.6,1.2", "bad,line", "GA,Georgia,16,-1.1,1.0"));
        DataFileManager manager = new DataFileManager();
        ArrayList<BattlegroundState> states = manager.loadStates(file.toString());
        assertEquals(2, states.size());
        assertEquals("PA", states.get(0).getCode());
        assertEquals(1, manager.getSkippedLines());
    }

    @Test
    void savedScenariosAreReadBackAndMissingFileIsEmpty() {
        String path = tempDir.resolve("scenarios.txt").toString();
        DataFileManager manager = new DataFileManager();
        assertTrue(manager.loadScenarios(path).isEmpty());
        assertTrue(manager.saveScenario("Scenario 1 | Margin Weighted", path));
        assertTrue(manager.saveScenario("Scenario 2 | Margin Weighted", path));
        assertEquals(2, manager.loadScenarios(path).size());
        assertEquals("Scenario 2 | Margin Weighted", manager.loadScenarios(path).get(1));
    }
}
