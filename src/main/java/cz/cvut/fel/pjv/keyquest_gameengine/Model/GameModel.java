package cz.cvut.fel.pjv.keyquest_gameengine.Model;

import javafx.scene.image.Image;
import org.json.JSONArray;
import org.json.JSONObject;
import java.net.URL;

import java.io.InputStream;
import java.util.*;
import cz.cvut.fel.pjv.keyquest_gameengine.Logging.GameLogger;

/**
 * The central class managing the game state and logic.
 *
 * GameModel contains and coordinates all game elements including:
 * <ul>
 *   <li>The player character</li>
 *   <li>The tile map (level layout)</li>
 *   <li>Items and key fragments</li>
 *   <li>NPCs and other world objects</li>
 * </ul>
 *
 * It handles loading level data from JSON files, parsing tile definitions,
 * managing object interactions, and providing access to the game state.
 */
public class GameModel {
    private final Image backgroundImage = new Image("background_test.png");
    private final double characterScale = 0.4;
    private TileMap tileMap;
    private Player player;

    private String jsonTilesName;
    private String jsonLevelName;
    private String jsonTiles;
    private String jsonLevel;

    private int[][] gameMap;
    private Key key;
    private List<Item> worldItem;
    private Gate gate;

    private List<WorldObject> worldObjects;
    private List<NPC> worldNPC = new ArrayList<>();

    /**
     * Creates a new GameModel from the specified level file.
     * Loads and initializes all game elements based on the level data.
     *
     * @param levelFileName Name of the JSON level file to load
     */
    public GameModel(String levelFileName) {
        GameLogger.info("Creating GameModel from level file: " + levelFileName);
        this.jsonLevelName = levelFileName;
        this.jsonTilesName = "tiles.json";

        this.worldItem = new ArrayList<>();
        this.worldObjects = new ArrayList<>();
        this.worldNPC = new ArrayList<>();

        loadJsonLevel(this.jsonLevelName);
        parseJsonLevel(jsonLevelName);

        // Create a tile map
        this.tileMap = new TileMap(gameMap, 32, 32);
        Map<Integer, Tile> tileDefinitions = loadTileDefinition(this.jsonTilesName);
        this.tileMap.populateTileMap(tileDefinitions);
    }

    /**
     * Creates a new GameModel with the default level (level1.json).
     */
    public GameModel() {
        GameLogger.info("Creating GameModel with default level");
        this.jsonLevelName = "level1.json";
        this.jsonTilesName = "tiles.json";

        this.worldItem = new ArrayList<>();
        this.worldObjects = new ArrayList<>();
        this.worldNPC = new ArrayList<>();

        loadJsonLevel(this.jsonLevelName);
        parseJsonLevel(jsonLevelName);

        // Create a tile map
        this.tileMap = new TileMap(gameMap, 32, 32);
        Map<Integer, Tile> tileDefinitions = loadTileDefinition(this.jsonTilesName);
        this.tileMap.populateTileMap(tileDefinitions);
    }

    /**
     * Creates a new GameModel from a saved game state.
     * Restores the complete game state from the provided JSON object.
     *
     * @param savedState JSON object containing the saved game state
     */
    public GameModel(JSONObject savedState) {
        GameLogger.info("Creating GameModel from saved state");
        // Initialize basic attributes
        this.worldItem = new ArrayList<>();
        this.worldObjects = new ArrayList<>();
        this.worldNPC = new ArrayList<>();

        if (savedState.has("levelFileName")) {
            this.jsonLevelName = savedState.getString("levelFileName");
        } else {
            this.jsonLevelName = "test.json";
        }

        this.jsonTilesName = "tiles.json";

        this.gameMap = extractMap(savedState);
        createFinalKey(savedState);
        createPlayer(savedState);
        extractItems(savedState);
        extractObjects(savedState);
        extractAllNPC(savedState);

        this.tileMap = new TileMap(gameMap, 32, 32);
        Map<Integer, Tile> tileDefinitions = loadTileDefinition(this.jsonTilesName);
        this.tileMap.populateTileMap(tileDefinitions);

        updateAdditionalStates(savedState);
    }

