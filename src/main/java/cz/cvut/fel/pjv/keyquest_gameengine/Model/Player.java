package cz.cvut.fel.pjv.keyquest_gameengine.Model;

import javafx.scene.image.Image;
import java.util.ArrayList;
import java.util.List;

/**
 * Player character class - controlled by the user
 */
public class Player extends Creature {
    private static final int INITIAL_LIVES = 5;
    private static final int COYOTE_TIME_FRAMES = 5;
    private int coyoteTimeCounter = 0;

    private boolean isInvulnerable = false;
    private int invulnerabilityCounter = 0;
    private static final int INVULNERABILITY_FRAMES = 120;

    private static final double DAMAGE_BOUNCE_FORCE = 6.0;
    private static final int MOVEMENT_FREEZE_FRAMES = 25;
    private int movementFreezeCounter = 0;

    private boolean isFlashing = false;
    private int flashCounter = 0;
    private static final int FLASH_INTERVAL = 8;
    private boolean flashVisibility = true;

    private int lives;
    private boolean isCrouching = false;

    private List<Item> inventory;
    private boolean hasCompleteKey = false;

    private double originalHeight;
    private double heighReduction;

    //preventing wall climbing
    private boolean canJump = true;
    private int jumpCooldownCounter = 0;
    private static final int JUMP_COOLDOWN_FRAMES = 20; // ADJUSTABLE

    /**
     * Creates a new player at the specified position
     *
     * @param x Initial X position
     * @param y Initial Y position
     * @param sprite Player's sprite image
     * @param scale Scale factor for the sprite
     */
    public Player(double x, double y, Image sprite, double scale) {
        super(x, y, sprite, scale);

        // Player has higher speed than basic creatures
        this.speed = 4.8;
        this.jumpForce = 10.85;

        // Initialize inventory and lives
        this.inventory = new ArrayList<>();
        this.lives = INITIAL_LIVES;

        this.isOnGround = false;
        this.isFalling = true;

        this.heighReduction = 0.5;
    }

    public void moveRight() {
        this.x += speed;
        isMovingRight = true;
        isMovingLeft = false;
    }

    public void moveLeft() {
        this.x -= speed;
        isMovingLeft = true;
        isMovingRight = false;
    }

    @Override
    public void jump() {
        // Only allow jumping if on ground OR within coyote time (and not already jumping)
        if ((isOnGround || coyoteTimeCounter > 0) && !isJumping && canJump) {
            standUp();
            velocityY = -jumpForce;
            isOnGround = false;
            isJumping = true;
            isFalling = false;
            coyoteTimeCounter = 0; // Reset coyote time when used

            // Start jump cooldown
            canJump = false;
            jumpCooldownCounter = JUMP_COOLDOWN_FRAMES;
        }
    }

    @Override
    public void update(double deltaTime) {
        // Call the parent update method
        super.update(deltaTime);

        if (!canJump) {
            jumpCooldownCounter--;
            if (jumpCooldownCounter <= 0) {
                canJump = true;
            }
        }

        // Always decrement coyote time if it's active
        if (coyoteTimeCounter > 0) {
            coyoteTimeCounter--;
        }

        // Handle invulnerability timer
        if (isInvulnerable) {
            invulnerabilityCounter--;

            if (isFlashing) {
                flashCounter++;
                if (flashCounter >= FLASH_INTERVAL) {
                    flashCounter = 0;
                    flashVisibility = !flashVisibility; // Toggle visibility
                }
            }
            if (invulnerabilityCounter <= 0) {
                isInvulnerable = false;
                isFlashing = false;
                flashVisibility = true;
            }
        }

        if (movementFreezeCounter > 0) {
            movementFreezeCounter--;
        }

        // Update jumping/falling state based on velocity
        if (velocityY > 0) {
            isFalling = true;
            isJumping = false;
        }
    }


    @Override
    public void setOnGround(boolean set) {
        // If player was on ground but is now leaving it
        if (isOnGround && !set) {
            // Start coyote time only if player is falling (not jumping)
            if (!isJumping) {
                coyoteTimeCounter = COYOTE_TIME_FRAMES;
            }
        }
        
        // Update on ground state
        this.isOnGround = set;
    }


