package cz.cvut.fel.pjv.keyquest_gameengine.Model;

import javafx.scene.image.Image;

/**
 * Abstract base class for all non-collectible objects in the game world.
 * World objects have position, dimensions, and visual representation.
 * This includes obstacles, gates, spikes, and other stationary game elements.
 */
public abstract class WorldObject {
    // Position
    protected double x;
    protected double y;

    // Dimensions
    protected double width;
    protected double height;

    // Graphics
    protected Image sprite;
    protected double scale = 1.0;

    // Identifier
    protected String id;

    /**
     * Creates a new world object with the specified properties.
     *
     * @param x X-coordinate position
     * @param y Y-coordinate position
     * @param id Unique identifier for this object
     * @param sprite The image to use for this object
     * @param scale Scale factor for the sprite
     */
    public WorldObject(double x, double y, String id, Image sprite, double scale) {
        this.x = x;
        this.y = y;
        this.id = id;
        this.sprite = sprite;
        this.scale = scale;

        if (sprite != null) {
            this.width = sprite.getWidth() * scale;
            this.height = sprite.getHeight() * scale;
        }
    }

    /**
     * Gets the X position.
     *
     * @return Current X position
     */
    public double getX() { return x; }

    /**
     * Gets the Y position.
     *
     * @return Current Y position
     */
    public double getY() { return y; }

    /**
     * Gets the width of the object.
     *
     * @return Width of the object
     */
    public double getWidth() { return width; }

    /**
     * Gets the height of the object.
     *
     * @return Height of the object
     */
    public double getHeight() { return height; }

    /**
     * Gets the sprite image for rendering.
     *
     * @return The current sprite image
     */
    public Image getSprite() { return sprite; }

    /**
     * Gets the object's unique identifier.
     *
     * @return The unique identifier for this object
     */
    public String getId() { return id; }

    /**
     * Sets the position of the object in the game world.
     *
     * @param x New X position
     * @param y New Y position
     */
    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Gets the hitbox coordinates for collision detection.
     *
     * @return Array of [x, y, width, height] representing the hitbox
     */
    public double[] getHitbox() {
        return new double[] {x, y, width, height};
    }
}