    /**
     * Parses the JSON level data to extract game elements.
     *
     * @param jsonLevelName The name of the level file to parse
     */
    private void parseJsonLevel(String jsonLevelName) {
        // Parse the entire level JSON into component parts
        // This creates all game elements from the level configuration
        JSONObject levelObject = new JSONObject(jsonLevel);
        this.gameMap = extractMap(levelObject);
        createFinalKey(levelObject);
        createPlayer(levelObject);
        extractItems(levelObject);
        extractObjects(levelObject);
        extractAllNPC(levelObject);
    }

    /**
     * Creates the player character from level data.
     *
     * @param levelObject JSON object containing level data
     */
    private void createPlayer(JSONObject levelObject) {
        int x = 3;
        int y = 3;
        boolean setXY = false;

        try {
            // Extract player starting position from level data
            // This positions the player correctly when the level loads
            if (levelObject.has("playerStart")) {
                JSONObject playerStart = levelObject.getJSONObject("playerStart");

                x = playerStart.getInt("x");
                y = playerStart.getInt("y");

                // We found valid coordinates
                setXY = true;
            }
        } catch (Exception e) {
            GameLogger.exception("Error reading player start position", e);
        }

        if (setXY) {
            // Convert tile coordinates to pixel coordinates
            // Tiles are multiplied by tile size (32px) to get exact pixel position
            double pixelX = x * 32;
            double pixelY = y * 32;
            this.player = new Player(pixelX, pixelY, characterScale);
            GameLogger.info("Player created at position: (" + pixelX + "," + pixelY + ")");
        } else {
            // Default fallback position if no valid start position found
            this.player = new Player(120, 60, characterScale);
            GameLogger.warning("Using default player position (120,60) due to missing or invalid start position");
        }
    }

    /**
     * Extracts key fragment items from level data.
     *
     * @param levelObject JSON object containing level data
     */
    private void extractItems(JSONObject levelObject) {
        try {
            List<String> requiredFragments = new ArrayList<>();

            // Check if keyFragments array exists in the JSON
            if (levelObject.has("keyFragments")) {
                JSONArray fragments = levelObject.getJSONArray("keyFragments");
                GameLogger.info("Found " + fragments.length() + " key fragments in level data");

                // Process each key fragment and add to the world
                for (int i = 0; i < fragments.length(); i++) {
                    JSONObject fragmentData = fragments.getJSONObject(i);

                    // Get tile coordinates and convert to pixel positions
                    int tileX = fragmentData.getInt("x");
                    int tileY = fragmentData.getInt("y");

                    String fragmentId = fragmentData.getString("id");
                    requiredFragments.add(fragmentId);
                    String imageFileName = fragmentData.getString("image");

                    // Try to load the image from resources folder first, fall back to direct path
                    // This makes the game more resilient to different deployment environments
                    Image fragmentImage;
                    try {
                        URL imageUrl = getClass().getResource("/keyFragments/" + imageFileName);
                        if (imageUrl != null) {
                            fragmentImage = new Image(imageUrl.toExternalForm());
                        } else {
                            fragmentImage = new Image(imageFileName);
                        }
                    } catch (Exception e) {
                        GameLogger.error("Failed to load image: " + imageFileName);
                        fragmentImage = null;
                    }

                    double pixelX = tileX * 32;
                    double pixelY = tileY * 32;

                    KeyFragment keyFragment = new KeyFragment(pixelX, pixelY, "fragment_" + i, fragmentId,
                            fragmentImage, 1.0, true
                    );

                    // Set collected state based on saved game data if available
                    if (fragmentData.has("collected")) {
                        keyFragment.setCollected(fragmentData.getBoolean("collected"));
                    }

                    worldItem.add(keyFragment);
                    GameLogger.info("Added key fragment " + fragmentId + " at position (" + pixelX + "," + pixelY + ")");
                }
            }
            // Connect the required fragments to the key object
            // This defines which fragments need to be collected to craft the key
            if (this.key != null) {
                this.key.setRequiredFragments(requiredFragments);
                GameLogger.info("Set " + requiredFragments.size() + " required fragments for key: " +
                        String.join(", ", requiredFragments));
            }

        } catch (Exception e) {
            GameLogger.exception("Error loading key fragments", e);
        }
    }

