package cz.cvut.fel.pjv.keyquest_gameengine.Model;

import javafx.scene.image.Image;

/**
 * Base class for all collectible items in the game.
 * Items have position, dimensions, and can be collected by the player.
 */
public class Item {
    // Position
    protected double x;
    protected double y;

    // Dimensions
    protected double width;
    protected double height;

    // Item properties
    protected String id;
    protected boolean collected;

    // Graphics
    protected Image sprite;
    protected double scale = 1.0;
    protected boolean visible;

    /**
     * Creates a new item at the specified position.
     *
     * @param x Initial X position
     * @param y Initial Y position
     * @param id Unique identifier for this item
     * @param sprite The image to use for this item
     * @param scale Scale factor for the sprite
     * @param visible Tells if the item should be seen in the world
     */
    public Item(double x, double y, String id, Image sprite, double scale, boolean visible) {
        this.x = x;
        this.y = y;
        this.id = id;
        this.sprite = sprite;
        this.scale = scale;
        this.collected = false;
        this.visible = visible;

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
    public double getX() {
        return x;
    }

    /**
     * Gets the Y position.
     *
     * @return Current Y position
     */
    public double getY() {
        return y;
    }

    /**
     * Gets the width of the item.
     *
     * @return Width of the item
     */
    public double getWidth() {
        return width;
    }

    /**
     * Gets the height of the item.
     *
     * @return Height of the item
     */
    public double getHeight() {
        return height;
    }

    /**
     * Gets the sprite image for rendering.
     *
     * @return The current sprite image
     */
    public Image getSprite() {
        return sprite;
    }

    /**
     * Gets the item's unique identifier.
     *
     * @return The unique identifier for this item
     */
    public String getId() {
        return id;
    }

    /**
     * Checks if the item has been collected.
     *
     * @return true if the item has been collected
     */
    public boolean isCollected() {
        return collected;
    }

    /**
     * Sets the collected state of this item.
     *
     * @param collected New collected state
     */
    public void setCollected(boolean collected) {
        this.collected = collected;
    }

    /**
     * Checks if the item is visible in the game world.
     *
     * @return true if the item should be rendered
     */
    public boolean isVisible() {
        return visible;
    }

    /**
     * Sets the visibility state of this item.
     *
     * @param visible New visibility state
     */
    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    /**
     * Sets the position of the item in the game world.
     *
     * @param x New X position
     * @param y New Y position
     */
    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }
}