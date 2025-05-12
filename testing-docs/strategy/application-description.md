# KeyQuest - Application Description

## Overview

KeyQuest is a 2D platformer game engine developed in Java 21 using Maven and JavaFX. The game follows a classic platformer mechanics style where the player must navigate through levels, overcome obstacles, collect items, and defeat enemies. The project implements the Model-View-Controller (MVC) architectural pattern to separate data, presentation, and control logic.

## Core Gameplay

The player controls a character who must navigate through various levels with the primary objective of collecting all key fragments scattered throughout each level, crafting them into a complete key, and using it to open a gate to progress to the next level.

### Main Game Features

- **Player Character**: Controlled using arrow keys for movement, spacebar for jumping, and additional keys for interactions
- **Lives System**: Player starts with 5 lives (hearts) that decrease when taking damage
- **Item Collection**: Players collect key fragments by standing over them and pressing the down arrow
- **Key Crafting**: After collecting all required fragments, the player can craft a complete key in the inventory
- **Level Completion**: Using the crafted key to open a gate and progress to the next level
- **Obstacles**: Various hazards like spikes that damage the player on contact
- **Enemies**: NPCs (zombies) that move along platforms and damage the player on contact
- **Combat System**: Players can eliminate enemies by jumping on their heads

## Technical Components

### Model Components

- **TileMap**: Represents the level layout as a grid of tiles with different properties (solid, deadly, sliding)
- **Tile**: Individual building blocks of the level with various attributes
- **Player**: Manages player state, movement physics, collision detection, and animation
- **NPC**: Handles enemy behavior, movement patterns, and interactions
- **Item/KeyFragment/Key**: Implements the collectible objects system
- **WorldObject/Gate/Spike**: Manages environmental objects and obstacles
- **Animation**: Controls sprite animations for game entities

### Controller Component

- **GameController**: Core class that manages the game loop, user input processing, physics updates, collision detection, and state transitions

### View Components

- **GameView**: Renders the game world, characters, and objects
- **HUDView**: Displays player information (health, inventory, timer)
- **MainMenu**: Implements menu screens and level selection interface

## Game Mechanics in Detail

### Movement and Physics

- **Basic Movement**: Left/right movement with arrow keys
- **Jumping**: Spacebar with variable height based on press duration
- **Crouching**: Down arrow to crouch and reduce hitbox height
- **Sliding**: Special movement on ice surfaces with momentum effects
- **Collision Detection**: Precise collision handling with the environment and entities
- **Gravity**: Realistic falling and jumping mechanics

### Combat and Damage

- **Enemy Encounters**: Direct contact with enemies reduces player lives
- **Enemy Elimination**: Jumping on an enemy's head defeats it
- **Invulnerability Period**: Brief invulnerability after taking damage
- **Death**: Level restart after losing all lives

### Item System

- **Key Fragments**: Collectible items scattered throughout levels
- **Inventory**: Accessed with the 'I' key to manage collected items
- **Crafting**: Creating the complete key from collected fragments
- **Item Interaction**: Down arrow to pick up items, 'E' key to use key at gate

### Level System

- **Level Structure**: JSON-based level definitions including tile maps, entities, and objects
- **Level Progression**: Completing one level unlocks the next
- **Checkpoint System**: Save points to resume progress

### User Interface

- **Main Menu**: Options for new game, controls display, and game exit
- **In-Game HUD**: Displays lives, inventory, and timer
- **Pause Menu**: Options to continue, restart, or save the game

## Save/Load System

- **Game Progress**: Tracking completed and unlocked levels
- **Save States**: Ability to save the current game state at any point
- **Format**: All save data stored in JSON format

## Technical Features

- **Logging System**: Configurable logging to track game events and debug information
- **Custom Animation Engine**: Frame-based animation system for game entities
- **Camera System**: Smooth camera that follows the player