    /**
     * Extracts world objects (spikes, gates, etc.) from level data.
     *
     * @param levelObject JSON object containing level data
     */
    private void extractObjects(JSONObject levelObject) {
        try {
            List<WorldObject> allObjects = new ArrayList<>();

            if (levelObject.has("worldObjects")){
                JSONArray objects = levelObject.getJSONArray("worldObjects");
                GameLogger.info("Found " + objects.length() + " world objects in level data");

                for (int i = 0; i < objects.length(); i++) {
                    JSONObject objectData = objects.getJSONObject(i);

                    // Extract object data and convert tile coordinates to pixels
                    int tileX = objectData.getInt("x");
                    int tileY = objectData.getInt("y");
                    String objectID = objectData.getString("id");
                    String imageFileName = objectData.getString("image");
                    String className = objectData.getString("class");
                    double scale = objectData.getInt("scale");

                    double pixelX = tileX * 32;
                    double pixelY = tileY * 32;

                    // Try to load the object image from resources folder
                    String imageName = "/worldObjects/" + imageFileName;
                    URL imageUrl = getClass().getResource(imageName);
                    Image image;

                    if (imageUrl != null) {
                        image = new Image(imageUrl.toExternalForm());
                    } else {
                        // Fall back to direct path if URL not found
                        image = new Image(imageName);
                    }

                    // Create the appropriate object based on its class type
                    // This factory pattern allows for different object types to be loaded
                    WorldObject worldObject = null;
                    switch (className) {
                        case "Spike":
                            worldObject = new Spike(pixelX, pixelY, "spike_" + objectID, image, scale);
                            break;

                        case "Gate":
                            // Gates have two images: closed and open states
                            String secondImageFileName = objectData.getString("openImage");
                            String secondImageName = "/worldObjects/" + secondImageFileName;

                            URL secondImageUrl = getClass().getResource(secondImageName);
                            Image secondImage;

                            if (secondImageUrl != null) {
                                secondImage = new Image(secondImageUrl.toExternalForm());
                            } else {
                                // Fall back to direct path if URL not found
                                secondImage = new Image(secondImageName);
                            }
                            worldObject = new Gate(pixelX, pixelY, "gate_" + objectID, image, secondImage, scale);
                            this.gate = (Gate) worldObject;
                            break;

                        default:
                            GameLogger.warning("Unknown object class: " + className);
                            continue;
                    }

                    if (worldObject != null) {
                        worldObjects.add(worldObject);
                        GameLogger.info("Added " + className + " at position (" + pixelX + "," + pixelY + ")");
                    }
                }
            }
        } catch (Exception e) {
            GameLogger.exception("Error loading world objects", e);
        }
    }

    /**
     * Extracts NPC characters from level data.
     *
     * @param levelObject JSON object containing level data
     */
    private void extractAllNPC(JSONObject levelObject) {
        try {
            // Check if NPC array exists in the JSON
            if (levelObject.has("NPC")) {
                JSONArray npcs = levelObject.getJSONArray("NPC");
                GameLogger.info("Found " + npcs.length() + " NPCs in level data");

                // Process each NPC in the array and add to the world
                for (int i = 0; i < npcs.length(); i++) {
                    JSONObject npcData = npcs.getJSONObject(i);

                    // Extract the NPC properties from JSON
                    int tileX = npcData.getInt("x");
                    int tileY = npcData.getInt("y");
                    String npcId = npcData.getString("id");
                    String imageFileName = npcData.getString("image");

                    // Convert tile coordinates to pixel coordinates
                    // This positions NPCs correctly in the world
                    double pixelX = tileX * 32;
                    double pixelY = tileY * 32;

                    // Load the NPC image from resources
                    String imagePath = "/NPC/" + imageFileName;
                    URL imageUrl = getClass().getResource(imagePath);
                    Image npcImage;

                    if (imageUrl != null) {
                        npcImage = new Image(imageUrl.toExternalForm());
                    } else {
                        npcImage = new Image(imagePath);
                    }

                    // Create a new NPC and add it to the world
                    NPC npc = new NPC(pixelX, pixelY, npcImage, 1.0, true);
                    worldNPC.add(npc);
                    GameLogger.info("Added NPC " + npcId + " at position (" + pixelX + "," + pixelY + ")");
                }
            }
        } catch (Exception e) {
            GameLogger.exception("Error loading NPCs", e);
        }
    }

