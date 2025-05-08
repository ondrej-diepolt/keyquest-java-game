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
| Invulnerability | Active / Inactive |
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
|               | EC2: 1-4 lives | Player alive but damaged | None |
|               | EC3: 5 lives | Player at full health | Transition from 4 to 5 lives |

**Boundary Values**:
- 0 lives (dead state)
- 5 lives (maximum health)

#### 2.4 Invulnerability

| Parameter | Equivalence Classes | Description | Boundary Values |
|-----------|---------------------|-------------|-----------------|
| Damage immunity | EC1: Not invulnerable | Can take damage from hazards | End of invulnerability period |
|                | EC2: Invulnerable | Immune to damage temporarily | Start of invulnerability period |

**Boundary Values**:
- First frame of invulnerability (after taking damage)
- Last frame of invulnerability (before becoming vulnerable again)

#### 2.5 Direction

| Parameter | Equivalence Classes | Description |
|-----------|---------------------|-------------|
| Player facing | EC1: Facing left | Player sprite oriented left |
|             | EC2: Facing right | Player sprite oriented right |

**Boundary Values**: None (discrete state)

#### 2.6 Inventory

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

