# Process Tests for KeyQuest

## Process Analysis

## Process 1: Key Fragment Collection and Level Completion

This process covers the main objective of each level: collecting all key fragments, crafting the key, and using it to open the gate to complete the level.

### Process Flow Table

| Node ID | Node Description | Outgoing Transitions | Target Nodes |
|---------|-----------------|---------------------|-------------|
| A | Start level | Player begins movement | B |
| B | Move to key fragment | Reached fragment | C |
|   |                     | Continue exploration | B |
| C | Pick up key fragment (press Down) | Fragment collected | D |
|   |                                  | Collection fails | C |
| D | Check fragment collection | Player has all fragments | E |
|   |                          | Player doesn't have all fragments | B |
| E | Craft key (press E) | Key created successfully | F |
|   |                    | Creation fails (not on ground) | E |
| F | Move to gate | Reached gate | G |
|   |             | Continue moving | F |
| G | Open gate (press E) | Gate opens | H |
|   |                    | Gate doesn't open (key missing) | G |
| H | Complete level | End |   |

### Decision Points

1. **Fragment Location (Node B)**
   - Condition: Has player reached the fragment?
   - Paths: Continue moving OR Proceed to pickup

2. **Fragment Pickup (Node C)**
   - Condition: Was the pickup action successful?
   - Paths: Retry pickup OR Check collection progress

3. **Fragment Collection Check (Node D)**
   - Condition: Does the player now have all fragments?
   - Paths: Return to finding more fragments OR Proceed to key crafting

4. **Key Crafting (Node E)**
   - Condition: Is the player on the ground? (Required for key creation)
   - Paths: Retry key creation OR Proceed to gate search

5. **Gate Location (Node F)**
   - Condition: Has player reached the gate?
   - Paths: Continue moving OR Proceed to opening

6. **Gate Opening (Node G)**
   - Condition: Does the player have the created key?
   - Paths: Attempt fails OR Level completes


## TDL 2 Test Paths for Process 1

For Test Depth Level 2 testing, we need to cover all pairs of consecutive transitions in the graph. Below are the test paths that collectively cover all these pairs:

### Process 1 Test Paths:

| Path ID | Path Sequence | Description |
|---------|--------------|-------------|
| P1-1 | A-B-B | Start level, move toward fragment, continue exploring map |
| P1-2 | A-B-C-C | Start level, reach fragment, attempt pickup but fail (not properly positioned), retry pickup |
| P1-3 | A-B-C-D-B | Start level, reach fragment, collect fragment, check collection (not all fragments collected), move to next fragment |
| P1-4 | A-B-C-D-E-E | Start level, reach fragment, collect fragment, have all fragments, attempt key creation while jumping (fails), retry |
| P1-5 | A-B-C-D-E-F-F | Start level, reach fragment, collect fragment, have all fragments, create key, move toward gate, continue moving |
| P1-6 | A-B-C-D-E-F-G-G | Start level, reach fragment, collect fragment, have all fragments, create key, reach gate, attempt opening without key, retry |
| P1-7 | A-B-C-D-E-F-G-H | Start level, reach fragment, collect fragment, have all fragments, create key, reach gate, open gate successfully, complete level |

### Test Path Coverage Analysis:

The paths P1-1 through P1-7 collectively cover all possible pairs of transitions in the graph, meeting the TDL 2 requirement. They include:
- All movement patterns to reach fragments (Node B self-loop)
- All pickup scenarios (Node C self-loop)
- All collection check outcomes (Node D to B and D to E)
- Key crafting attempts (Node E self-loop and E to F)
- Gate movement patterns (Node F self-loop)
- Gate opening scenarios (Node G self-loop and G to H)