    /**
     * Extracts key data from the level JSON and creates the key object.
     *
     * @param levelObject The JSON object containing the level data
     */
    private void createFinalKey(JSONObject levelObject) {
        try {
            // Default key values
            String keyId = "level_key";
            String keyImageName = "key.png";
            double x = 0;
            double y = 0;

            // Check if key object exists in the JSON
            if (levelObject.has("key")) {
                JSONObject keyData = levelObject.getJSONObject("key");

                // Extract key properties if they exist
                if (keyData.has("id")) {
                    keyId = keyData.getString("id");
                }

                if (keyData.has("image")) {
                    keyImageName = keyData.getString("image");
                }

                // Extract position if available
                if (keyData.has("x") && keyData.has("y")) {
                    x = keyData.getInt("x") * 32; // Convert tile to pixel coordinates
                    y = keyData.getInt("y") * 32;
                }
            }

            // Load the key image
            Image keyImage;
            try {
                URL imageUrl = getClass().getResource("/keys/" + keyImageName);
                if (imageUrl != null) {
                    keyImage = new Image(imageUrl.toExternalForm());
                } else {
                    keyImage = new Image(keyImageName);
                }
            } catch (Exception e) {
                GameLogger.error("Error loading key image: " + e.getMessage());
                keyImage = null;
            }

            // Create the key with basic properties
            this.key = new Key(x, y, "key_" + keyId, keyId, keyImage, 1.0, false);
            GameLogger.info("Created key with ID: " + keyId);
        } catch (Exception e) {
            GameLogger.exception("Error creating final key", e);
            this.key = new Key();
        }
    }

    /**
     * Extracts the map data from the level JSON.
     *
     * @param levelObject The JSON object containing the level data
     * @return 2D array representing the tile map
     */
    private int[][] extractMap(JSONObject levelObject) {
        int[][] gameMap;
        try {
            // Extract the 2D tile array representing the level's layout
            JSONArray jsonTilesArray = levelObject.getJSONArray("tiles");
            int rows = jsonTilesArray.length();
            int cols = jsonTilesArray.getJSONArray(0).length();
            gameMap = new int[rows][cols];

            // Convert JSON array structure into a 2D integer array
            // Each number represents a specific tile type defined in tiles.json
            for (int i = 0; i < rows; i++) {
                JSONArray rowArray = jsonTilesArray.getJSONArray(i);
                for (int j = 0; j < cols; j++) {
                    gameMap[i][j] = rowArray.getInt(j);
                }
            }
            GameLogger.info("Extracted map data: " + rows + "x" + cols + " tiles");
            return gameMap;
        } catch (Exception e) {
            GameLogger.exception("Error parsing map data", e);
            // Return small empty map as fallback in case of error
            return new int[10][10];
        }
    }

    /**
     * Crafts a key from collected fragments.
     * Makes the key visible and adds it to the world items if all fragments are collected.
     */
    public void craftKey() {
        if (key != null && key.hasAllFragments() && !key.isVisible()) {
            // Make the key visible once all fragments are collected
            key.setVisible(true);

            // Hide all key fragments in inventory when key is crafted
            // This visually indicates that fragments were used to craft the key
            for (Item item : player.getInventory()) {
                if (item instanceof KeyFragment) {
                    item.setVisible(false);
                }
            }

            // Position the key at the player's location so it appears to be crafted there
            double playerX = player.getX();
            double playerY = player.getY();
            key.setPosition(playerX, playerY);

            GameLogger.info("Key crafted successfully");

            // Add key to world items if not already present
            // This makes it available for pickup
            if (!worldItem.contains(key)) {
                worldItem.add(key);
                GameLogger.info("Key added to world items list");
            }
        } else {
            GameLogger.info("Key not crafted - missing conditions");
        }
    }

