
package cz.cvut.fel.pjv.keyquest_gameengine.Model;

import javafx.scene.image.Image;
import org.json.JSONArray;
import org.json.JSONObject;

import javax.swing.*;
import java.io.InputStream;
import java.util.*;

public class GameModel {
    private final Image backgroundImage = new Image("background_test.png");
    private final Image characterImage = new Image("bandana.png");
    private final double characterScale = 2;
    private TileMap tileMap;
    private Player player;

    private String jsonTilesName;
    private String jsonLevelName;
    private String jsonTiles;
    private String jsonLevel;

    private int[][] gameMap;

    private List<Item> worldItem;

    public GameModel() {
        this.jsonLevelName = "test.json";
        this.jsonTilesName = "tiles.json";

        this.worldItem = new ArrayList<>();

        loadJsonLevel(this.jsonLevelName);
        parseJsonLevel(jsonLevelName);

        // Create a tile map
        this.tileMap = new TileMap(gameMap, 32, 32);
        Map<Integer, Tile> tileDefinitions = loadTileDefinition(this.jsonTilesName);
        this.tileMap.populateTileMap(tileDefinitions);

        loadItemsFromLevel();
    }

    private void parseJsonLevel(String jsonLevelName) {
        JSONObject levelObject = new JSONObject(jsonLevel);
        this.gameMap = extractMap(levelObject);
        extractItems(levelObject);
        createPlayer(levelObject);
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
            this.player = new Player(pixelX, pixelY, characterImage, characterScale);
        } else {
            this.player = new Player(120, 60, characterImage, characterScale);
        }
    }

    private void extractItems(JSONObject levelObject) {
        try {
            // Check if keyFragments array exists in the JSON
            if (levelObject.has("keyFragments")) {
                JSONArray fragments = levelObject.getJSONArray("keyFragments");

                // Process each key fragment
                for (int i = 0; i < fragments.length(); i++) {
                    JSONObject fragmentData = fragments.getJSONObject(i);

                    int tileX = fragmentData.getInt("x");
                    int tileY = fragmentData.getInt("y");
                    String fragmentId = fragmentData.getString("id");
                    Image fragmentImage = new Image(fragmentId + ".png");

                    double pixelX = tileX * 32;
                    double pixelY = tileY * 32;

                    KeyFragment keyFragment = new KeyFragment(pixelX, pixelY, "fragment_" + i, fragmentId,
                            fragmentImage, 1.0
                    );

                    worldItem.add(keyFragment);
                }
            }
        } catch (Exception e) {
            System.err.println("Error loading key fragments: " + e.getMessage());
            e.printStackTrace();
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
                int id = Integer.parseInt(key);
                JSONObject tileData = tilesObject.getJSONObject(key);

                String imageName = tileData.getString("image");
                boolean solid = tileData.getBoolean("solid");
                boolean deadly = tileData.getBoolean("deadly");

                Image image = new Image(imageName);
                Tile newTile = new Tile(id, image, solid, deadly);
                tileDefinitions.put(id, newTile);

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

    private void loadItemsFromLevel() {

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

    public Image getCharacterImage() {
        return characterImage;
    }

    public double getCharacterScale() {
        return characterScale;
    }

    public double getBackgroundWidth() {
        return backgroundImage.getWidth();
    }

    public double getBackgroundHeight() {
        return backgroundImage.getHeight();
    }

    public double getCharacterWidth() {
        return characterImage.getWidth() * characterScale;
    }

    public double getCharacterHeight() {
        return characterImage.getHeight() * characterScale;
    }

}