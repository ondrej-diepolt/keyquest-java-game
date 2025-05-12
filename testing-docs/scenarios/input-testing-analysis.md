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

# PairWise Testing for Player Movement System

## Overview

In this section, I applied pairwise testing to the player movement system in KeyQuest, which involves complex interactions between player state, keyboard inputs, and the game environment.

## Selected Parameters

For pairwise testing of the movement system, I selected the following parameters:

1. **GroundPosition** (3 values)
   - OnGround: Player is in contact with a solid surface
   - InCoyoteTime: Player has just left the ground but can still jump
   - InAir: Player is in the air without the ability to jump

2. **JumpKeyPressed** (2 values)
   - Yes: Jump key is pressed
   - No: Jump key is not pressed

3. **DirectionKeyPressed** (4 values)
   - None: No direction key is pressed
   - Left: Left key is pressed
   - Right: Right key is pressed
   - Both: Both direction keys are pressed simultaneously

4. **DownKeyPressed** (2 values)
   - Yes: Down key is pressed
   - No: Down key is not pressed

5. **HorizontalObstacle** (4 values)
   - None: No horizontal obstacle
   - LeftWall: Wall to the left of the player
   - RightWall: Wall to the right of the player
   - Both: Obstacles on both sides

6. **VerticalObstacle** (4 values)
   - None: No vertical obstacle
   - Ceiling: Ceiling above the player
   - Floor: Floor below the player
   - Both: Ceiling and floor

7. **SurfaceType** (2 values)
   - Normal: Regular surface
   - Ice: Slippery ice surface

## Constraints

To maintain physical consistency in the game world, the following constraints were defined:

1. Player on ground requires the presence of a floor:
   ```
   (GroundPosition == "OnGround") => (VerticalObstacle == "Floor" || VerticalObstacle == "Both")
   ```

2. Without a floor, the player cannot be on the ground:
   ```
   (VerticalObstacle != "Floor" && VerticalObstacle != "Both") => (GroundPosition != "OnGround")
   ```

3. Surface type is only relevant when the player is on the ground:
   ```
   (GroundPosition != "OnGround") => (SurfaceType == "Normal")
   ```

## Results

By using pairwise testing, only 18 test cases were generated, covering all pair combinations of parameter values. For comparison, complete combinatorial testing would require 3×2×4×2×4×4×2 = 3072 test cases.

The generated test cases are available in the file [KeyQuest_PlayerMovement_PairWise.xlsx](./KeyQuest_PlayerMovement_PairWise.xlsx).

![ACTS PairWise Testing](./ACTS_PairWise.png)