    /**
     * Loads the level data from a JSON file.
     *
     * @param levelFileName Name of the level file to load
     */
    private void loadJsonLevel(String levelFileName) {
        try {
            GameLogger.info("Loading level file: " + levelFileName);
            InputStream inputStream = getClass().getClassLoader().getResourceAsStream(levelFileName);

            if (inputStream == null) {
                GameLogger.error("Level file not found: " + levelFileName);
                return;
            }

            Scanner scanner = new Scanner(inputStream).useDelimiter("\\A");
            this.jsonLevel = scanner.hasNext() ? scanner.next() : "";
            GameLogger.info("Level file loaded successfully: " + levelFileName);
        } catch (Exception e) {
            GameLogger.exception("Error loading level file: " + levelFileName, e);
        }
    }

    /**
     * Creates tile definitions from a JSON file.
     *
     * @param tileFileName Name of the tile definition file
     * @return A map of tile IDs to Tile objects
     */
    private Map<Integer, Tile> loadTileDefinition(String tileFileName) {
        Map<Integer, Tile> tileDefinitions = new HashMap<>();

        try {
            GameLogger.info("Loading tile definitions from: " + tileFileName);
            InputStream inputStream = getClass().getClassLoader().getResourceAsStream(tileFileName);

            if (inputStream == null) {
                GameLogger.warning("Tile definition file not found: " + tileFileName + ", using default definitions");
                return loadDefaultTileDefinition();
            }

            Scanner scanner = new Scanner(inputStream).useDelimiter("\\A");
            String tilesJson = scanner.hasNext() ? scanner.next() : "";
            JSONObject tilesObject = new JSONObject(tilesJson);

            // Process each tile definition from the JSON
            // The key is the tile ID, and the value contains properties like solidity, deadliness, etc.
            for (String key : tilesObject.keySet()) {
                try {
                    int id = Integer.parseInt(key);
                    JSONObject tileData = tilesObject.getJSONObject(key);
                    boolean solid = tileData.getBoolean("solid");
                    boolean deadly = tileData.getBoolean("deadly");

                    String imageName = tileData.getString("image");

                    // Handle subfolder structure for better organization of tile images
                    if (tileData.has("imageFolder")) {
                        String folder = tileData.getString("imageFolder");
                        imageName = folder + "/" + imageName;
                    }

                    // Try to load the image using ClassLoader first for more flexible deployment
                    URL imageUrl = getClass().getResource(imageName);
                    Image image;

                    if (imageUrl != null) {
                        image = new Image(imageUrl.toExternalForm());
                    } else {
                        image = new Image(imageName);
                    }

                    // Create tile with appropriate properties
                    // Some tiles have special behavior like sliding (ice tiles)
                    Tile newTile;
                    boolean sliding = false;
                    if (tileData.has("sliding")) {
                        sliding = tileData.getBoolean("sliding");
                        newTile = new Tile(id, image, solid, deadly, sliding);
                    } else {
                        newTile = new Tile(id, image, solid, deadly);
                    }

                    tileDefinitions.put(id, newTile);
                    GameLogger.info("Loaded tile ID " + id + " with image: " + imageName);
                } catch (Exception e) {
                    GameLogger.error("Error loading tile ID " + key + ": " + e.getMessage());
                }
            }
            scanner.close();
            GameLogger.info("Loaded " + tileDefinitions.size() + " tile definitions");

        } catch (Exception e) {
            GameLogger.exception("Error loading tile definitions", e);
            return loadDefaultTileDefinition();
        }

        return tileDefinitions;
    }

