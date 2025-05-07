package cz.cvut.fel.pjv.keyquest_gameengine.Controller;

import cz.cvut.fel.pjv.keyquest_gameengine.Logging.GameLogger;
import cz.cvut.fel.pjv.keyquest_gameengine.Model.*;
import cz.cvut.fel.pjv.keyquest_gameengine.View.FontManager;
import cz.cvut.fel.pjv.keyquest_gameengine.View.GameView;
import cz.cvut.fel.pjv.keyquest_gameengine.View.HUDView;
import cz.cvut.fel.pjv.keyquest_gameengine.View.MainMenu;
import javafx.animation.AnimationTimer;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;
import org.json.JSONObject;

import java.util.HashSet;
import java.util.Set;
import java.util.List;

import static cz.cvut.fel.pjv.keyquest_gameengine.Model.Player.PlayerState.SLIDE;

/**
 * The central controller class for the KeyQuest game.
 *
 * This class coordinates the game logic, rendering, and user input. It manages
 * the game loop, player movement, physics, camera control, collision detection,
 * and level state. The controller connects the game model (game state) with the view
 * (rendering) components and handles user interaction through keyboard input.
 *
 * Key responsibilities include:
 * <ul>
 *   <li>Initializing the game world and level data</li>
 *   <li>Managing the game loop and frame timing</li>
 *   <li>Processing player input</li>
 *   <li>Updating game entities (player, NPCs, objects)</li>
 *   <li>Handling collisions between game entities</li>
 *   <li>Controlling the camera to follow the player</li>
 *   <li>Coordinating rendering of the game world</li>
 *   <li>Managing game state transitions (menus, death, level completion)</li>
 *   <li>Saving and loading game progress</li>
 * </ul>
 */
public class GameController {
    private GameModel model;
    private final GameView view;
    private HUDView hudView;
    private final MainMenu mainMenuView;
    private final Stage stage;

    private final Set<KeyCode> pressedKeys = new HashSet<>();
    private AnimationTimer gameLoop;
    private boolean gameStopped;
    private Player player;

    private double cameraX = 0;
    private double cameraY = 0;

    private long lastUpdateTime = 0;

    private long gameStartTime = 0;
    private int elapsedSeconds = 0;
    private long pauseStartTime = 0;

    private GameProgress gameProgress;
    private int currentLevelIndex;

    private boolean levelCompleted = false;

    /**
     * Creates a new GameController for managing the game.
     *
     * @param stage The JavaFX stage to render the game on
     */
    public GameController(Stage stage) {
        GameLogger.info("Initializing GameController");
        this.stage = stage;
        this.model = new GameModel();
        this.view = new GameView(this.stage);
        this.mainMenuView = new MainMenu(this.stage);
        FontManager.initialize();


        MainMenu.MenuCallback menuCallback = new MainMenu.MenuCallback() {
            @Override
            public void onPlayClicked() {
                GameLogger.info("User clicked Play Game button");
            }

            @Override
            public void onExitClicked() {
                GameLogger.info("User clicked Exit button");
                stage.close();
            }

            @Override
            public void onLevel1Clicked() {
                GameLogger.info("User selected Level 1");
                currentLevelIndex = 0;
                initGame("level1.json");
            }

            @Override
            public void onLevel2Clicked() {
                GameLogger.info("User selected Level 2");
                currentLevelIndex = 1;
                initGame("level2.json");
            }

            @Override
            public void onLevel3Clicked() {
                GameLogger.info("User selected Level 3");
                currentLevelIndex = 2;
                initGame("level3.json");
            }
        };

        loadGameProgress();

        this.mainMenuView.setMenuCallback(menuCallback);

        updateMenuLevelAvailability();
    }

    /**
     * Starts the game by showing the main menu.
     */
    public void start() {
        this.mainMenuView.showMenu();
    }

    /**
     * Initializes the game with the specified level file.
     * Loads level data, sets up the player, camera, and input handlers,
     * and starts the game loop.
     *
     * @param levelFileName The name of the JSON file containing level data
     */
    public void initGame(String levelFileName) {
        GameLogger.info("Initializing game with level: " + levelFileName);
        levelCompleted = false;

        pressedKeys.clear();

        if (SaveManager.hasCurrentLevelState(levelFileName)) {
            JSONObject savedState = SaveManager.loadCurrentLevelState(levelFileName);
            if (savedState != null) {
                GameLogger.info("Loaded saved state for level: " + levelFileName);
                this.model = new GameModel(savedState);

                if (savedState.has("elapsedSeconds")) {
                    this.elapsedSeconds = savedState.getInt("elapsedSeconds");
                    this.gameStartTime = System.currentTimeMillis() - (elapsedSeconds * 1000);
                } else {
                    gameStartTime = System.currentTimeMillis();
                    elapsedSeconds = 0;
                }

                SaveManager.deleteCurrentLevelState(levelFileName);
            } else {
                GameLogger.warning("Failed to load saved state, using default level");
                this.model = new GameModel(levelFileName);
                gameStartTime = System.currentTimeMillis();
                elapsedSeconds = 0;
            }
        } else {
            this.model = new GameModel(levelFileName);
            gameStartTime = System.currentTimeMillis();
            elapsedSeconds = 0;
        }

        // Set a fixed viewport size
        int viewportWidth = 800;
        int viewportHeight = 600;

        // Initialize scene with the viewport dimensions
        view.initializeScene(viewportWidth, viewportHeight);

        // Get the player from the model
        player = model.getPlayer();

        // HUDView initialize
        double screenWidth = view.getScene().getWidth();
        double screenHeight = view.getScene().getHeight();
        hudView = new HUDView(view.getGraphicsContext(), screenWidth, screenHeight);

        List<KeyFragment> fragments = model.getKeyFragments();
        Key key = model.getKey();

        hudView.initializeInventory(fragments, key);

        cameraX = 0;
        cameraY = 0;

        pressedKeys.clear();
        setupInput();
        startGameLoop();
        GameLogger.info("Game started successfully");

        view.setPauseMenuCallback(new GameView.PauseMenuCallback() {
            @Override
            public void onContinueClicked() {
                resumeGameLoop();
            }

            @Override
            public void onRestartClicked() {
                restartGame();
            }

            @Override
            public void onSaveGameClicked() {
                if (gameProgress != null) {
                    gameProgress.setLastPlayedLevel(currentLevelIndex);
                    SaveManager.saveGameProgress(gameProgress);
                }
                JSONObject currentState = model.exportCurrentState(elapsedSeconds);

                boolean saved = SaveManager.saveCurrentLevelState(model.getJsonLevelName(), currentState);

                if (saved) {
                    GameLogger.info("Game state saved successfully");

                    stopGameLoop();

                    mainMenuView.showMenu();
                } else {
                    GameLogger.info("Failed to save game state");
                }
            }
        });
    }

