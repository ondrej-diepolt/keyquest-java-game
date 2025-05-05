package cz.cvut.fel.pjv.keyquest_gameengine.Model;

import javafx.scene.image.Image;

/**
 * Abstract base class for all living entities in the game (player and enemies).
 * Provides common functionality for movement, physics, and state management.
 */
public abstract class Creature {
    // Position and dimensions
    protected double x;
    protected double y;
    protected double width;
    protected double height;

    // Movement properties
    protected double speed = 3.0;
    protected double jumpForce = 8.0;

    // State
    protected boolean isJumping = false;
    protected boolean isFalling = false;
    protected boolean isMovingLeft = false;
    protected boolean isMovingRight = false;

    // Graphics
    protected Image sprite;
    protected double scale = 1.0;

    // Physics
    protected double gravity = 0.5;
    protected double velocityY = 0;
    protected boolean isOnGround = false;

    /**
     * Creates a new creature at the specified position.
     *
     * @param x Initial X position
     * @param y Initial Y position
     * @param sprite The image to use for this creature
     * @param scale Scale factor for the sprite
     */
    public Creature(double x, double y, Image sprite, double scale) {
        this.x = x;
        this.y = y;
        this.sprite = sprite;
        this.scale = scale;

        if (sprite != null) {
            this.width = sprite.getWidth() * scale;
            this.height = sprite.getHeight() * scale;
        }
    }

    /**
     * Moves the creature to the left at its current speed.
     *
     * @param deltaTime Time elapsed since the last update in seconds
     */
    public void moveLeft(double deltaTime) {
        this.isMovingLeft = true;
        this.isMovingRight = false;
        this.x -= speed;
    }

    /**
     * Moves the creature to the right at its current speed.
     *
     * @param deltaTime Time elapsed since the last update in seconds
     */
    public void moveRight(double deltaTime) {
        this.isMovingLeft = false;
        this.isMovingRight = true;
        this.x += speed;
    }

    /**
     * Updates the creature's state based on elapsed time.
     * Applies gravity and updates vertical position.
     *
     * @param deltaTime Time elapsed since the last update in seconds
     */
    public void update(double deltaTime) {
        // Apply gravity if not on ground
        if (!isOnGround) {
            velocityY += gravity;
            y += velocityY;
        }

        if (velocityY > 0) {
            isFalling = true;
            isJumping = false;
        }
    }

    /**
     * Makes the creature jump if it is on the ground.
     */
    public void jump() {
        if (isOnGround) {
            velocityY = -jumpForce;
            isOnGround = false;
            isJumping = true;
        }
    }

    /**
     * Handles collision with a ceiling.
     *
     * @param newY The Y-coordinate to set the creature to
     */
    public void handleCeilingCollision(double newY) {
        this.y = newY;
        this.velocityY = 0;
    }

    /**
     * Handles collision with the ground.
     *
     * @param newY The Y-coordinate to set the creature to
     */
    public void handleGroundCollision(double newY) {
        this.y = newY;
        this.velocityY = 0;
    }

    /**
     * Updates the jump state based on vertical velocity.
     */
    public void updateJumpState() {
        if (velocityY >= 0) {
            isJumping = false;
        }
    }

    /**
     * Sets whether the creature is on the ground.
     *
     * @param set True if on ground, false otherwise
     */
    public void setOnGround(boolean set) {
        this.isOnGround = set;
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
     * Checks if the creature is moving left.
     *
     * @return True if moving left, false otherwise
     */
    public boolean isMovingLeft() {
        return isMovingLeft;
    }

    /**
     * Checks if the creature is moving right.
     *
     * @return True if moving right, false otherwise
     */
    public boolean isMovingRight() {
        return isMovingRight;
    }

    /**
     * Sets the creature's position.
     *
     * @param x New X position
     * @param y New Y position
     */
    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Gets the width of the creature.
     *
     * @return Width of the creature
     */
    public double getWidth() {
        return width;
    }

    /**
     * Gets the height of the creature.
     *
     * @return Height of the creature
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
     * Sets the sprite image.
     *
     * @param sprite New sprite image
     */
    public void setSprite(Image sprite) {
        this.sprite = sprite;
        if (sprite != null) {
            this.width = sprite.getWidth() * scale;
            this.height = sprite.getHeight() * scale;
        }
    }

    /**
     * Gets the movement speed.
     *
     * @return Current movement speed
     */
    public double getSpeed() {
        return speed;
    }

    /**
     * Sets the movement speed.
     *
     * @param speed New speed value
     */
    public void setSpeed(double speed) {
        this.speed = speed;
    }

    /**
     * Gets the vertical velocity.
     *
     * @return Current vertical velocity
     */
    public double getVelocityY() {
        return velocityY;
    }

    /**
     * Sets the vertical velocity.
     *
     * @param velocityY New vertical velocity value
     */
    public void setVelocityY(double velocityY) {
        this.velocityY = velocityY;
    }

    /**
     * Checks if the creature is on the ground.
     *
     * @return True if on the ground, false otherwise
     */
    public boolean isOnGround() {
        return isOnGround;
    }
}