    /**
     * Creates default tile definitions when tile file cannot be loaded.
     *
     * @return A map of tile IDs to default Tile objects
     */
    private Map<Integer, Tile> loadDefaultTileDefinition() {
        GameLogger.warning("Using default tile definitions");
        Map<Integer, Tile> tileDefinitions = new HashMap<>();
        Image image1 = new Image("grass.png");
        Image image2 = new Image("dirt.png");
        Image image3 = new Image("dirt.png");

        Tile Tile1 = new Tile(0,image1, true, false);
        Tile Tile2 = new Tile(1,image2, false, true);
        Tile Tile3 = new Tile(2,image3, false, false);

        tileDefinitions.put(0, Tile1);
        tileDefinitions.put(1, Tile2);
        tileDefinitions.put(2, Tile3);

        return tileDefinitions;
    }

    /**
     * Gets the tile map.
     *
     * @return The current TileMap object
     */
    public TileMap getTileMap() {
        return tileMap;
    }

    /**
     * Gets the player character.
     *
     * @return The player object
     */
    public Player getPlayer() {
        return player;
    }

    /**
     * Gets the background image.
     *
     * @return The background image
     */
    public Image getBackgroundImage() {
        return backgroundImage;
    }

    /**
     * Gets the player character scale.
     *
     * @return The character scale factor
     */
    public double getCharacterScale() {
        return characterScale;
    }

    /**
     * Gets the background width.
     *
     * @return Width of the background image
     */
    public double getBackgroundWidth() {
        return backgroundImage.getWidth();
    }

    /**
     * Gets the background height.
     *
     * @return Height of the background image
     */
    public double getBackgroundHeight() {
        return backgroundImage.getHeight();
    }

    /**
     * Gets the key object.
     *
     * @return The current key
     */
    public Key getKey() {
        return key;
    }

    /**
     * Gets the list of required fragment IDs to craft the key.
     *
     * @return List of fragment IDs required for the key
     */
    public List<String> getRequiredKeyFragments() {
        if (key != null) {
            return key.getRequiredFragmentIds();
        }
        return new ArrayList<>();
    }

    /**
     * Gets all items in the world.
     *
     * @return List of all items
     */
    public List<Item> getWorldItem() {
        return new ArrayList<>(worldItem);
    }

    /**
     * Gets all world objects.
     *
     * @return List of all world objects
     */
    public List<WorldObject> getWorldObjects() {
        return new ArrayList<>(worldObjects);
    }

    /**
     * Gets all NPCs in the world.
     *
     * @return List of all NPCs
     */
    public List<NPC> getWorldNPC() {
        return new ArrayList<>(worldNPC);
    }

    /**
     * Gets all key fragments from the world items.
     *
     * @return List of all key fragments
     */
    public List<KeyFragment> getKeyFragments() {
        List<KeyFragment> fragments = new ArrayList<>();
        for (Item item : worldItem) {
            if (item instanceof KeyFragment) {
                fragments.add((KeyFragment) item);
            }
        }
        return fragments;
    }

    /**
     * Gets the gate object.
     *
     * @return The level's gate
     */
    public Gate getGate() {
        return this.gate;
    }