    /**
     * Initializes the game with the default level.
     */
    public void initGame() {
        initGame("level1.json");
    }

    /**
     * Determines which level file to load based on game progress.
     *
     * @return JSONObject containing saved state or null if none exists
     */
    private JSONObject determineLevelToLoad() {
        String levelFileName = "test.json";

        if (gameProgress != null && gameProgress.getLastPlayedLevel() > 0) {
            levelFileName = "level" + gameProgress.getLastPlayedLevel() + ".json";
        }

        if (SaveManager.hasCurrentLevelState(levelFileName)) {
            JSONObject savedState = SaveManager.loadCurrentLevelState(levelFileName);
            if (savedState != null) {
                System.out.println("Loaded saved state for level: " + levelFileName);
                return savedState;
            } else {
                System.out.println("Failed to load saved state, using default level");
            }
        } else {
            System.out.println("No saved state found, starting new level");
        }

        return null;
    }

    /**
     * Sets up input handling for the game window.
     * Registers key press and release event handlers.
     */
    private void setupInput() {
        Scene scene = view.getScene();

        // Track pressed keys
        scene.setOnKeyPressed(e -> {
            KeyCode code = e.getCode();

            if (code == KeyCode.ESCAPE && !pressedKeys.contains(code)) {
                if (!gameStopped) {
                    stopGameLoop();
                } else {
                    if (player.isAlive() && !levelCompleted){
                        resumeGameLoop();
                    }
                }
            }

            if (code == KeyCode.SPACE && gameStopped) {
                if (levelCompleted) {
                    mainMenuView.showMenu();
                } else {
                    restartGame();
                }
            }

            pressedKeys.add(e.getCode());
        });

        // Track released keys
        scene.setOnKeyReleased(e -> {
            pressedKeys.remove(e.getCode());

            // Handle crouch release
            if (e.getCode() == KeyCode.DOWN || e.getCode() == KeyCode.S) {
                player.standUp();
            }
        });
    }

    /**
     * Updates the camera position to follow the player.
     * Uses smoothing to create more natural camera movement.
     */
    private void updateCamera() {
        // Get the viewport dimensions
        double viewportWidth = view.getScene().getWidth();
        double viewportHeight = view.getScene().getHeight();

        // Calculate the desired camera position (centered on player)
        double targetCameraX = player.getX() - viewportWidth / 2 + player.getWidth() / 2;
        double targetCameraY = player.getY() - viewportHeight / 2 + player.getHeight() / 2;

        // Get the map dimensions in pixels
        TileMap tileMap = model.getTileMap();
        double mapWidthPixels = tileMap.getWidth() * tileMap.getTileWidth();
        double mapHeightPixels = tileMap.getHeight() * tileMap.getTileHeight();

        // Apply smoothing to camera movement using lerp (linear interpolation)
        // A smaller factor creates slower, smoother camera movement
        double smoothingFactorX = 0.1;
        cameraX += (targetCameraX - cameraX) * smoothingFactorX;

        // Vertical smoothing is faster to better track jumping
        // This prevents the player from jumping out of view too quickly
        double smoothingFactorY = 0.2; // Increased from 0.1 to 0.2
        cameraY += (targetCameraY - cameraY) * smoothingFactorY;

        // Ensure camera doesn't show areas beyond map boundaries
        // This clamps the camera position to valid map coordinates
        cameraX = Math.max(0, Math.min(cameraX, mapWidthPixels - view.getScene().getWidth()));
        cameraY = Math.max(0, Math.min(cameraY, mapHeightPixels - view.getScene().getHeight()));
    }