    /**
     * Player-specific crouch action
     */
    public void crouch() {
        if (!isCrouching && this.isOnGround) {
            this.isCrouching = true;
            this.originalHeight = this.height; // Store original height
            double newHeight = this.height * this.heighReduction;
            this.y = this.y + (this.height - newHeight);
            this.height = newHeight;
        }
    }

    /**
     * End crouching
     */
    public void standUp() {
        if (isCrouching) { // Only stand up if currently crouching
            this.isCrouching = false;
            // Move player back up
            this.y = this.y - (this.originalHeight - this.height);
            this.height = this.originalHeight; // Restore original height
        }
    }

    /**
     * Pickup an item and add it to inventory
     *
     * @param item Type of item (e.g., "keyFragment1")
     */
    public void pickupItem(Item item) {
        inventory.add(item);
    }

    /**
     * Check if player has all components to craft a key
     *
     * @param requiredItems List of key fragments required
     * @return true if player has all required items
     */
    public boolean canCraftKey(List<String> requiredItems) {
        return false;
    }

    /**
     * Craft the complete key from fragments
     *
     * @param requiredItems List of key fragments required
     * @return true if key was successfully crafted
     */
    public boolean craftKey(List<String> requiredItems) {
        return false;
    }

    public void takeDamage() {
        if (!isInvulnerable && lives > 0) {
            lives--;
            isInvulnerable = true;
            invulnerabilityCounter = INVULNERABILITY_FRAMES;

            isFlashing = true;
            flashCounter = 0;
            flashVisibility = true;

            bounce();
        }
    }

    public void resetJumpState() {
        // Only reset jump state if we're moving downward or not moving vertically
        if (velocityY >= 0) {
            isJumping = false;
        }
    }


    /**
     * Check if player is currently invulnerable
     * @return true if player cannot take damage
     */
    public boolean isInvulnerable() {
        return isInvulnerable;
    }


    /**
     * Check if player is still alive
     *
     * @return true if player has at least one life
     */
    public boolean isAlive() {
        return lives > 0;
    }

    /**
     * Get current number of lives
     *
     * @return Number of lives
     */
    public int getLives() {
        return lives;
    }

    public static int getINITIAL_LIVES() {
        return INITIAL_LIVES;
    }

    /**
     * Check if player has the complete key
     *
     * @return true if player has assembled the complete key
     */
    public boolean hasCompleteKey() {
        return hasCompleteKey;
    }

    /**
     * Get inventory items
     *
     * @return List of items in inventory
     */
    public List<Item> getInventory() {
        return new ArrayList<>(inventory);
    }

    /**
     * Check if player is crouching
     *
     * @return true if player is crouching
     */
    public boolean isCrouching() {
        return isCrouching;
    }

    // Add these to your Player class
    public boolean isJumping() {
        return isJumping;
    }

    public boolean isFalling() {
        return isFalling;
    }

    public int getCoyoteTimeCounter() {
        return coyoteTimeCounter;
    }

    public boolean isMovingLeft() {
        return isMovingLeft;
    }

    public boolean isMovingRight() {
        return isMovingRight;
    }

    /**
     * Makes the player bounce slightly when hit
     */
    public void bounce() {
        this.velocityY = -DAMAGE_BOUNCE_FORCE;
        this.isOnGround = false;

        this.isMovingLeft = false;
        this.isMovingRight = false;

        this.movementFreezeCounter = MOVEMENT_FREEZE_FRAMES;
    }

    /**
     * Check if player's movement is currently frozen
     * @return true if player cannot move horizontally
     */
    public boolean isMovementFrozen() {
        return movementFreezeCounter > 0;
    }

    /**
     * Checks if the player should be visible (for flashing effect)
     * @return true if the player should be drawn
     */
    public boolean isVisible() {
        if  (!isFlashing || flashVisibility) {
            return true;
        }
        return false;
    }

}