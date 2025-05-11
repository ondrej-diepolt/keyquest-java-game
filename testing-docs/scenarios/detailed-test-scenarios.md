# KeyQuest - Input Parameters Identification

## Input Parameters for Player Control

### 1. Keyboard Input

| Key | Function | Description |
|-----|----------|-------------|
| Left arrow / A | Move left | Player movement in negative X direction |
| Right arrow / D | Move right | Player movement in positive X direction |
| Space / Up arrow / W | Jump | Activates jump when player is on ground or in "coyote time" |
| Down arrow / S | Crouch / Collect items | Reduces player height or picks up item below player |
| E | Interaction | Craft key, open gate |
| Esc | Pause | Pause game, display menu |

### 2. Player State

| Parameter | Possible Values |
|-----------|-----------------|
| Ground position | On ground / In air / In "coyote time" |
| Movement state | Idle / Running / Jumping / Falling / Crouching / Sliding |
| Lives | 0-5 |
| Direction | Left / Right |
| Inventory | No fragments / Some fragments / All fragments / Crafted key |

### 3. Environment Interaction

| Parameter | Possible Values |
|-----------|-----------------|
| Obstacle collision | No obstacle / Solid obstacle |
| Ceiling collision | No ceiling / Ceiling above |
| Item below player | No item / Key fragment / Crafted key |
| Gate proximity | Out of range / In range without key / In range with key |

## Equivalence Class Analysis for Player Control Parameters

### 1. Keyboard Input Analysis

#### 1.1 Left Arrow / A Key (Move Left)

| Parameter | Equivalence Classes | Description |
|-----------|---------------------|-------------|
| Key State | EC1: Not pressed | No left movement input |
|           | EC2: Pressed | Left movement activated |

**Boundary Values**: None (discrete state)

#### 1.2 Right Arrow / D Key (Move Right)

| Parameter | Equivalence Classes | Description |
|-----------|---------------------|-------------|
| Key State | EC1: Not pressed | No right movement input |
|           | EC2: Pressed | Right movement activated |

**Boundary Values**: None (discrete state)

#### 1.3 Space / Up Arrow / W Key (Jump)

| Parameter | Equivalence Classes | Description |
|-----------|---------------------|-------------|
| Key State | EC1: Not pressed | No jump input |
|           | EC2: Pressed | Jump activated (if conditions allow) |

**Boundary Values**: None (discrete state)

#### 1.4 Down Arrow / S Key (Crouch / Collect)

| Parameter | Equivalence Classes | Description |
|-----------|---------------------|-------------|
| Key State | EC1: Not pressed | Player in standing position |
|           | EC2: Pressed | Crouch or collect item (based on context) |

**Boundary Values**: None (discrete state)

#### 1.5 E Key (Interaction)

| Parameter | Equivalence Classes | Description |
|-----------|---------------------|-------------|
| Key State | EC1: Not pressed | No interaction |
|           | EC2: Pressed | Activates interaction (craft key or open gate) |

**Boundary Values**: None (discrete state)

#### 1.6 Esc Key (Pause)

| Parameter | Equivalence Classes | Description |
|-----------|---------------------|-------------|
| Key State | EC1: Not pressed | Game continues running |
|           | EC2: Pressed | Game enters pause state |

**Boundary Values**: None (discrete state)

### 2. Player State Analysis

#### 2.1 Ground Position

| Parameter | Equivalence Classes | Description | Boundary Values |
|-----------|---------------------|-------------|-----------------|
| Player's vertical relation to ground | EC1: On ground | Player is in contact with a solid surface | Contact point with ground |
|                                     | EC2: In "coyote time" | Player has just left ground but can still jump | Start and end of coyote time window (typically 5-10 frames) |
|                                     | EC3: In air | Player is falling or jumping with no ability to jump again | After coyote time ends |

**Boundary Values**:
- Exact frame when player leaves ground (transition from EC1 to EC2)
- Last frame of coyote time window (transition from EC2 to EC3)

#### 2.2 Movement State

| Parameter | Equivalence Classes | Description | Boundary Values |
|-----------|---------------------|-------------|-----------------|
| Player's movement animation | EC1: Idle | Player not moving horizontally | None |
|                           | EC2: Running | Player moving horizontally on ground | Start of movement (0 to >0 velocity) |
|                           | EC3: Jumping | Player moving upward | Peak of jump (velocity changes from positive to negative) |
|                           | EC4: Falling | Player moving downward | Start of fall (velocity changes from ≤0 to >0) |
|                           | EC5: Crouching | Player in crouched position | None |
|                           | EC6: Sliding | Player sliding on ice surface | Transition between normal surface and ice |

**Boundary Values**:
- Transition point where horizontal velocity changes from 0 to >0 (EC1 to EC2)
- Apex of jump where vertical velocity = 0 (EC3 to EC4)
- Transition point between normal surface and ice surface (affects EC2 vs EC6)