    /**
     * Starts the game loop AnimationTimer.
     * This is the main update loop that drives all game logic and rendering.
     */
    private void startGameLoop() {
        gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                double deltaTime = (now - lastUpdateTime) / 1_000_000_000.0;

                double maxDeltaTime = 0.05;
                if (deltaTime > maxDeltaTime) {
                    deltaTime = maxDeltaTime;
                }

                lastUpdateTime = now;


                elapsedSeconds = (int)((System.currentTimeMillis() - gameStartTime) / 1000);

                processInput(deltaTime);
                updateGameState(deltaTime);
                updateNPCs(deltaTime);
                checkSpikeCollisions();
                checkNPCCollisions();
                checkPlayerStatus();
                renderGame();
            }
        };

        gameLoop.start();
        gameStopped = false;
    }

    /**
     * Restarts the current level by reinitializing the game model
     * and resetting player state and game timer.
     */
    private void restartGame() {
        GameLogger.info("Restarting game");
        gameStopped = false;
        levelCompleted = false;

        this.model = new GameModel(model.getJsonLevelName());


        player = model.getPlayer();
        double screenWidth = view.getScene().getWidth();
        double screenHeight = view.getScene().getHeight();
        hudView = new HUDView(view.getGraphicsContext(), screenWidth, screenHeight);

        List<KeyFragment> fragments = model.getKeyFragments();
        Key key = model.getKey();

        hudView.initializeInventory(fragments, key);

        gameStartTime = System.currentTimeMillis();
        elapsedSeconds = 0;
        pauseStartTime = 0;

        cameraX = 0;
        cameraY = 0;

        pressedKeys.clear();
        resetPlayerJumpState();

        resumeGameLoop();
    }

    /**
     * Renders the tile map portion that is visible in the current viewport.
     * Optimizes rendering by only drawing tiles that are currently visible.
     */
    private void drawTileMap() {
        TileMap tileMap = model.getTileMap();

        // Get tile dimensions
        int tileWidth = tileMap.getTileWidth();
        int tileHeight = tileMap.getTileHeight();

        // Calculate which tiles are visible in the viewport
        int startX = (int)(cameraX / tileWidth);
        int startY = (int)(cameraY / tileHeight);
        int endX = startX + (int)(view.getScene().getWidth() / tileWidth) + 1;
        int endY = startY + (int)(view.getScene().getHeight() / tileHeight) + 1;

        // Ensure we don't go outside the map boundaries
        startX = Math.max(0, startX);
        startY = Math.max(0, startY);
        endX = Math.min(tileMap.getWidth(), endX);
        endY = Math.min(tileMap.getHeight(), endY);

        // Draw only the visible tiles
        for (int y = startY; y < endY; y++) {
            for (int x = startX; x < endX; x++) {
                Tile tile = tileMap.getTileAt(x, y);

                if (tile != null && tile.getImage() != null) {
                    // Calculate position in pixels (adjusted for camera)
                    int pixelX = (int)(x * tileWidth - cameraX);
                    int pixelY = (int)(y * tileHeight - cameraY);

                    // Draw the tile
                    view.drawTile(tile.getImage(), pixelX, pixelY, tileWidth, tileHeight);
                }
            }
        }
    }

    /**
     * Processes player input from the keyboard.
     * Handles movement, jumping, crouching, and interaction with objects.
     *
     * @param deltaTime Time elapsed since the last update in seconds
     */
    private void processInput(double deltaTime) {
        TileMap tileMap = model.getTileMap();
        int tileWidth = tileMap.getTileWidth();
        int tileHeight = tileMap.getTileHeight();

        // Update player facing direction based on movement keys
        if (pressedKeys.contains(KeyCode.LEFT) || pressedKeys.contains(KeyCode.A)) {
            player.setFacingRight(false);
        } else if (pressedKeys.contains(KeyCode.RIGHT) || pressedKeys.contains(KeyCode.D)) {
            player.setFacingRight(true);
        }

        // Handle horizontal movement only when not crouching and not frozen
        if (!player.isCrouching() && !player.isMovementFrozen()){

            if (pressedKeys.contains(KeyCode.LEFT) || pressedKeys.contains(KeyCode.A)) {
                // Calculate the tile position just to the left of the player
                int playerLeftTileX = (int) Math.floor((player.getX() - 1.61) / tileWidth);

                int playerTopTileY = (int) Math.floor(player.getY() / tileHeight);
                int playerBottomTileY = (int) Math.floor((player.getY() + player.getHeight() - 1) / tileHeight);

                // Check if there's a solid tile blocking the player's leftward movement
                boolean canMove = true;
                for (int tileY = playerTopTileY; tileY <= playerBottomTileY; tileY++) {
                    if (tileMap.isSolidAt(playerLeftTileX, tileY)) {
                        canMove = false;
                        break;
                    }
                }

                if (canMove) {
                    player.moveLeft(deltaTime);
                }
            }

            if (pressedKeys.contains(KeyCode.RIGHT) || pressedKeys.contains(KeyCode.D)) {
                // Calculate the tile position just to the right of the player
                int playerRightTileX = (int) Math.floor((player.getX() + player.getWidth()) / tileWidth);

                int playerTopTileY = (int) Math.floor(player.getY() / tileHeight);
                int playerBottomTileY = (int) Math.floor((player.getY() + player.getHeight() - 1) / tileHeight);

                // Check all tiles to the right of the player for collisions
                boolean canMove = true;
                for (int tileY = playerTopTileY; tileY <= playerBottomTileY; tileY++) {
                    if (tileMap.isSolidAt(playerRightTileX, tileY)) {
                        canMove = false;
                        break;
                    }
                }

                if (canMove) {
                    player.moveRight(deltaTime);
                } else {
                    // If movement is blocked, position player exactly at the edge of the blocking tile
                    // This prevents the player from getting stuck or clipping into walls
                    double tileLeftEdge = playerRightTileX * tileWidth;
                    player.setPosition(tileLeftEdge - player.getWidth(), player.getY());
                }
            }
        }

        // Handle jumping with multiple control options
        if (pressedKeys.contains(KeyCode.SPACE) || pressedKeys.contains(KeyCode.UP) || pressedKeys.contains(KeyCode.W)) {
            player.jump();
        }

        // Handle crouching and item pickup
        if (pressedKeys.contains(KeyCode.DOWN) || pressedKeys.contains(KeyCode.S)) {
            player.crouch();
            checkItemPickup();
        }

        // Handle key crafting and gate interaction
        if (pressedKeys.contains(KeyCode.E)) {
            if (model.getKey().hasAllFragments() && !player.hasCompleteKey()) {
                // Only allow crafting when standing on ground to prevent mid-air crafting
                if (player.isOnGround()){
                    model.craftKey();
                    GameLogger.info("Player attempting to craft key");
                }
            } else if (player.hasCompleteKey()) {
                checkGateOpening();
            }
        }
    }
    /**
     * Checks if the player is standing over an item that can be picked up.
     * If the player is crouching over an item, it will be collected.
     */
    private void checkItemPickup() {
        if (player.isCrouching()) {
            for (Item item : model.getWorldItem()) {
                if (item.isVisible() && !item.isCollected()) {
                    if (isPlayerOverItem(player, item)) {
                        pickupItem(item);
                    }
                }
            }
        }
    }

    /**
     * Checks if the player is near a gate and has the key to open it.
     */
    private void checkGateOpening() {
        if(isPlayerOverGate()){
            openGate();
            GameLogger.info("Opening gate");
        }
    }

    /**
     * Checks if the player is within interaction range of the level's gate.
     *
     * @return true if the player is close enough to interact with the gate
     */
    private boolean isPlayerOverGate() {
        Gate gate = model.getGate();
        if (gate == null) {
            return false;
        }

        double playerLeft = player.getX();
        double playerRight = player.getX() + player.getWidth();
        double playerTop = player.getY();
        double playerBottom = player.getY() + player.getHeight();

        double gateLeft = gate.getX();
        double gateRight = gate.getX() + gate.getWidth();
        double gateTop = gate.getY();
        double gateBottom = gate.getY() + gate.getHeight();

        double proximityThreshold = 25;
        if (playerRight + proximityThreshold > gateLeft &&
                playerLeft - proximityThreshold < gateRight &&
                playerBottom + proximityThreshold > gateTop &&
                playerTop - proximityThreshold < gateBottom) {
            return true;
        }
        return false;
    }

    /**
     * Checks if the player is overlapping with an item in the world.
     *
     * @param player The player character
     * @param item The item to check against
     * @return true if the player is over the item
     */
    private boolean isPlayerOverItem(Player player, Item item) {
        double playerLeft = player.getX();
        double playerRight = player.getX() + player.getWidth();
        double playerTop = player.getY();
        double playerBottom = player.getY() + player.getHeight();

        double itemLeft = item.getX();
        double itemRight = item.getX() + item.getWidth();
        double itemTop = item.getY();
        double itemBottom = item.getY() + item.getHeight();

        if (playerLeft < itemRight && playerRight > itemLeft &&
                playerTop < itemBottom &&
                playerBottom > itemTop) {
            return true;
        }
        return false;
    }

    /**
     * Opens the gate when the player has the complete key.
     */
    private void openGate(){
        model.getGate().openGate();
    }

    /**
     * Adds an item to the player's inventory and marks it as collected.
     *
     * @param item The item to pick up
     */
    private void pickupItem(Item item) {
        player.pickupItem(item);
        item.setCollected(true);
        GameLogger.info("Player picked up item: " + item.getId());

        if (item instanceof KeyFragment) {
            checkKeyCompletion();
        }

        if (item instanceof Key) {
            player.setHaveCompleteKey(true);
            GameLogger.info("Player now has the complete key");
        }
    }

    /**
     * Checks if the player has collected all necessary key fragments
     * to complete the key.
     */
    private void checkKeyCompletion() {
        List<String> requiredFragments = model.getRequiredKeyFragments();
        List<Item> inventory = player.getInventory();

        boolean hasAllFragments = true;

        for (String fragmentId : requiredFragments) {
            boolean hasFragment = false;
            for (Item item : inventory) {
                if (item instanceof KeyFragment && ((KeyFragment)item).getFragmentId().equals(fragmentId)) {
                    hasFragment = true;
                    break;
                }
            }
            if (!hasFragment) {
                hasAllFragments = false;
                break;
            }
        }
        if (hasAllFragments){
            model.getKey().setHasAllFragments(hasAllFragments);
        }

    }

    /**
     * Updates the game state for each frame.
     * Handles physics, collisions, and other time-based game logic.
     *
     * @param deltaTime Time elapsed since the last update in seconds
     */
    private void updateGameState(double deltaTime) {
        TileMap tileMap = model.getTileMap();
        int tileWidth = tileMap.getTileWidth();
        int tileHeight = tileMap.getTileHeight();

        double newY = player.getY() + player.getVelocityY();

        // Check for ceiling collision
        if (player.getVelocityY() < 0) {

            // Coordinates for player's head
            int playerTopTileY = (int)Math.floor(newY / tileMap.getTileHeight());
            int leftTile = (int)Math.floor(player.getX() / tileMap.getTileWidth());
            int rightTile = (int)Math.floor((player.getX() + player.getWidth() - 1) / tileMap.getTileWidth());

            boolean hitCeiling = false;
            for (int col = leftTile; col <= rightTile; col++) {
                if (tileMap.isSolidAt(col, playerTopTileY)) {
                    hitCeiling = true;
                    newY = (playerTopTileY + 1) * tileMap.getTileHeight();
                    player.handleCeilingCollision(newY);
                    break;
                }
            }
        }

        player.update(deltaTime);
        updatePlayerAnimationState(player);
        checkDeadlyTileCollision();
        checkLevelCompletion();

        boolean onGround = handleCreatureGroundCollision(player);

        if (onGround && (player.getVelocityY() >= 0 || player.isOnGround())) {
            player.updateJumpState();
        } else if (!onGround) {
            player.setOnGround(false);
        }

        // Debugg
//        System.out.println("Position: (" + player.getX() + ", " + player.getY() +
//                "), Velocity: " + player.getVelocityY() +
//                ", OnGround: " + onGround + "," +
//                " Lives: " + player.getLives()+
//                "IsJumping: " + player.isJumping() + ", " +
//                "IsFalling: " + player.isFalling() + ", " +
//                "Coyote Timer: " + player.getCoyoteTimeCounter() + ", " +
//                "Moving Left: " + player.isMovingLeft() + ", " +
//                "Moving Right: " + player.isMovingRight() + ", " +
//                "Tile Pos: (" + (int)(player.getX() / tileWidth) + "," +
//                (int)(player.getY() / tileHeight) + ")");
    }

    /**
     * Updates the player's animation state based on movement and actions.
     *
     * @param player The player character
     */
    private void updatePlayerAnimationState(Player player) {
        Player.PlayerState newState;

        if (player.isInvulnerable()){
            newState = Player.PlayerState.HURT;
        } else if (player.isJumping()) {
            newState = Player.PlayerState.JUMPING;
        } else if (player.isFalling() && !player.isOnGround()) {
            newState = Player.PlayerState.FALLING;
        } else if (player.isCrouching()) {
            newState = Player.PlayerState.CROUCHING;
        } else if (player.isSliding() && (pressedKeys.contains(KeyCode.LEFT) || pressedKeys.contains(KeyCode.RIGHT) || pressedKeys.contains(KeyCode.A) || pressedKeys.contains(KeyCode.D))) {
            newState = SLIDE;
        }else if (pressedKeys.contains(KeyCode.LEFT) || pressedKeys.contains(KeyCode.RIGHT) || pressedKeys.contains(KeyCode.A) || pressedKeys.contains(KeyCode.D)){
            newState = Player.PlayerState.RUNNING;
        } else {
            newState = Player.PlayerState.IDLE;
        }

        player.updateAnimationState(newState);
    }

    /**
     * Checks if the player is touching any deadly tiles and applies damage if needed.
     */
    private void checkDeadlyTileCollision() {
        TileMap tileMap = model.getTileMap();
        int tileWidth = tileMap.getTileWidth();
        int tileHeight = tileMap.getTileHeight();

        // Convert player bounds to tile coordinates
        int leftTile = (int)(player.getX() / tileWidth);
        int rightTile = (int)((player.getX() + player.getWidth() - 1) / tileWidth);
        int topTile = (int)(player.getY() / tileHeight);
        int bottomTile = (int)((player.getY() + player.getHeight() - 1) / tileHeight);

        // Check if any overlapping tile is deadly
        for (int row = topTile; row <= bottomTile; row++) {
            for (int col = leftTile; col <= rightTile; col++) {
                if (tileMap.isDeadlyAt(col, row)) {
                    // Apply damage to player
                    damagePlayer();

                    GameLogger.info("Player collided with deadly tile at [" + col + "," + row + "]");
                    return;
                }
            }
        }
    }

    /**
     * Checks if the player is colliding with any spikes and applies damage if needed.
     */
    private void checkSpikeCollisions() {
        if (player.isInvulnerable()) {
            return;
        }

        for (WorldObject obj : model.getWorldObjects()) {
            if (obj instanceof Spike) {
                Spike spike = (Spike) obj;
                if (isPlayerCollidingWithSpike(player, spike)) {
                    damagePlayer();
                    GameLogger.info("Player collided with spike at (" + spike.getX() + "," + spike.getY() + ")");
                    return;
                }
            }
        }
    }

    /**
     * Checks if the player is colliding with any NPCs and applies damage if needed.
     * If the player lands on top of an NPC, the NPC is killed instead.
     */
    private void checkNPCCollisions() {
        if (player.isInvulnerable()) {
            return;
        }

        for (NPC npc : model.getWorldNPC()) {
            if (npc.isAlive()) {
                int collisionType = isPlayerCollidingWithNPC(player, npc);

                if (collisionType == 1) {
                    damagePlayer();
                    GameLogger.info("Player took damage from NPC collision at (" + npc.getX() + "," + npc.getY() + ")");
                    return;
                } else if (collisionType == 2) {
                    killNPC(npc);
                    player.setVelocityY(-7.0);
                    GameLogger.info("Player eliminated NPC by jumping on its head at (" + npc.getX() + "," + npc.getY() + ")");
                    return;
                }
            }
        }
    }

    /**
     * Checks if the player is colliding with a spike obstacle.
     *
     * @param player The player character
     * @param spike The spike to check for collision
     * @return true if the player is colliding with the spike
     */
    private boolean isPlayerCollidingWithSpike(Player player, Spike spike) {
        double[] headHitbox = player.getHeadHitbox();
        double[] legsHitbox = player.getLegsHitbox();

        if (isHitboxCollidingWithSpike(headHitbox, spike)) {
            return true;
        }

        // Check legs hitbox
        if (isHitboxCollidingWithSpike(legsHitbox, spike)) {
            return true;
        }

        return false;
    }

    /**
     * Checks if a specific hitbox is colliding with a spike.
     *
     * @param hitbox Array containing [x, y, width, height] of hitbox
     * @param spike The spike to check for collision
     * @return true if the hitbox is colliding with the spike
     */
    private boolean isHitboxCollidingWithSpike(double[] hitbox, Spike spike) {
        double hitboxLeft = hitbox[0];
        double hitboxTop = hitbox[1];
        double hitboxWidth = hitbox[2];
        double hitboxHeight = hitbox[3];
        double hitboxRight = hitboxLeft + hitboxWidth;
        double hitboxBottom = hitboxTop + hitboxHeight;

        double spikeTop = spike.getY();
        double spikeBottom = spike.getY() + spike.getHeight();

        // First, perform quick AABB (axis-aligned bounding box) check
        // If no overlap in bounding boxes, we can skip detailed collision check
        if (hitboxRight < spike.getX() ||
                hitboxLeft > spike.getX() + spike.getWidth() ||
                hitboxBottom < spikeTop ||
                hitboxTop > spikeBottom) {
            return false;
        }

        // For more precise collision, we scan horizontally at each pixel of height
        // This accounts for the triangular shape of spikes
        for (double y = Math.max(hitboxTop, spikeTop);
             y <= Math.min(hitboxBottom, spikeBottom);
             y += 1.0) {

            // Get the left and right bounds of the triangle at this height
            // This gives us the width of the spike at the current scan line
            double[] bounds = spike.getXBoundsAtHeight(y);
            if (bounds == null) continue; // Skip if outside triangle bounds

            double triangleLeft = bounds[0];
            double triangleRight = bounds[1];

            // Check if hitbox horizontally overlaps with triangle at this height
            if (hitboxRight > triangleLeft && hitboxLeft < triangleRight) {
                return true;
            }
        }

        // No collision detected
        return false;
    }
    /**
     * Checks if the player is colliding with an NPC.
     *
     * @param player The player character
     * @param npc The NPC to check for collision
     * @return A value indicating collision type:
     *         0 = no collision,
     *         1 = normal collision (damage player),
     *         2 = landing on top (kill NPC)
     */
    private int isPlayerCollidingWithNPC(Player player, NPC npc) {
        double[] headHitbox = player.getHeadHitbox();
        double[] legsHitbox = player.getLegsHitbox();

        // Adjust NPC hitbox to be smaller than the visual sprite for more accurate collisions
        // This creates a margin around the NPC sprite where no collision occurs
        double npcWidth = npc.getWidth() * 0.9;
        double npcXOffset = npc.getWidth() * 0.05;

        double npcLeft = npc.getX() + npcXOffset;
        double npcRight = npc.getX() + npcWidth;
        double npcTop = npc.getY();
        double npcBottom = npc.getY() + npc.getHeight();

        // Check for "jump on head" collision - player's legs landing on top of NPC
        // This collision type allows the player to defeat enemies by jumping on them
        double legsLeft = legsHitbox[0];
        double legsRight = legsHitbox[0] + legsHitbox[2];
        double legsTop = legsHitbox[1];
        double legsBottom = legsHitbox[1] + legsHitbox[3];

        boolean legsOverlapHorizontally;
        if(legsRight > npcLeft && legsLeft < npcRight){
            legsOverlapHorizontally = true;
        }else {
            legsOverlapHorizontally = false;
        }

        // Successful "jump on head" if player's legs are above NPC within 5 pixels
        // and player is falling (velocityY > 0) when contact occurs
        if (legsOverlapHorizontally &&
                player.getVelocityY() > 0 &&
                Math.abs(legsBottom - npcTop) < 5) {
            return 2; // Type 2 collision: landing on top (kills NPC)
        }

        // Check player's head hitbox against NPC for standard collision
        double headLeft = headHitbox[0];
        double headRight = headHitbox[0] + headHitbox[2];
        double headTop = headHitbox[1];
        double headBottom = headHitbox[1] + headHitbox[3];

        boolean headOverlapsHorizontally = headRight > npcLeft && headLeft < npcRight;
        boolean headOverlapsVertically = headBottom > npcTop && headTop < npcBottom;

        if (headOverlapsHorizontally && headOverlapsVertically) {
            return 1; // Type 1 collision: standard collision (damages player)
        }

        // Check if player's legs hitbox collides with NPC (not from above)
        boolean legsOverlapVertically = legsBottom > npcTop && legsTop < npcBottom;

        if (legsOverlapHorizontally && legsOverlapVertically) {
            return 1; // Type 1 collision: standard collision (damages player)
        }

        return 0; // No collision
    }
    /**
     * Handles ground collision detection and response for any creature.
     * Checks if the creature is standing on solid ground and updates its vertical position.
     *
     * @param creature The creature to check (player or NPC)
     * @return true if the creature is on solid ground
     */
    private boolean handleCreatureGroundCollision(Creature creature) {
        TileMap tileMap = model.getTileMap();
        int tileWidth = tileMap.getTileWidth();
        int tileHeight = tileMap.getTileHeight();

        double creatureBottom = creature.getY() + creature.getHeight();
        int footTileY = (int)(creatureBottom / tileHeight);

        int leftTile, rightTile;

        if (creature instanceof Player) {
            Player player = (Player) creature;
            double[] legsHitbox = player.getLegsHitbox();

            leftTile = (int)(legsHitbox[0] / tileWidth);
            rightTile = (int)((legsHitbox[0] + legsHitbox[2] - 1) / tileWidth);

            footTileY = (int)((legsHitbox[1] + legsHitbox[3]) / tileHeight);
        } else {
            leftTile = (int)(creature.getX() / tileWidth);
            rightTile = (int)((creature.getX() + creature.getWidth() - 1) / tileWidth);
        }

        boolean onGround = false;
        boolean onSlidingTile = false;
        for (int col = leftTile; col <= rightTile; col++) {
            if (tileMap.isSolidAt(col, footTileY)) {
                onGround = true;
                if (creature.getVelocityY() > 0) {
                    creature.handleGroundCollision(footTileY * tileHeight - creature.getHeight());
                }
                if (tileMap.isSlidingAt(col, footTileY)) {
                    onSlidingTile = true;
                }
                break;
            }
        }

        if (creature instanceof Player) {
            Player player = (Player) creature;
            if (onGround && onSlidingTile) {
                player.startSliding();
            } else if (player.isSliding() && (!onGround || !onSlidingTile)) {
                player.stopSliding();
            }
        }

        creature.setOnGround(onGround);
        return onGround;
    }

    /**
     * Updates the positions and states of all NPCs in the level.
     * Handles NPC movement, collisions with walls, and direction changes.
     *
     * @param deltaTime Time elapsed since the last update in seconds
     */
    private void updateNPCs(double deltaTime) {
        TileMap tileMap = model.getTileMap();
        int tileWidth = tileMap.getTileWidth();
        int tileHeight = tileMap.getTileHeight();

        for (NPC npc : model.getWorldNPC()) {
            if (npc.isAlive()) {
                npc.update(deltaTime);
                handleCreatureGroundCollision(npc);

                if (npc.isMovingRight()) {
                    int npcRightTileX = (int) Math.floor((npc.getX() + npc.getWidth() + 1) / tileWidth);
                    int npcTopTileY = (int) Math.floor(npc.getY() / tileHeight);
                    int npcBottomTileY = (int) Math.floor((npc.getY() + npc.getHeight() - 1) / tileHeight);

                    boolean willCollide = false;
                    for (int tileY = npcTopTileY; tileY <= npcBottomTileY; tileY++) {
                        if (tileMap.isSolidAt(npcRightTileX, tileY)) {
                            willCollide = true;
                            break;
                        }
                    }

                    if (willCollide) {
                        npc.setMovingRight(false);
                    }
                } else {
                    int npcLeftTileX = (int) Math.floor((npc.getX() - 1) / tileWidth);
                    int npcTopTileY = (int) Math.floor(npc.getY() / tileHeight);
                    int npcBottomTileY = (int) Math.floor((npc.getY() + npc.getHeight() - 1) / tileHeight);

                    boolean willCollide = false;
                    for (int tileY = npcTopTileY; tileY <= npcBottomTileY; tileY++) {
                        if (tileMap.isSolidAt(npcLeftTileX, tileY)) {
                            willCollide = true;
                            break;
                        }
                    }

                    if (willCollide) {
                        npc.setMovingRight(true);
                    }
                }

                npc.updateMovement();
            }
        }
    }

    /**
     * Applies damage to the player and handles invulnerability.
     * Reduces player lives and triggers damage effects.
     */
    private void damagePlayer() {
        player.takeDamage();
        GameLogger.info("Player took damage. Lives remaining: " + player.getLives());
    }

    /**
     * Renders the complete game scene.
     * Draws the background, tilemap, items, objects, NPCs, player,
     * and UI elements in the correct order.
     */
    private void renderGame() {
        // Update camera position to follow player
        updateCamera();

        // Clear the canvas
        view.getGraphicsContext().clearRect(0, 0, view.getScene().getWidth(), view.getScene().getHeight());

        // Draw background - still using full background for now
        view.drawBackground(model.getBackgroundImage());

        // Draw the tile map
        drawTileMap();

        for (Item item : model.getWorldItem()) {
            if (item.isVisible() && !item.isCollected()) {
                view.drawItem(
                        item.getSprite(),
                        item.getX() - cameraX,
                        item.getY() - cameraY,
                        item.getWidth(),
                        item.getHeight()
                );
            }
        }

        for (WorldObject obj : model.getWorldObjects()) {
            view.drawItem(
                    obj.getSprite(),
                    obj.getX() - cameraX,
                    obj.getY() - cameraY,
                    obj.getWidth(),
                    obj.getHeight()
            );
        }

        for (NPC npc : model.getWorldNPC()) {
            if (npc.isAlive()) {
                view.drawNPC(
                        npc.getSprite(),
                        npc.getX() - cameraX,
                        npc.getY() - cameraY,
                        npc.getWidth(),
                        npc.getHeight()
                );
            }
        }

        // Draw player (adjusted for camera position)
        if (player.isVisible()) {
            if (player.getCurrentState() == SLIDE) {
                view.drawCharacter(
                        player.getSprite(),
                        player.getX() - cameraX,
                        player.getY() - cameraY + player.getYRenderOffset(),
                        player.getWidth(),
                        player.getHeight(),
                        player.isFacingRight()
                );
            } else{
                view.drawCharacter(
                        player.getSprite(),
                        player.getX() - cameraX,
                        player.getY() - cameraY,
                        player.getWidth(),
                        player.getHeight(),
                        player.isFacingRight()
                );
            }
        }

        hudView.render(player);
        hudView.drawTimer(elapsedSeconds);

        if (gameStopped) {
            if(levelCompleted) {
                view.renderWinScreen(elapsedSeconds);
            }else if (player.isAlive()) {
                view.renderPauseMenu();
            } else {
                view.renderDeathScreen();
            }
        }


    }

    /**
     * Stops the game loop and shows the appropriate screen based on game state
     * (pause menu, win screen, or death screen).
     */
    public void stopGameLoop() {
        if (gameLoop != null) {
            gameLoop.stop();
            gameStopped = true;
            pauseStartTime = System.currentTimeMillis();
            pressedKeys.clear();
            GameLogger.info("Game loop stopped");
            if (levelCompleted) {
                view.renderWinScreen(elapsedSeconds);
            } else if (player.isAlive()) {
                view.renderPauseMenu();
            } else {
                view.renderDeathScreen();
            }
        }
    }

    /**
     * Resumes the game loop if the player is still alive.
     * Clears the pause menu and adjusts the game timer to account for pause duration.
     */
    public void resumeGameLoop() {
        if (gameLoop != null && player.isAlive()) {
            GameLogger.info("Resuming game loop");

            javafx.application.Platform.runLater(() -> {
                view.clearPauseMenu();

                if (pauseStartTime > 0) {
                    long pauseDuration = System.currentTimeMillis() - pauseStartTime;
                    gameStartTime += pauseDuration;
                    pauseStartTime = 0;
                }

                pressedKeys.clear();

                gameStopped = false;
                gameLoop.start();
            });

        }
    }

    /**
     * Kills an NPC, typically when the player jumps on its head.
     *
     * @param npc The NPC to kill
     */
    private void killNPC(NPC npc) {
        npc.setDead(true);
        GameLogger.info("NPC killed!");
    }

    /**
     * Checks if the player is still alive; stops the game if not.
     */
    private void checkPlayerStatus() {
        if (!player.isAlive() && !gameStopped) {
            GameLogger.info("Player died. Game over.");
            stopGameLoop();
        }
    }

    /**
     * Loads the player's game progress from storage.
     * Sets up which levels are unlocked and which have been completed.
     */
    private void loadGameProgress() {
        GameLogger.info("Loading game progress");
        this.gameProgress = SaveManager.loadGameProgress();
        this.currentLevelIndex = this.gameProgress.getLastPlayedLevel();
        GameLogger.info("Last played level: " + currentLevelIndex);
    }

    /**
     * Checks if the player has completed the current level by reaching the gate.
     * If the level is completed, updates game progress and unlocks the next level.
     */
    private void checkLevelCompletion() {
        if (!levelCompleted && model.getGate() != null && !model.getGate().getClosed()) {
            Gate gate = model.getGate();

            double playerCenterX = player.getX() + player.getWidth() / 2;
            double playerCenterY = player.getY() + player.getHeight() / 2;

            double gateCenterX = gate.getX() + gate.getWidth() / 2;
            double gateWidth = gate.getWidth() / 2;

            if (Math.abs(playerCenterX - gateCenterX) < gateWidth &&
                    player.getY() + player.getHeight() >= gate.getY() &&
                    player.getY() <= gate.getY() + gate.getHeight()) {

                completedLevel();
            }
        }
    }

    /**
     * Handles level completion.
     * Updates game progress, saves progress, and shows the win screen.
     */
    private void completedLevel() {
        levelCompleted = true;
        stopGameLoop();
        view.renderWinScreen(elapsedSeconds);
        GameLogger.info("Level completed in " + elapsedSeconds + " seconds");

        if (gameProgress != null) {
            gameProgress.setLevelCompleted(currentLevelIndex, true);
            if (currentLevelIndex + 1 < gameProgress.getLevelUnlocked().length) {
                gameProgress.setLevelUnlocked(currentLevelIndex + 1, true);
            }
            SaveManager.saveGameProgress(gameProgress);
        }

        updateMenuLevelAvailability();
    }

    /**
     * Updates the main menu to reflect which levels are available and completed.
     */
    private void updateMenuLevelAvailability() {
        if (gameProgress != null && mainMenuView != null) {
            boolean level1Available = gameProgress.isLevelUnlocked(0);
            boolean level2Available = gameProgress.isLevelUnlocked(1);
            boolean level3Available = gameProgress.isLevelUnlocked(2);

            boolean level1Completed = gameProgress.isLevelCompleted(0);
            boolean level2Completed = gameProgress.isLevelCompleted(1);
            boolean level3Completed = gameProgress.isLevelCompleted(2);

            mainMenuView.updateLevelAvailability(
                    level1Available, level2Available, level3Available,
                    level1Completed, level2Completed, level3Completed
            );
        }
    }

    /**
     * Resets the player's jump state.
     * Called when restarting a level.
     */
    private void resetPlayerJumpState() {
        if (player != null) {
            player.setJumping(false);
        }
    }
}