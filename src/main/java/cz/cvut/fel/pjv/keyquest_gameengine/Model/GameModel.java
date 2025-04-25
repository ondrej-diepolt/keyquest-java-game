
package cz.cvut.fel.pjv.keyquest_gameengine.Model;

import javafx.scene.image.Image;
import org.json.JSONArray;
import org.json.JSONObject;
import java.net.URL;

import java.io.InputStream;
import java.util.*;

public class GameModel {
    private final Image backgroundImage = new Image("background_test.png");
//    private final Image characterImage = new Image("idle_1.png");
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

    public GameModel(String levelFileName) {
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

    public GameModel() {
        this.jsonLevelName = "test.json";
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

    public GameModel(JSONObject savedState) {
        // Inicializujeme základní atributy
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

    private void parseJsonLevel(String jsonLevelName) {
        JSONObject levelObject = new JSONObject(jsonLevel);
        this.gameMap = extractMap(levelObject);
        createFinalKey(levelObject);
        createPlayer(levelObject);
        extractItems(levelObject);
        extractObjects(levelObject);
        extractAllNPC(levelObject);

    }

    private void createPlayer(JSONObject levelObject) {
        int x = 3;
        int y = 3;
        boolean setXY = false;

        try {
            // Check if playerStart exists in the JSON
            if (levelObject.has("playerStart")) {
                JSONObject playerStart = levelObject.getJSONObject("playerStart");

                x = playerStart.getInt("x");
                y = playerStart.getInt("y");

                // We found valid coordinates
                setXY = true;
            }
        } catch (Exception e) {
            System.err.println("Error reading player start position: " + e.getMessage());
            e.printStackTrace();
        }

        if (setXY) {
            double pixelX = x * 32;
            double pixelY = y * 32;
            this.player = new Player(pixelX, pixelY, characterScale);
        } else {
            this.player = new Player(120, 60, characterScale);
        }
    }

    private void extractItems(JSONObject levelObject) {
        try {
            List<String> requiredFragments = new ArrayList<>();

            // Check if keyFragments array exists in the JSON
            if (levelObject.has("keyFragments")) {
                JSONArray fragments = levelObject.getJSONArray("keyFragments");

                // Process each key fragment
                for (int i = 0; i < fragments.length(); i++) {
                    JSONObject fragmentData = fragments.getJSONObject(i);

                    int tileX = fragmentData.getInt("x");
                    int tileY = fragmentData.getInt("y");

                    String fragmentId = fragmentData.getString("id");
                    requiredFragments.add(fragmentId);
                    String imageFileName = fragmentData.getString("image");
                    Image fragmentImage;
                    try {
                        URL imageUrl = getClass().getResource("/keyFragments/" + imageFileName);
                        if (imageUrl != null) {
                            fragmentImage = new Image(imageUrl.toExternalForm());
                        } else {
                            fragmentImage = new Image(imageFileName);
                        }
                    } catch (Exception e) {
                        System.err.println("Failed to load image: " + imageFileName);
                        fragmentImage = null;
                    }

                    double pixelX = tileX * 32;
                    double pixelY = tileY * 32;

                    KeyFragment keyFragment = new KeyFragment(pixelX, pixelY, "fragment_" + i, fragmentId,
                            fragmentImage, 1.0, true
                    );

                    if (fragmentData.has("collected")) {
                        keyFragment.setCollected(fragmentData.getBoolean("collected"));
                    }

                    worldItem.add(keyFragment);
                }
            }
            if (this.key != null) {
                this.key.setRequiredFragments(requiredFragments);
            }

        } catch (Exception e) {
            System.err.println("Error loading key fragments: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void extractObjects(JSONObject levelObject) {
        try {
            List<WorldObject> allObjects = new ArrayList<>();

            if (levelObject.has("worldObjects")){
                JSONArray objects = levelObject.getJSONArray("worldObjects");

                for (int i = 0; i < objects.length(); i++) {
                    JSONObject objectData = objects.getJSONObject(i);

                    int tileX = objectData.getInt("x");
                    int tileY = objectData.getInt("y");
                    String objectID = objectData.getString("id");
                    String imageFileName = objectData.getString("image");
                    String className = objectData.getString("class");
                    double scale = objectData.getInt("scale");

                    double pixelX = tileX * 32;
                    double pixelY = tileY * 32;

                    String imageName = "/worldObjects/" + imageFileName;

                    URL imageUrl = getClass().getResource(imageName);
                    Image image;

                    if (imageUrl != null) {
                        image = new Image(imageUrl.toExternalForm());
                    } else {
                        // Fall back to direct path if URL not found
                        image = new Image(imageName);
                    }

                    WorldObject worldObject = null;
                    switch (className) {
                        case "Spike":
                            worldObject = new Spike(pixelX, pixelY, "spike_" + objectID, image, scale);
                            break;

                        case "Gate":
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
                            System.err.println("Unknown object class: " + className);
                            continue;
                    }

                    if (worldObject != null) {
                        worldObjects.add(worldObject);
                        System.out.println("Added " + className + " at position (" + pixelX + "," + pixelY + ")");
                    }


                }

            }
        } catch (Exception e) {
            System.err.println("Error loading world objects: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void extractAllNPC(JSONObject levelObject) {
        try {
            // Check if NPC array exists in the JSON
            if (levelObject.has("NPC")) {
                JSONArray npcs = levelObject.getJSONArray("NPC");

                // Process each NPC in the array
                for (int i = 0; i < npcs.length(); i++) {
                    JSONObject npcData = npcs.getJSONObject(i);

                    // Extract the NPC properties from JSON
                    int tileX = npcData.getInt("x");
                    int tileY = npcData.getInt("y");
                    String npcId = npcData.getString("id");
                    String imageFileName = npcData.getString("image");

                    // Convert tile coordinates to pixel coordinates
                    double pixelX = tileX * 32;
                    double pixelY = tileY * 32;

                    // Load the NPC image
                    String imagePath = "/NPC/" + imageFileName;

                    URL imageUrl = getClass().getResource(imagePath);
                    Image npcImage;

                    if (imageUrl != null) {
                        npcImage = new Image(imageUrl.toExternalForm());
                    } else {
                        npcImage = new Image(imagePath);
                    }

                    NPC npc = new NPC(pixelX, pixelY, npcImage, 1.0, true);

                    worldNPC.add(npc);
                    System.out.println("Added NPC " + npcId + " at position (" + pixelX + "," + pixelY + ")");
                }
            }
        } catch (Exception e) {
            System.err.println("Error loading NPCs: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Extracts key data from the level JSON and creates the key object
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
                System.err.println("Error loading key image: " + e.getMessage());
                keyImage = null;
            }

            // Create the key with basic properties
            this.key = new Key(x, y, "key_" + keyId, keyId, keyImage, 1.0, false);


        } catch (Exception e) {
            System.err.println("Error creating final key: " + e.getMessage());
            e.printStackTrace();
            this.key = new Key();
        }
    }

    private int[][] extractMap(JSONObject levelObject) {
        int[][] gameMap;
        try {
            JSONArray jsonTilesArray = levelObject.getJSONArray("tiles");
            int rows = jsonTilesArray.length();
            int cols = jsonTilesArray.getJSONArray(0).length();
            gameMap = new int[rows][cols];

            for (int i = 0; i < rows; i++) {
                JSONArray rowArray = jsonTilesArray.getJSONArray(i);
                for (int j = 0; j < cols; j++) {
                    gameMap[i][j] = rowArray.getInt(j);
                }
            }
            return gameMap;
        } catch (Exception e) {
            System.err.println("Error parsing map data: " + e.getMessage());
            e.printStackTrace();
            return new int[10][10];
        }
    }

    public void craftKey() {
        if (key != null && key.hasAllFragments() && !key.isVisible()) {
            key.setVisible(true);

            for (Item item : player.getInventory()) {
                if (item instanceof KeyFragment) {
                    item.setVisible(false);
                }
            }

            double playerX = player.getX();
            double playerY = player.getY();
            key.setPosition(playerX, playerY);

            System.out.println("Key crafted");

            if (!worldItem.contains(key)) {
                worldItem.add(key);
                System.out.println("Key added to world items list");
            }
        } else {
            System.out.println("Key not crafted");
        }
    }

    private void loadJsonLevel(String levelFileName) {
        try {
            InputStream inputStream = getClass().getClassLoader().getResourceAsStream(levelFileName);

            if (inputStream == null) {
                System.err.println("level1.json not found");
                return;
            }

            Scanner scanner = new Scanner(inputStream).useDelimiter("\\A");
            this.jsonLevel = scanner.hasNext() ? scanner.next() : "";
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    /**
     * Creates tile definitions from file
     * @return A map of tile IDs to Tile objects
     */
    private Map<Integer, Tile> loadTileDefinition(String tileFileName) {
        Map<Integer, Tile> tileDefinitions = new HashMap<>();

        try {
            InputStream inputStream = getClass().getClassLoader().getResourceAsStream(tileFileName);

            if (inputStream == null) {
                return loadDefaultTileDefinition();
            }

            Scanner scanner = new Scanner(inputStream).useDelimiter("\\A");
            String tilesJson = scanner.hasNext() ? scanner.next() : "";
            JSONObject tilesObject = new JSONObject(tilesJson);

            for (String key : tilesObject.keySet()) {
                try {
                    int id = Integer.parseInt(key);
                    JSONObject tileData = tilesObject.getJSONObject(key);
                    boolean solid = tileData.getBoolean("solid");
                    boolean deadly = tileData.getBoolean("deadly");

                    String imageName = tileData.getString("image");

                    // Check if imageFolder field exists
                    if (tileData.has("imageFolder")) {
                        String folder = tileData.getString("imageFolder");
                        imageName = folder + "/" + imageName;
                    }

                    // Try to load the image using ClassLoader first
                    URL imageUrl = getClass().getResource(imageName);
                    Image image;

                    if (imageUrl != null) {
                        image = new Image(imageUrl.toExternalForm());
                    } else {
                        image = new Image(imageName);
                    }

                    Tile newTile;
                    boolean sliding = false;
                    if (tileData.has("sliding")) {
                        sliding = tileData.getBoolean("sliding");
                        newTile = new Tile(id, image, solid, deadly, sliding);
                    } else {
                        newTile = new Tile(id, image, solid, deadly);
                    }

                    tileDefinitions.put(id, newTile);  // Now newTile is in scope
                    System.out.println("Loaded tile ID " + id + " with image: " + imageName);
                } catch (Exception e) {
                    System.err.println("Error loading tile ID " + key + ": " + e.getMessage());
                }
            }
            scanner.close();

        } catch (Exception e) {
            e.printStackTrace();
            return loadDefaultTileDefinition();
        }

        return tileDefinitions;
    }

    /**
     * Creates default tile definitions
     * @return A map of tile IDs to Tile objects
     */
    private Map<Integer, Tile> loadDefaultTileDefinition() {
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

    public TileMap getTileMap() {
        return tileMap;
    }

    public Player getPlayer() {
        return player;
    }

    public Image getBackgroundImage() {
        return backgroundImage;
    }

//    public Image getCharacterImage() {
//        return characterImage;
//    }

    public double getCharacterScale() {
        return characterScale;
    }

    public double getBackgroundWidth() {
        return backgroundImage.getWidth();
    }

    public double getBackgroundHeight() {
        return backgroundImage.getHeight();
    }

//    public double getCharacterWidth() {
//        return characterImage.getWidth() * characterScale;
//    }
//
//    public double getCharacterHeight() {
//        return characterImage.getHeight() * characterScale;
//    }

    public Key getKey() {
        return key;
    }

    /**
     * Get the list of required fragment IDs to craft the key
     * @return List of fragment IDs required for the key
     */
    public List<String> getRequiredKeyFragments() {
        if (key != null) {
            return key.getRequiredFragmentIds();
        }
        return new ArrayList<>();
    }

    public List<Item> getWorldItem() {
        return new ArrayList<>(worldItem);
    }

    public List<WorldObject> getWorldObjects() {
        return new ArrayList<>(worldObjects);
    }

    public List<NPC> getWorldNPC() {
        return new ArrayList<>(worldNPC);
    }

    /**
     * Get all KeyFragment objects from the world items
     * @return List of all key fragments in the level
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

    public Gate getGate() {
        return this.gate;
    }

    public JSONObject exportCurrentState(int elapsedSeconds) {
        JSONObject state = new JSONObject();

        state.put("levelFileName", this.jsonLevelName);

        state.put("width", tileMap.getWidth());
        state.put("height", tileMap.getHeight());
        state.put("tileSize", tileMap.getTileHeight());
        state.put("elapsedSeconds", elapsedSeconds);

        JSONObject playerStart = new JSONObject();
        playerStart.put("x", (int)(player.getX() / tileMap.getTileWidth()));
        playerStart.put("y", (int)(player.getY() / tileMap.getTileHeight()));
        state.put("playerStart", playerStart);

        JSONObject playerState = new JSONObject();
        playerState.put("lives", player.getLives());
        playerState.put("hasCompleteKey", player.hasCompleteKey());
        playerState.put("facingRight", player.isFacingRight());
        playerState.put("isCrouching", player.isCrouching());
        playerState.put("isSliding", player.isSliding());
        playerState.put("isJumping", player.isJumping());
        playerState.put("isFalling", player.isFalling());

        JSONArray inventoryArray = new JSONArray();
        for (Item item : player.getInventory()) {
            inventoryArray.put(item.getId());
        }
        playerState.put("inventory", inventoryArray);

        state.put("player", playerState);

        // Stav klíče - strukturován jako v původním JSON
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

        JSONArray keyFragmentsArray = new JSONArray();
        for (Item item : worldItem) {
            if (item instanceof KeyFragment) {
                KeyFragment fragment = (KeyFragment) item;
                JSONObject fragmentObj = new JSONObject();
                fragmentObj.put("x", (int)(fragment.getX() / tileMap.getTileWidth()));
                fragmentObj.put("y", (int)(fragment.getY() / tileMap.getTileHeight()));
                fragmentObj.put("id", fragment.getFragmentId());
                fragmentObj.put("image", "key_fragment_" + fragment.getFragmentId().replace("fragment", "") + ".png");
                keyFragmentsArray.put(fragmentObj);
            }
        }
        state.put("keyFragments", keyFragmentsArray);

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

        // Světové objekty - strukturováno jako v původním JSON
        JSONArray objectsArray = new JSONArray();
        for (WorldObject obj : worldObjects) {
            JSONObject objJson = new JSONObject();
            objJson.put("x", (int)(obj.getX() / tileMap.getTileWidth()));
            objJson.put("y", (int)(obj.getY() / tileMap.getTileHeight()));
            objJson.put("id", obj.getId().replace("spike_", "").replace("gate_", ""));
            objJson.put("scale", 1);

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

        state.put("tiles", new JSONArray(tileMap.getMapData()));

        return state;
    }
    public String getJsonLevelName() {
        return this.jsonLevelName;
    }

    private void updateAdditionalStates(JSONObject savedState) {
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

            // V metodě updateAdditionalStates()
            if (playerState.has("inventory")) {
                JSONArray inventoryArray = playerState.getJSONArray("inventory");

                for (int i = 0; i < inventoryArray.length(); i++) {
                    String itemId = inventoryArray.getString(i);

                    // Pro každý předmět v inventáři hráče
                    for (Item item : worldItem) {
                        if (item.getId().equals(itemId)) {
                            player.pickupItem(item);
                            item.setCollected(true);
                            break;
                        }
                    }
                }

                // Zajisti, aby všechny fragmenty hráče byly správně označeny jako sebrané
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

        // Aktualizujeme stav klíče
        if (savedState.has("key") && key != null) {
            JSONObject keyData = savedState.getJSONObject("key");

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

        // Aktualizujeme stav brány
        for (WorldObject obj : worldObjects) {
            if (obj instanceof Gate) {
                Gate gate = (Gate) obj;
                String gateId = obj.getId();

                // Najdeme odpovídající bránu v savedState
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
                                }
                            }
                            break;
                        }
                    }
                }
            }
        }






    }

}