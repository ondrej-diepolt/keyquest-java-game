package cz.cvut.fel.pjv.keyquest_gameengine.Model;

import javafx.scene.image.Image;

/**
 * Represents a single tile in the game world
 */
public class Tile {
    private final int id;
    private final boolean solid;      // Can the player walk through this tile?
    private final boolean deadly;     // Does this tile cause damage?

    private final Image image;

    /**
     * Creates a new tile with specified properties
     *
     * @param id The unique identifier for this tile type
     * @param image The image to display for this tile
     * @param solid Whether the tile is solid (blocks player movement)
     * @param deadly Whether the tile causes damage to the player
     */
    public Tile(int id, Image image, boolean solid, boolean deadly) {
        this.id = id;
        this.image = image;
        this.solid = solid;
        this.deadly = deadly;
    }

    /**
     * @return The ID of this tile type
     */
    public int getId() {
        return id;
    }

    /**
     * @return The image of this tile
     */
    public Image getImage() {
        return image;
    }

    /**
     * @return Whether this tile blocks player movement
     */
    public boolean isSolid() {
        return solid;
    }

    /**
     * @return Whether this tile causes damage
     */
    public boolean isDeadly() {
        return deadly;
    }
}
