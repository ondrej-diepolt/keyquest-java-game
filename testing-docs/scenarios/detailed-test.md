# KeyQuest - Detailed Test Scenario

## Test Case: TC-PLR-001 - Complete Level with Combat and Item Collection

### Test Objective
Verify that the player can successfully complete a level by collecting all key fragments, crafting a key, and opening the gate while encountering enemies and obstacles.

### Test Priority
High - This scenario tests the core gameplay loop and primary win condition.

### Preconditions
1. KeyQuest application is installed and functional
2. Test level "level1.json" is available with the following setup:
   - Player start position: (100, 400)
   - Three key fragments at positions: (200, 400), (500, 300), (800, 200)
   - One NPC enemy at position: (400, 400)
   - Spikes at position: (600, 400)
   - Gate at position: (900, 200)
3. Player starts with 5 lives
4. Player's inventory is empty
5. All game controls are functioning normally

### Test Data
- Level file: `level1.json`
- Expected key fragments: 3
- Initial player lives: 5
- Enemy damage: 1 life per contact
- Spike damage: 1 life per contact

### Detailed Test Steps

| Step | Action | Expected Result | Pass/Fail |
|------|--------|----------------|-----------|
| 1 | Launch the game and select "New Game" | Main menu loads, level 1 starts | |
| 2 | Verify initial player state | • Player appears at position (100, 400)<br>• Lives counter shows 5 hearts<br>• Inventory is empty | |
| 3 | Press RIGHT arrow to move right | Player moves right with running animation | |
| 4 | Continue moving right to position (200, 400) | First key fragment becomes visible | |
| 5 | Press DOWN arrow while over the fragment | • Fragment is collected<br>• Fragment disappears from map<br>• Inventory shows 1/3 fragments | |
| 6 | Continue moving right to encounter NPC at (400, 400) | NPC is visible moving left/right | |
| 7 | Press SPACE to jump | Player jumps with proper arc | |
| 8 | Land on top of the NPC | • NPC is eliminated<br>• Player bounces automatically<br>• Lives remain at 5 | |
| 9 | Move right and press SPACE before reaching spikes at (600, 400) | Player jumps over spikes without damage | |
| 10 | Move to second fragment at (500, 300) | Fragment becomes visible on platform | |
| 11 | Press SPACE to jump onto platform | Player lands on platform | |
| 12 | Press DOWN to collect second fragment | • Fragment collected<br>• Inventory shows 2/3 fragments | |
| 13 | Navigate to third fragment at (800, 200) | Fragment visible on elevated platform | |
| 14 | Use combination of jumps to reach fragment | Player successfully reaches platform | |
| 15 | Press DOWN to collect third fragment | • Fragment collected<br>• Inventory shows 3/3 fragments<br>• Crafting option becomes available | |
| 16 | Press E to craft the key | • Key is crafted<br>• Fragments removed from inventory<br>• Key appears below player | |
| 17 | Press DOWN to pick up the crafted key | • Key collected<br>• Key appears in inventory | |
| 18 | Navigate to gate at (900, 200) | Gate is visible in closed state | |
| 19 | Press E while near the gate | • Gate opens with animation<br>• Exit becomes accessible | |
| 20 | Move through the opened gate | • Level completion screen appears<br>• Next level unlocks<br>• Progress is saved | |

### Alternative Flows

#### Alternative Flow 1: Player Takes Damage
| Step | Action | Expected Result |
|------|--------|----------------|
| 6a | Instead of jumping, collide with NPC | • Player loses 1 life (4 remaining)<br>• Invulnerability activates for 2 seconds<br>• Player bounces back slightly |
| 6b | Continue with main flow from step 7 | Flow continues normally |

#### Alternative Flow 2: Player Dies and Restarts
| Step | Action | Expected Result |
|------|--------|----------------|
| 9a | Collide with spikes while having 1 life | • Player loses last life<br>• Death animation plays<br>• Level restart screen appears |
| 9b | Press SPACE to restart level | • Level resets<br>• Player returns to start position<br>• All fragments return to original positions |

### Postconditions
1. Level is marked as completed
2. Player progress is saved
3. Next level is unlocked
4. Game returns to level selection or continues to next level

### Pass/Fail Criteria

**Pass Criteria:**
- All key fragments can be collected
- Key can be crafted after collecting all fragments
- Gate can be opened with the crafted key
- Level completes successfully when passing through gate
- All animations and visual feedback work correctly
- Lives system functions properly (damage and invulnerability)

**Fail Criteria:**
- Any key fragment cannot be collected
- Key crafting fails despite having all fragments
- Gate doesn't open with the key
- Level doesn't complete after passing through gate
- Visual glitches or missing animations
- Lives system malfunction (incorrect damage or no invulnerability)
- Game crashes at any point
- This test covers multiple input combinations from the pairwise analysis
- Includes interaction with all major game systems
- Tests both success and failure paths
- Verifies proper state transitions throughout gameplay