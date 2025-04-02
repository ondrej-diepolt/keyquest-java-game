package cz.cvut.fel.pjv.keyquest_gameengine.Model;

import javafx.scene.image.Image;

/**
 * Base class for all living entities in the game (player and enemies)
 */
public abstract class Creature {
    // Position
    protected double x;
    protected double y;

    // Dimensions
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

    //Gravitatiton
    protected double gravity = 0.5;
    protected double velocityY = 0;
    protected boolean isOnGround = false;

    /**
     * Creates a new creature at the specified position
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

    public Creature() {
    }

    public void moveLeft(double deltaTime) {
        this.isMovingLeft = true;
        this.isMovingRight = false;
        this.x -= speed;
    }

    public void moveRight(double deltaTime) {
        this.isMovingLeft = false;
        this.isMovingRight = true;
        this.x += speed;
    }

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

    public void jump() {
        if (isOnGround) {
            velocityY = -jumpForce;
            isOnGround = false;
            isJumping = true;
        }
    }

    public void handleCeilingCollision(double newY) {
        this.y = newY;
        this.velocityY = 0;
    }

    public void handleGroundCollision(double newY) {
        this.y = newY;
        this.velocityY = 0;
    }

    public void updateJumpState() {
        if (velocityY >= 0) {
            isJumping = false;
        }
    }

    public void setOnGround(boolean set){
        this.isOnGround = set;
    }


    /**
     * Get the X position
     * @return Current X position
     */
    public double getX() {
        return x;
    }

    /**
     * Get the Y position
     * @return Current Y position
     */
    public double getY() {
        return y;
    }

    public boolean isMovingLeft() {
        return isMovingLeft;
    }

    public boolean isMovingRight() {
        return isMovingRight;
    }

    /**
     * Set the position
     *
     * @param x New X position
     * @param y New Y position
     */
    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Get the width
     * @return Width of the creature
     */
    public double getWidth() {
        return width;
    }

    /**
     * Get the height
     * @return Height of the creature
     */
    public double getHeight() {
        return height;
    }

    /**
     * Get the sprite
     * @return The current sprite image
     */
    public Image getSprite() {
        return sprite;
    }

    /**
     * Set the sprite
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
     * Get movement speed
     * @return Current speed
     */
    public double getSpeed() {
        return speed;
    }

    /**
     * Set movement speed
     * @param speed New speed value
     */
    public void setSpeed(double speed) {
        this.speed = speed;
    }

    /**
     * Get the vertical velocity
     * @return Current vertical velocity
     */
    public double getVelocityY() {
        return velocityY;
    }

    /**
     * Set the vertical velocity
     * @param velocityY New vertical velocity value
     */
    public void setVelocityY(double velocityY) {
        this.velocityY = velocityY;
    }

    /**
     * Check if creature is on the ground
     * @return true if on the ground
     */
    public boolean isOnGround() {
        return isOnGround;
    }

}