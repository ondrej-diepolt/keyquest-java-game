## Process Analysis

## Key Fragment Collection and Level Completion Process

This process covers the main objective of each level: collecting all key fragments, crafting the key, and using it to open the gate to complete the level.

### Process Flow Table

| Node ID | Node Description | Outgoing Transitions | Target Nodes |
|---------|-----------------|---------------------|-------------|
| Start | Start level | Player begins movement | A |
| A | Move to key fragment | Reached fragment | B |
|   |                     | Continue exploration | A |
| B | Pick up key fragment (press Down) | Fragment collected | C |
| C | Check fragment collection | Player has all fragments | D |
|   |                          | Player doesn't have all fragments | A |
| D | Craft key (press E) | Key created and dropped | E |
| E | Pick up crafted key (press Down) | Key collected | F |
| F | Move to gate | Reached gate | G |
|   |                     | Continue exploration | F |
| G | Open gate (press E) | Gate opens | H |
| H | Complete level | End |   |

### Decision Points

1. **Fragment Location (Node A)**
   - Condition: Has player reached the fragment?
   - Paths: Continue moving OR Proceed to pickup

2. **Fragment Collection Check (Node C)**
   - Condition: Does the player now have all fragments?
   - Paths: Return to finding more fragments OR Proceed to key crafting

3. **Key Pickup (Node E)**
   - Condition: Has player picked up the crafted key?
   - Paths: Collect key to proceed

4. **Gate Location (Node F)**
   - Condition: Has player reached the gate?
   - Paths: Proceed to opening when gate reached

### Process Flow Diagram

This table represents a directed graph where:
- Nodes are game states or player actions
- Transitions are the paths between these states
- Decision points create branches in the flow

The process begins at node A (Start level) and ends at node H (Complete level).

## TDL 2 Test Paths

![TDL2 diagram](TDL2.jpg)

For Test Depth Level 2 testing, we need to cover all pairs of consecutive transitions in the graph. Below are the test paths that collectively cover all these pairs:

### Process Test Paths:

| Path ID | Path Sequence | Description |
|---------|--------------|-------------|
| P1 | Start-A-A | Start level, move toward fragment, continue exploring map |
| P2 | Start-A-B-C-A | Start level, reach fragment, collect fragment, check collection (not all fragments collected), move to next fragment |
| P3 | Start-A-B-C-D-E-F-G-H | Start level, reach fragment, collect all fragments, create key, pick up key, move to gate, open gate successfully, complete level |

### Test Path Coverage Analysis:

The paths P1 through P3 collectively cover all possible pairs of transitions in the graph, meeting the TDL 2 requirement. They include:
- All movement patterns to reach fragments (Node A self-loop)
- All collection check outcomes (Node C to A and C to D)
- Key crafting and collecting (D to E, E to F)
- Gate interaction (F to G, G to H)
- Complete level completion path (G to H)

## Detailed Test Scenarios

### Scenario 1: Collecting First Fragment

**Test Path:** Start-A-B-C-A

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

**Test Path:** Start-A-B-C-D-E-F-G-H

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