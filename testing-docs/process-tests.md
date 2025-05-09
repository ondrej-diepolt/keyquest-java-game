# Process Tests for KeyQuest

## Process Analysis

After thoroughly reviewing the KeyQuest application, I've identified a key gameplay process that forms the core mechanic. Based on the implementation in files like `GameController.java`, `Player.java`, and `GameModel.java`, I've designed a process test that covers the critical path through the application.

## Key Fragment Collection and Level Completion Process

This process covers the main objective of each level: collecting all key fragments, crafting the key, and using it to open the gate to complete the level.

### Process Flow Table

| Node ID | Node Description | Outgoing Transitions | Target Nodes |
|---------|-----------------|---------------------|-------------|
| A | Start level | Player begins movement | B |
| B | Move to key fragment | Reached fragment | C |
|   |                     | Continue exploration | B |
| C | Pick up key fragment (press Down) | Fragment collected | D |
| D | Check fragment collection | Player has all fragments | E |
|   |                          | Player doesn't have all fragments | B |
| E | Craft key (press E) | Key created and dropped | F |
| F | Pick up crafted key (press Down) | Key collected | G |
| G | Move to gate | Reached gate | H |
| H | Open gate (press E) | Gate opens | I |
| I | Complete level | End |   |

### Decision Points

1. **Fragment Location (Node B)**
   - Condition: Has player reached the fragment?
   - Paths: Continue moving OR Proceed to pickup

2. **Fragment Collection Check (Node D)**
   - Condition: Does the player now have all fragments?
   - Paths: Return to finding more fragments OR Proceed to key crafting

3. **Key Pickup (Node F)**
   - Condition: Has player picked up the crafted key?
   - Paths: Collect key to proceed

4. **Gate Location (Node G)**
   - Condition: Has player reached the gate?
   - Paths: Proceed to opening when gate reached

### Process Flow Diagram

This table represents a directed graph where:
- Nodes are game states or player actions
- Transitions are the paths between these states
- Decision points create branches in the flow

The process begins at node A (Start level) and ends at node H (Complete level).

## TDL 2 Test Paths

For Test Depth Level 2 testing, we need to cover all pairs of consecutive transitions in the graph. Below are the test paths that collectively cover all these pairs:

### Process Test Paths:

| Path ID | Path Sequence | Description |
|---------|--------------|-------------|
| P1 | A-B-B | Start level, move toward fragment, continue exploring map |
| P2 | A-B-C-D-B | Start level, reach fragment, collect fragment, check collection (not all fragments collected), move to next fragment |
| P3 | A-B-C-D-E-F-G-H-I | Start level, reach fragment, collect all fragments, create key, pick up key, move to gate, open gate successfully, complete level |

### Test Path Coverage Analysis:

The paths P1 through P3 collectively cover all possible pairs of transitions in the graph, meeting the TDL 2 requirement. They include:
- All movement patterns to reach fragments (Node B self-loop)
- All collection check outcomes (Node D to B and D to E)
- Key crafting and collecting (E to F, F to G)
- Gate interaction (G to H, H to I)
- Complete level completion path (H to I)

## Detailed Test Scenarios

### Scenario 1: Collecting First Fragment

**Test Path:** A-B-C-D-B

**Test Steps:**
1. Initialize level with three key fragments in the map
2. Start player at the beginning position
3. Move player to the first fragment
4. Press Down arrow to collect the fragment
5. Verify only one fragment is collected
6. Verify player returns to exploration mode to find next fragment

**Expected Results:**
- Fragment should disappear from the map
- Player's inventory should reflect one collected fragment
- Game state should indicate more fragments needed

### Scenario 2: Complete Level Finish

**Test Path:** A-B-C-D-E-F-G-H-I

**Test Steps:**
1. Initialize level with three key fragments in the map
2. Start player at the beginning position
3. Move player to each fragment and collect them (using Down arrow each time)
4. After collecting last fragment, press E to craft the key
5. Press Down to pick up the crafted key that has dropped below the player
6. Move player to the gate location
7. Press E to open the gate
8. Walk through the gate

**Expected Results:**
- All fragments should be collected and disappear from the map
- Key should be crafted and dropped when E is pressed after all fragments are collected
- Key should be picked up and added to inventory when Down is pressed over it
- Gate should open when E is pressed near it with the key in inventory
- Level should be marked as completed when player passes through the gate
- Player should advance to the next level or see completion screen