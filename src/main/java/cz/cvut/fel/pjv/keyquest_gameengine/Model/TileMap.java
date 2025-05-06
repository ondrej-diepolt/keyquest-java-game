package cz.cvut.fel.pjv.keyquest_gameengine.Model;


import cz.cvut.fel.pjv.keyquest_gameengine.Logging.GameLogger;

/**
 * Represents a 2D grid of tiles for the game world
 */
public class TileMap {
    // Map dimensions
    private int width;
    private int height;

    // Tile dimensions in pixels
    private int tileWidth;
    private int tileHeight;

    // The map data - stores Tiles
    private int[][] intMap;
    private Tile[][] tileMap;

    /**
     * Creates a new tile map from an integer matrix
     *
     * @param tiles 2D array of tile IDs from level data
     * @param tileWidth Width of each tile in pixels
     * @param tileHeight Height of each tile in pixels
     */
    public TileMap(int[][] tiles, int tileWidth, int tileHeight) {
        this.intMap = tiles;

        if (tiles != null && tiles.length > 0) {
            this.height = tiles.length;
            this.width = tiles[0].length;
        } else {
            this.width = 0;
            this.height = 0;
        }

        // Set tile dimensions of 1 tile
        this.tileWidth = tileWidth;
        this.tileHeight = tileHeight;

        this.tileMap = new Tile[height][width];
    }

    /**
     * Converts the integer map to a tile map using a map of tile definitions
     *
     * @param tileDefinitions Map linking tile IDs to actual Tile objects
     */
    public void populateTileMap(java.util.Map<Integer, Tile> tileDefinitions) {
        if (intMap == null || tileDefinitions == null) {
            GameLogger.warning("Cannot populate tile map - null map data or tile definitions");
            return;
        }

        // Initialize the tile map if needed
        if (tileMap == null) {
            tileMap = new Tile[height][width];
        }

        // Convert each integer to its corresponding Tile
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int tileId = intMap[y][x];
                Tile tileDef = tileDefinitions.get(tileId);
                tileMap[y][x] = tileDef;
            }
        }


        GameLogger.info("Tile map populated: " + width + "x" + height + " tiles");
    }


    /**
     * Gets the tile at the specified position
     *
     * @param x X coordinate in tile units
     * @param y Y coordinate in tile units
     * @return The tile at the position, or null if coordinates are invalid
     */
    public Tile getTileAt(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height) {
            return null;
        }

        Tile foundTile = tileMap[y][x];
        return foundTile;

    }

    /**
     * Checks if a tile is solid at the specified position
     *
     * @param x X coordinate in tile units
     * @param y Y coordinate in tile units
     * @return True if the tile is solid or coordinates are invalid
     */
    public boolean isSolidAt(int x, int y) {
        Tile tile = getTileAt(x, y);
        return tile == null || tile.isSolid();
    }

    /**
     * Checks if a tile is deadly at the specified position
     *
     * @param x X coordinate in tile units
     * @param y Y coordinate in tile units
     * @return True if the tile is deadly, false otherwise
     */
    public boolean isDeadlyAt(int x, int y) {
        Tile tile = getTileAt(x, y);
        if (tile == null){
            return false;
        }
        if (tile.isDeadly()){
            return true;
        }
        return false;
    }

    /**
     * @return The width of the map in tiles
     */
    public int getWidth() {
        return width;
    }

    /**
     * @return The height of the map in tiles
     */
    public int getHeight() {
        return height;
    }

    /**
     * @return The width of each tile in pixels
     */
    public int getTileWidth() {
        return tileWidth;
    }

    /**
     * @return The height of each tile in pixels
     */
    public int getTileHeight() {
        return tileHeight;
    }

    /**
     * @return The map data as a 2D array
     */
    public int[][] getMapData() {
        return intMap;
    }

    /**
     * Checks if a tile is sliding at the specified position
     *
     * @param x X coordinate in tile units
     * @param y Y coordinate in tile units
     * @return True if the tile is sliding, false otherwise
     */
    public boolean isSlidingAt(int x, int y) {
        Tile tile = getTileAt(x, y);
        if (tile == null) {
            return false;
        }
        return tile.isSliding();
    }
}