#### 2.3 Lives

| Parameter | Equivalence Classes | Description | Boundary Values |
|-----------|---------------------|-------------|-----------------|
| Player's health | EC1: 0 lives | Player dead, level restart | Transition from 1 to 0 lives |
|               | EC2: 1-5 lives | Player alive, controls enabled | None |

**Boundary Values**:
- 0 lives (dead state - controls disabled)


#### 2.4 Direction

| Parameter | Equivalence Classes | Description |
|-----------|---------------------|-------------|
| Player facing | EC1: Facing left | Player sprite oriented left |
|             | EC2: Facing right | Player sprite oriented right |

**Boundary Values**: None (discrete state)

#### 2.5 Inventory

| Parameter | Equivalence Classes | Description | Boundary Values |
|-----------|---------------------|-------------|-----------------|
| Key fragment collection status | EC1: No fragments | Empty inventory | None |
|                               | EC2: Some fragments (1-2) | Partial inventory | None |
|                               | EC3: All fragments (3) | Complete set for crafting | Collecting final fragment |
|                               | EC4: Crafted key | Key present in inventory | After key crafting |

**Boundary Values**:
- Collection of final fragment (transition from EC2 to EC3)
- Crafting key (transition from EC3 to EC4)

### 3. Environment Interaction Analysis

#### 3.1 Obstacle Collision

| Parameter | Equivalence Classes | Description | Boundary Values |
|-----------|---------------------|-------------|-----------------|
| Collision with solid objects | EC1: No obstacle | Player can move freely | 1 pixel before collision |
|                             | EC2: Solid obstacle | Movement blocked in collision direction | At collision point |

**Boundary Values**:
- Position exactly 1 pixel away from collision point

#### 3.2 Ceiling Collision

| Parameter | Equivalence Classes | Description | Boundary Values |
|-----------|---------------------|-------------|-----------------|
| Vertical obstacle above player | EC1: No ceiling | Player can jump to full height | 1 pixel before collision |
|                               | EC2: Ceiling above | Jump height limited by obstacle | At collision point |

**Boundary Values**:
- Position exactly 1 pixel away from ceiling collision point

#### 3.3 Item Below Player

| Parameter | Equivalence Classes | Description | Boundary Values |
|-----------|---------------------|-------------|-----------------|
| Collectible item presence | EC1: No item | Crouch only | Edge of item pickup range |
|                          | EC2: Key fragment | Can collect fragment | Center of collection hitbox |
|                          | EC3: Crafted key | Can collect key | Center of collection hitbox |

**Boundary Values**:
- Edge of item pickup detection range
- Center alignment with item (optimal pickup position)

#### 3.4 Gate Proximity

| Parameter | Equivalence Classes | Description | Boundary Values |
|-----------|---------------------|-------------|-----------------|
| Proximity to level exit | EC1: Out of range | Cannot interact with gate | Edge of interaction range |
|                        | EC2: In range without key | Interaction possible but ineffective | None |
|                        | EC3: In range with key | Can open gate and complete level | None |

**Boundary Values**:
- Edge of gate interaction range

## Pairwise Testing Combinations

Using pairwise testing technique to create efficient test combinations of key input parameters:

### Movement and Ground State Combinations

| Test ID | Horizontal Input | Jump Input | Ground Position | Obstacle Collision | Ceiling Collision |
|---------|------------------|------------|----------------|-------------------|-------------------|
| T01 | EC2: Left pressed | EC1: Not pressed | EC1: On ground | EC1: No obstacle | EC1: No ceiling |
| T02 | EC1: Not pressed | EC2: Pressed | EC2: Coyote time | EC1: No obstacle | EC2: Ceiling above |
| T03 | EC2: Right pressed | EC1: Not pressed | EC3: In air | EC2: Solid obstacle | EC1: No ceiling |
| T04 | EC2: Left pressed | EC2: Pressed | EC3: In air | EC2: Solid obstacle | EC2: Ceiling above |
| T05 | EC1: Not pressed | EC1: Not pressed | EC1: On ground | EC2: Solid obstacle | EC1: No ceiling |
| T06 | EC2: Right pressed | EC2: Pressed | EC2: Coyote time | EC1: No obstacle | EC2: Ceiling above |

### Interaction and State Combinations