    /**
     * Exports the current game state to a JSON object.
     *
     * @param elapsedSeconds The elapsed game time in seconds
     * @return JSON object containing the complete game state
     */
    public JSONObject exportCurrentState(int elapsedSeconds) {
        GameLogger.info("Exporting current game state");
        JSONObject state = new JSONObject();

        // Store level file name for later loading
        state.put("levelFileName", this.jsonLevelName);

        // Store basic level dimensions and timing information
        state.put("width", tileMap.getWidth());
        state.put("height", tileMap.getHeight());
        state.put("tileSize", tileMap.getTileHeight());
        state.put("elapsedSeconds", elapsedSeconds);

        // Store player position and convert to tile coordinates for consistent saving
        JSONObject playerStart = new JSONObject();
        playerStart.put("x", (int)(player.getX() / tileMap.getTileWidth()));
        playerStart.put("y", (int)(player.getY() / tileMap.getTileHeight()));
        state.put("playerStart", playerStart);

        // Save player state including lives, inventory, and other properties
        JSONObject playerState = new JSONObject();
        playerState.put("lives", player.getLives());
        playerState.put("hasCompleteKey", player.hasCompleteKey());
        playerState.put("facingRight", player.isFacingRight());
        playerState.put("isCrouching", player.isCrouching());
        playerState.put("isSliding", player.isSliding());
        playerState.put("isJumping", player.isJumping());
        playerState.put("isFalling", player.isFalling());

        // Store player inventory as an array of item IDs
        JSONArray inventoryArray = new JSONArray();
        for (Item item : player.getInventory()) {
            inventoryArray.put(item.getId());
        }
        playerState.put("inventory", inventoryArray);

        state.put("player", playerState);

        // Save key state in a format similar to level file for consistency
        JSONObject keyObj = new JSONObject();
        keyObj.put("id", key.getKeyId());
        keyObj.put("image", "key_1.png");

        keyObj.put("pixelX", key.getX());
        keyObj.put("pixelY", key.getY());
        keyObj.put("collected", key.isCollected());

        JSONArray requiredFragments = new JSONArray();
        for (String fragmentId : key.getRequiredFragmentIds()) {
            requiredFragments.put(fragmentId);
        }
        keyObj.put("requiredFragments", requiredFragments);
        keyObj.put("hasAllFragments", key.hasAllFragments());
        keyObj.put("visible", key.isVisible());
        keyObj.put("crafted", key.hasAllFragments() && key.isVisible());

        state.put("key", keyObj);

        // Export all key fragments with their states (collected or not)
        JSONArray keyFragmentsArray = new JSONArray();
        for (Item item : worldItem) {
            if (item instanceof KeyFragment) {
                KeyFragment fragment = (KeyFragment) item;
                JSONObject fragmentObj = new JSONObject();
                fragmentObj.put("x", (int)(fragment.getX() / tileMap.getTileWidth()));
                fragmentObj.put("y", (int)(fragment.getY() / tileMap.getTileHeight()));
                fragmentObj.put("id", fragment.getFragmentId());
                fragmentObj.put("image", "key_fragment_" + fragment.getFragmentId().replace("fragment", "") + ".png");
                fragmentObj.put("collected", fragment.isCollected());
                keyFragmentsArray.put(fragmentObj);
            }
        }
        state.put("keyFragments", keyFragmentsArray);

        // Export NPCs with their current positions and states
        JSONArray npcArray = new JSONArray();
        for (NPC npc : worldNPC) {
            if (npc.isAlive()) {
                JSONObject npcObj = new JSONObject();
                npcObj.put("x", (int)(npc.getX() / tileMap.getTileWidth()));
                npcObj.put("y", (int)(npc.getY() / tileMap.getTileHeight()));
                npcObj.put("id", "NPC_" + npcArray.length());
                npcObj.put("image", "zombie.png");
                npcObj.put("isMovingRight", npc.isMovingRight());
                npcArray.put(npcObj);
            }
        }
        state.put("NPC", npcArray);

        // Export world objects (gates, spikes) with their current states
        JSONArray objectsArray = new JSONArray();
        for (WorldObject obj : worldObjects) {
            JSONObject objJson = new JSONObject();
            objJson.put("x", (int)(obj.getX() / tileMap.getTileWidth()));
            objJson.put("y", (int)(obj.getY() / tileMap.getTileHeight()));
            objJson.put("id", obj.getId().replace("spike_", "").replace("gate_", ""));
            objJson.put("scale", 1);

            // Store specialized object properties based on type
            if (obj instanceof Gate) {
                objJson.put("class", "Gate");
                objJson.put("image", "gate.png");
                objJson.put("openImage", "open_gate.png");
                objJson.put("closed", ((Gate)obj).getClosed());
            } else if (obj instanceof Spike) {
                objJson.put("class", "Spike");
                objJson.put("image", "spike.png");
                objJson.put("active", ((Spike)obj).isActive());
            }

            objectsArray.put(objJson);
        }
        state.put("worldObjects", objectsArray);

        // Export the complete tile map
        state.put("tiles", new JSONArray(tileMap.getMapData()));

        GameLogger.info("Game state exported successfully");
        return state;
    }

    /**
     * Gets the level file name.
     *
     * @return Name of the current level file
     */
    public String getJsonLevelName() {
        return this.jsonLevelName;
    }

