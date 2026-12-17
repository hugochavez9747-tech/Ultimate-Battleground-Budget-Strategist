# Ultimate Battleground Budget Strategist

A Java console application that simulates how a presidential campaign could split a limited budget across battleground states and spending channels. The user enters a budget and picks states, and the program allocates the money, projects the votes each channel would produce, and reports efficiency, flipped states, projected electoral votes, and an overall rating.

Final project for Java, Fall 2026. Author: Hugo Chavez.

## Features

- Loads battleground state data and spending channel data from text files
- Splits a budget across states using a margin-weighted strategy (closer races and larger states get more)
- Projects votes with a different formula for each spending channel
- Prints a formatted per-state report with totals, efficiency, and a rating
- Saves every scenario to a text file and lets the user view saved scenarios
- Validates all input (menu choices, budget, state codes) and skips bad data lines

## Requirements

- Java 17 or newer
- Maven (the project includes a `pom.xml`; JUnit 5 is the only dependency)

## Running the program

1. Clone the repository and open it in IntelliJ IDEA as a Maven project.
2. Run `driver.BattlegroundApp`. Run it from the project root so the `data` folder is found.

Menu options:

1. Run a new scenario (enter a budget, enter state codes such as `PA GA WI` or `ALL`)
2. View saved scenarios
3. Exit

Sample report:

```
State           Spent        Votes  New Margin  Flipped
PA     $    2,133,690       28,456        -0.1       no
GA     $    1,368,984       23,991        -0.6       no
WI     $    1,497,326       25,403        +1.0       no

Projected votes: 77,850 | Efficiency: 15.6 per $1,000
Flipped states: 0 | Projected electoral votes: 10 | Rating: Moderate
```

## Running the tests

In IntelliJ, right-click `src/test/java` and choose Run 'All Tests', or run `mvn test`.

## Data files

All data files are in the `data` folder. Lines starting with `#` and blank lines are ignored.

| File | Format | Use |
|---|---|---|
| `states.txt` | `code,name,electoralVotes,margin,costMultiplier` | Read at startup to create the states |
| `channels.txt` | `type,name,costPerUnit,votesPerUnit` (type is `MEDIA`, `MAIL`, or `RALLY`) | Read at startup to create the spending channels |
| `scenarios.txt` | One summary line per scenario | Written after each scenario and read back by the menu |

The values in `states.txt` and `channels.txt` are sample data. A state's `margin` is the campaign's current lead in percentage points (negative means trailing).

## Project structure

```
src/main/java
  driver/    BattlegroundApp          Console menu, input validation, formatted report
  logic/     BattlegroundLogic        Validation, totals, efficiency, rating, scenario summaries
  model/     BattlegroundState        State data and margin math
             SpendingChannel          Abstract parent of the channels
             MediaAdBuy               Diminishing returns as spending grows
             DirectMail               Steady returns reduced by a delivery rate
             CampaignRally            Only fully funded rallies count
             Allocation               A state, a channel, and the dollars between them
             Campaign                 Budget, selected states, and allocations
  strategy/  AllocationStrategy       Interface for splitting a budget
             MarginWeightedStrategy   Closer races and bigger states get more
  storage/   DataFileManager          Reads and writes the text files
src/test/java                         JUnit 5 tests for the model, logic, and storage classes
data/                                 Text data files
```

## Design notes

- **Inheritance:** `MediaAdBuy`, `DirectMail`, and `CampaignRally` extend the abstract `SpendingChannel` and each override `projectedVotes()`.
- **Composition:** a `Campaign` has `BattlegroundState` and `Allocation` objects, and each `Allocation` has a state and a channel.
- **Polymorphism:** channels are used through `SpendingChannel` references, and budget splitting goes through the `AllocationStrategy` interface.
- **Separation of concerns:** `BattlegroundApp` handles all console input and output, and `BattlegroundLogic` holds the business logic.
- **Collections:** `ArrayList` holds the states, channels, allocations, and saved scenario lines.

## Resources

Claude (Anthropic's AI assistant) was used to help draft code and planning documents for this project.