| Test ID | Crouch Input | Interaction Input | Lives | Item Below | Gate Proximity | Inventory |
|---------|--------------|-------------------|-------|------------|----------------|-----------|
| T07 | EC1: Not pressed | EC1: Not pressed | EC3: 5 lives | EC1: No item | EC1: Out of range | EC1: No fragments |
| T08 | EC2: Pressed | EC2: Pressed | EC2: 1-4 lives | EC2: Key fragment | EC1: Out of range | EC2: Some fragments |
| T09 | EC1: Not pressed | EC1: Not pressed | EC1: 0 lives | EC3: Crafted key | EC2: In range without key | EC3: All fragments |
| T10 | EC2: Pressed | EC2: Pressed | EC3: 5 lives | EC1: No item | EC3: In range with key | EC4: Crafted key |
| T11 | EC1: Not pressed | EC2: Pressed | EC2: 1-4 lives | EC3: Crafted key | EC3: In range with key | EC1: No fragments |
| T12 | EC2: Pressed | EC1: Not pressed | EC1: 0 lives | EC2: Key fragment | EC2: In range without key | EC4: Crafted key |

# KeyQuest - Pairwise Testing

## Input Parameter Identification and Analysis

After analyzing the KeyQuest game engine, I've identified the most critical input parameters for testing. These parameters represent various aspects of the game system that interact with each other and affect gameplay behavior.

### Key Parameters Selection

I selected the following parameters as the most important for comprehensive testing:

1. **Keyboard Inputs** - Direct player actions that trigger game responses
2. **Player State** - Critical player conditions that affect gameplay
3. **Environment** - External factors influencing player interaction with the game world
4. **Game Mechanics** - Special game rules and functionalities

### Parameters and Equivalence Classes

| Category | Parameter | Equivalence Classes |
|-----------|----------|-------------------|
| Keyboard Inputs | Horizontal Movement | EC1: None<br>EC2: Left<br>EC3: Right |
| Keyboard Inputs | Jump | EC1: Not pressed<br>EC2: Pressed |
| Keyboard Inputs | Interaction (E) | EC1: Not pressed<br>EC2: Pressed |
| Player State | Ground Position | EC1: On ground<br>EC2: In "coyote time"<br>EC3: In air |
| Player State | Lives | EC1: 0 lives (dead)<br>EC2: 1-4 lives<br>EC3: 5 lives (full) |
| Player State | Inventory | EC1: No fragments<br>EC2: Some fragments (1-2)<br>EC3: All fragments<br>EC4: Crafted key |
| Environment | Obstacle Collision | EC1: No obstacle<br>EC2: Solid obstacle |
| Environment | Item Below Player | EC1: No item<br>EC2: Key fragment<br>EC3: Crafted key |
| Environment | Gate Proximity | EC1: Out of range<br>EC2: In range without key<br>EC3: In range with key |
| Game Mechanics | Surface Type | EC1: Normal<br>EC2: Ice (sliding)<br>EC3: Spikes (damaging) |
| Game Mechanics | NPC Enemy | EC1: No enemy<br>EC2: Enemy beside player<br>EC3: Enemy below player |

## Pairwise Testing Matrix

Using pairwise testing principles, I've created a test matrix that ensures each pair of values from different parameters is tested at least once, while significantly reducing the total number of test cases compared to exhaustive testing.

### Comprehensive Pairwise Test Matrix:

| Test ID | Horizontal Movement | Jump | Interaction (E) | Ground Position | Lives | Inventory | Obstacle Collision | Item Below Player | Gate Proximity | Surface Type | NPC Enemy |
|---------|-------------------|------|---------------|-------------------|--------|----------|-------------------|-------------------|---------------|------------|-------------|
| T01 | None | Not pressed | Not pressed | On ground | 5 lives | No fragments | No obstacle | No item | Out of range | Normal | No enemy |
| T02 | Left | Pressed | Pressed | In "coyote time" | 1-4 lives | Some fragments | Solid obstacle | Key fragment | In range without key | Ice | Enemy beside player |
| T03 | Right | Not pressed | Pressed | In air | 0 lives | All fragments | No obstacle | Crafted key | In range with key | Spikes | Enemy below player |
| T04 | None | Pressed | Not pressed | In air | 1-4 lives | Crafted key | Solid obstacle | No item | In range with key | Normal | Enemy beside player |
| T05 | Left | Not pressed | Pressed | On ground | 5 lives | All fragments | Solid obstacle | Key fragment | Out of range | Spikes | No enemy |
| T06 | Right | Pressed | Not pressed | In "coyote time" | 0 lives | No fragments | No obstacle | Crafted key | In range without key | Normal | Enemy below player |
| T07 | None | Not pressed | Pressed | In "coyote time" | 0 lives | Some fragments | Solid obstacle | Crafted key | Out of range | Normal | Enemy below player |
| T08 | Left | Pressed | Not pressed | In air | 5 lives | No fragments | No obstacle | Key fragment | In range with key | Ice | No enemy |
| T09 | Right | Not pressed | Pressed | On ground | 1-4 lives | Crafted key | Solid obstacle | No item | In range without key | Normal | Enemy beside player |
| T10 | None | Pressed | Not pressed | On ground | 0 lives | All fragments | No obstacle | Key fragment | In range with key | Normal | Enemy beside player |
| T11 | Left | Not pressed | Pressed | In air | 5 lives | Crafted key | Solid obstacle | Crafted key | Out of range | Spikes | Enemy below player |
| T12 | Right | Pressed | Not pressed | On ground | 1-4 lives | Some fragments | No obstacle | No item | Out of range | Ice | No enemy |
| T13 | None | Not pressed | Not pressed | In air | 0 lives | Some fragments | Solid obstacle | Key fragment | In range without key | Ice | Enemy below player |
| T14 | Left | Pressed | Pressed | On ground | 1-4 lives | All fragments | No obstacle | Crafted key | In range with key | Normal | No enemy |
| T15 | Right | Not pressed | Not pressed | In "coyote time" | 5 lives | Crafted key | Solid obstacle | No item | Out of range | Normal | Enemy beside player |
| T16 | None | Pressed | Pressed | On ground | 0 lives | No fragments | No obstacle | Key fragment | In range without key | Spikes | Enemy beside player |
| T17 | Left | Not pressed | Not pressed | In "coyote time" | 1-4 lives | All fragments | Solid obstacle | Crafted key | In range with key | Normal | No enemy |
| T18 | Right | Pressed | Pressed | In air | 5 lives | Some fragments | No obstacle | No item | Out of range | Ice | Enemy below player |