    /**
     * Updates additional game state from a saved state object.
     * Applies saved states to player, items, gate, etc.
     *
     * @param savedState The saved game state to apply
     */
    private void updateAdditionalStates(JSONObject savedState) {
        GameLogger.info("Updating additional game states from saved state");
        if (savedState.has("player") && player != null) {
            JSONObject playerState = savedState.getJSONObject("player");

            if (playerState.has("lives")) {
                player.setLives(playerState.getInt("lives"));
            }

            if (playerState.has("hasCompleteKey")) {
                player.setHaveCompleteKey(playerState.getBoolean("hasCompleteKey"));
            }

            if (playerState.has("facingRight")) {
                player.setFacingRight(playerState.getBoolean("facingRight"));
            }

            // In updateAdditionalStates method
            if (playerState.has("inventory")) {
                JSONArray inventoryArray = playerState.getJSONArray("inventory");
                GameLogger.info("Restoring " + inventoryArray.length() + " inventory items");

                for (int i = 0; i < inventoryArray.length(); i++) {
                    String itemId = inventoryArray.getString(i);

                    // For each item in the player's inventory
                    for (Item item : worldItem) {
                        if (item.getId().equals(itemId)) {
                            player.pickupItem(item);
                            item.setCollected(true);
                            break;
                        }
                    }
                }

                // Ensure all player fragments are properly marked as collected
                for (Item inventoryItem : player.getInventory()) {
                    if (inventoryItem instanceof KeyFragment) {
                        KeyFragment playerFragment = (KeyFragment) inventoryItem;
                        for (Item worldItem : this.worldItem) {
                            if (worldItem instanceof KeyFragment) {
                                KeyFragment worldFragment = (KeyFragment) worldItem;
                                if (worldFragment.getFragmentId().equals(playerFragment.getFragmentId())) {
                                    worldFragment.setCollected(true);
                                }
                            }
                        }
                    }
                }
            }
        }

        // Update key state
        if (savedState.has("key") && key != null) {
            JSONObject keyData = savedState.getJSONObject("key");
            GameLogger.info("Restoring key state");

            if (keyData.has("hasAllFragments")) {
                key.setHasAllFragments(keyData.getBoolean("hasAllFragments"));
            }

            if (keyData.has("visible")) {
                key.setVisible(keyData.getBoolean("visible"));
            }

            boolean crafted = keyData.optBoolean("crafted", false);
            if (crafted) {
                for (Item item : player.getInventory()) {
                    if (item instanceof KeyFragment) {
                        item.setVisible(false);
                    }
                }

                if (keyData.has("pixelX") && keyData.has("pixelY")) {
                    double pixelX = keyData.getDouble("pixelX");
                    double pixelY = keyData.getDouble("pixelY");
                    key.setPosition(pixelX, pixelY);
                }

                boolean keyCollected = keyData.optBoolean("collected", false);
                key.setCollected(keyCollected);

                if (!worldItem.contains(key) && !keyCollected) {
                    worldItem.add(key);
                } else if (keyCollected) {
                    player.pickupItem(key);
                }
            }
        }

        // Update gate state
        for (WorldObject obj : worldObjects) {
            if (obj instanceof Gate) {
                Gate gate = (Gate) obj;
                String gateId = obj.getId();

                // Find the corresponding gate in savedState
                if (savedState.has("worldObjects")) {
                    JSONArray objects = savedState.getJSONArray("worldObjects");
                    for (int i = 0; i < objects.length(); i++) {
                        JSONObject objData = objects.getJSONObject(i);
                        if (objData.has("class") && objData.getString("class").equals("Gate")
                                && objData.has("id") && ("gate_" + objData.getString("id")).equals(gateId)) {
                            if (objData.has("closed")) {
                                boolean closed = objData.getBoolean("closed");
                                if (!closed) {
                                    gate.openGate();
                                    GameLogger.info("Gate " + gateId + " restored to open state");
                                }
                            }
                            break;
                        }
                    }
                }
            }
        }
        GameLogger.info("Game state restoration completed successfully");
    }
}