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
| I | Inventory | Open/close inventory |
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
| Surface type | Normal / Ice (sliding) |
| Ceiling collision | No ceiling / Ceiling above |
| Item below player | No item / Key fragment / Crafted key |
| Gate proximity | Out of range / In range without key / In range with key |