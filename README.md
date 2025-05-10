# KeyQuest

A 2D platformer game developed in Java 21 with JavaFX where players must find key fragments, craft a complete key, and open gates to progress through levels.

## Project Overview

KeyQuest is a 2D platform game engine focused on obstacle navigation through movement mechanics and a simple combat system. Players control a character who must find all parts of a specific key in each level, craft the key, and use it to open the gate to the next level.

### Main Game Mechanics
- Jumping and overcoming obstacles like spikes and hostile mobs
- Collecting key fragments throughout the level
- Crafting the complete key from collected fragments
- Using the key to open gates and complete levels
- Defeating enemies by jumping on their heads
- Managing lives - player starts with 5 hearts

## How to Run

### Prerequisites
- Java 21 or higher
- Maven

### Running the Game
1. Clone this repository
2. Navigate to the project directory
3. Run the following commands:
```
./mvnw clean install
./mvnw javafx:run
```

For Windows users, use `mvnw.cmd` instead of `./mvnw`

## Game Controls

- **Left/Right Arrow or A/D**: Move left/right
- **Spacebar or Up Arrow or W**: Jump
- **Down Arrow or S**: Crouch and pick up items
- **E**: Craft key (when all fragments are collected) / Open gate (when key is crafted)
- **I**: Open inventory
- **Esc**: Pause game/Open menu

## Game Features

- **Platform Gameplay**: Navigate through levels with jumping and movement mechanics
- **Key Fragment Collection**: Find and collect all key fragments in each level
- **Key Crafting**: Craft complete keys from fragments using the inventory system
- **Enemy Interaction**: Overcome enemies by jumping on their heads
- **Obstacle Avoidance**: Avoid spikes and hazards
- **Level Progression**: Complete levels by opening gates with crafted keys
- **Save System**: Game progress is saved between sessions
- **Death System**: Player restarts the level after losing all lives

## Obstacles and Effects
- **Spikes**: Causes the player to lose one life on contact
- **Enemies**: Zombie NPCs that move back and forth and damage the player on contact

## Project Documentation

Detailed documentation is available in the project's GitLab wiki:
- **Project Vision**: Overview of project goals and features
- **Player Manual**: Guide for players on how to play the game
- **Technical Documentation**: Technical details of implementation
- **Object Design**: Object design and class diagrams

## Development

This project is structured as a standard Maven project with JavaFX. The main components include:
- Game engine with physics and collision detection
- Level loading system from JSON files
- Animation system for character and object sprites
- Game state management and saving/loading

## Project Structure
- **Controller**: Game logic and user input handling (GameController)
- **Model**: Game data and state management (GameModel, Player, NPC, etc.)
- **View**: Rendering and UI components (GameView, HUDView, MainMenu)
- **Resources**: Sprites, levels, and other game assets

## License

This project was created for educational purposes at Czech Technical University (CTU).