## Detailed Test Cases

From the matrix, I've selected six critical test cases that cover key game mechanics and implemented them as specific scenarios with expected results:

### TC-01: Basic Movement and Jumping Over Obstacles (based on T08)
**Parameters**: Left/Pressed/Not pressed/In air/5 lives/No fragments/No obstacle/Key fragment/In range with key/Ice/No enemy

**Test Steps**:
1. Initialize player at level start with 5 lives
2. Press left arrow key for movement
3. Press spacebar to jump
4. Move over an obstacle
5. Land on ice surface

**Expected Result**:
- Player should move to the left
- Player should jump to a height of at least 3 blocks (96 pixels)
- Upon landing on ice, player should slide with momentum
- Physics should properly handle gravity and horizontal movement

### TC-02: Collecting Key Fragments (based on T02)
**Parameters**: Left/Pressed/Pressed/In "coyote time"/1-4 lives/Some fragments/Solid obstacle/Key fragment/In range without key/Ice/Enemy beside player

**Test Steps**:
1. Initialize player with 3 lives and one fragment in inventory
2. Move toward a key fragment
3. Press down arrow to collect fragment
4. Open inventory by pressing I key

**Expected Result**:
- Fragment should be collected and added to inventory
- Inventory should now display two key fragments
- Player should remain at 3 lives
- Fragment should disappear from game map

### TC-03: Crafting Key and Opening Gate (based on T14)
**Parameters**: Left/Pressed/Pressed/On ground/1-4 lives/All fragments/No obstacle/Crafted key/In range with key/Normal/No enemy

**Test Steps**:
1. Initialize player with all fragments in inventory and 2 lives
2. Open inventory by pressing I key
3. Press E to craft key
4. Move to gate
5. Press E to open gate

**Expected Result**:
- Key should be successfully crafted and appear in inventory
- Fragments should disappear from inventory
- Gate should open when E is pressed near it
- Level should be marked as completed

### TC-04: Interacting with Enemies (based on T03)
**Parameters**: Right/Not pressed/Pressed/In air/0 lives/All fragments/No obstacle/Crafted key/In range with key/Spikes/Enemy below player

**Test Steps**:
1. Initialize player with 1 life
2. Move above an enemy
3. Fall onto enemy from above

**Expected Result**:
- Player should eliminate the enemy by landing on its head
- Player should automatically bounce after landing on enemy
- Enemy should disappear from game map
- Player should remain at 1 life

### TC-05: Damage and Death State (based on T16)
**Parameters**: None/Pressed/Pressed/On ground/0 lives/No fragments/No obstacle/Key fragment/In range without key/Spikes/Enemy beside player

**Test Steps**:
1. Initialize player with 1 life
2. Collide with spike

**Expected Result**:
- Player should lose a life after spike collision
- Player should have 0 lives and die
- Level should restart
- Death screen should appear

### TC-06: "Coyote Time" and Jumping (based on T17)
**Parameters**: Left/Not pressed/Not pressed/In "coyote time"/1-4 lives/All fragments/Solid obstacle/Crafted key/In range with key/Normal/No enemy

**Test Steps**:
1. Initialize player at edge of platform
2. Move left to fall off platform
3. Immediately after (within a few frames) press spacebar to jump

**Expected Result**:
- Player should be able to jump even when visibly not on platform
- "Coyote time" should last approximately 5-10 frames
- After successful jump, player should be able to land on another platform****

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
