package cz.cvut.fel.pjv.keyquest_gameengine.Model;

import javafx.scene.image.Image;

import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
    private boolean isSliding = false;
    private double normalSpeed;  // Store normal speed when sliding
    private static final double SLIDING_SPEED_MULTIPLIER = 1.05;
    private static final double SLIDING_ACCELERATION = 0.02;

    private List<Item> inventory;
    private boolean hasCompleteKey = false;

    private double originalHeight;
    private double heighReduction;

    private boolean canJump = true;
    private int jumpCooldownCounter = 0;
    private static final int JUMP_COOLDOWN_FRAMES = 20;

//    SLIDING
    private static final double SLIDE_Y_OFFSET = 2.5;
    private double horizontalMomentum = 0;
    private static final double MOMENTUM_RETENTION = 1.05; // How much momentum is kept when jumping
    private static final double DIRECTION_CHANGE_FACTOR = 0.3;

    //Dual hitboxes
    private double headHitboxX;
    private double headHitboxY;
    private double headHitboxWidth;
    private double headHitboxHeight;
    private double legsHitboxX;
    private double legsHitboxY;
    private double legsHitboxWidth;
    private double legsHitboxHeight;

//    Animations
    private boolean facingRight = true;
    private Animation currentAnimation;
    

    private Animation idleAnimation;
    private Animation idleLeftAnimation;

    private PlayerState currentState = PlayerState.IDLE;
    private Map<PlayerState, Animation> rightAnimations = new HashMap<>();
    private Map<PlayerState, Animation> leftAnimations = new HashMap<>();

    public enum PlayerState {
        IDLE,
        RUNNING,
        JUMPING,
        FALLING,
        CROUCHING,
        HURT,
        SLIDE,
        DEATH
    }

    /**
     * Creates a new player at the specified position
     *
     * @param x     Initial X position
     * @param y     Initial Y position
     * @param scale Scale factor for the sprite
     */
    public Player(double x, double y, double scale) {
        super(x, y, null, scale);

        // Player has higher speed than basic creatures
        this.speed = 4.8;
        this.jumpForce = 10.85;

        // Initialize inventory and lives
        this.inventory = new ArrayList<>();
        this.lives = INITIAL_LIVES;

        this.isOnGround = false;
        this.isFalling = true;

        this.heighReduction = 1;

        initializeAnimations();

        if (idleAnimation != null) {
            Image firstFrame = idleAnimation.getCurrentFrame();
            this.width = firstFrame.getWidth() * scale;
            this.height = firstFrame.getHeight() * scale;
        }

        updateHitboxes();
    }

    @Override
    public void jump() {
        if ((isOnGround || coyoteTimeCounter > 0) && !isJumping && canJump) {
            standUp();
            velocityY = -jumpForce;
            isOnGround = false;
            isJumping = true;
            isFalling = false;
            coyoteTimeCounter = 0;

            if (isSliding) {
                if (facingRight) {
                    horizontalMomentum = Math.max(horizontalMomentum, speed) * MOMENTUM_RETENTION;
                } else {
                    horizontalMomentum = Math.min(horizontalMomentum, -speed) * MOMENTUM_RETENTION;
                }
                stopSliding();
            } else {
                horizontalMomentum = 0;
            }

            // Start jump cooldown
            canJump = false;
            jumpCooldownCounter = JUMP_COOLDOWN_FRAMES;
        }
    }

    @Override
    public void update(double deltaTime) {
        super.update(deltaTime);

        if (horizontalMomentum != 0) {
            if (isSliding || !isOnGround) {
                this.x += horizontalMomentum * deltaTime * 60;
            }

            if (!isOnGround && !isSliding) {
                horizontalMomentum *= 0.95;
            }
        }
        updateHitboxes();

        if (currentAnimation != null) {
            currentAnimation.update(deltaTime);
        }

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

    }

    @Override
    public void handleGroundCollision(double newY) {
        super.handleGroundCollision(newY);

        if (isOnGround && !isSliding && Math.abs(horizontalMomentum) > 0.1) {
            horizontalMomentum *= 0.3;
        }
    }

    @Override
    public Image getSprite() {
        // Get the current frame from the animation
        Image currentFrame = currentAnimation.getCurrentFrame();

        return currentFrame;
    }


    @Override
    public void moveRight(double deltaTime) {
        if (isSliding) {
            if (horizontalMomentum < 0) {
                this.x += speed * DIRECTION_CHANGE_FACTOR;
                horizontalMomentum += 0.1;
            } else {
                this.x += speed;
                horizontalMomentum = Math.min(horizontalMomentum + SLIDING_ACCELERATION * speed, speed);
            }
        } else if (isOnGround) {
            this.x += speed;
            horizontalMomentum = 0;
        } else {
            this.x += speed;
        }

        this.isMovingLeft = false;
        this.isMovingRight = true;
        facingRight = true;
    }

    @Override
    public void moveLeft(double deltaTime) {
        if (isSliding) {
            if (horizontalMomentum > 0) {
                this.x -= speed * DIRECTION_CHANGE_FACTOR;
                horizontalMomentum -= 0.1;
            } else {
                this.x -= speed;
                horizontalMomentum = Math.max(horizontalMomentum - SLIDING_ACCELERATION * speed, -speed);
            }
        } else if (isOnGround) {
            this.x -= speed;
            horizontalMomentum = 0;
        } else {
            this.x -= speed;
        }

        this.isMovingLeft = true;
        this.isMovingRight = false;
        facingRight = false;
    }


    @Override
    public void setOnGround(boolean set) {
        if (isOnGround && !set) {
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


    /**
     * Check if player is currently invulnerable
     *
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

    public void setHaveCompleteKey(boolean hasKey) {
        this.hasCompleteKey = hasKey;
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
     *
     * @return true if player cannot move horizontally
     */
    public boolean isMovementFrozen() {
        return movementFreezeCounter > 0;
    }

    /**
     * Checks if the player should be visible (for flashing effect)
     *
     * @return true if the player should be drawn
     */
    public boolean isVisible() {
        if (!isFlashing || flashVisibility) {
            return true;
        }
        return false;
    }

    private void initializeAnimations() {
        try {
            double targetWidth = 82;
            double targetHeight = 111;

            double pickupWidth = 456;
            double pickupHeight = 563;

            double slideWidth = 507;
            double slideHeight = 490;

            rightAnimations.put(PlayerState.IDLE, loadAnimation(
                    "/character/Dark_Oracle_1/PNG/PNG/Idle/idle_",
                    18, 2.5, targetWidth, targetHeight));

            rightAnimations.put(PlayerState.RUNNING, loadAnimation(
                    "/character/Dark_Oracle_1/PNG/PNG/Run/run_",
                    12, 0.7, targetWidth, targetHeight));

            rightAnimations.put(PlayerState.JUMPING, loadAnimation(
                    "/character/Dark_Oracle_1/PNG/PNG/Jump/jump_",
                    12, 0.6, targetWidth, targetHeight));

            rightAnimations.put(PlayerState.FALLING, loadAnimation(
                    "/character/Dark_Oracle_1/PNG/PNG/Fall/fall_",
                    4, 1.5, targetWidth, targetHeight));

            rightAnimations.put(PlayerState.HURT, loadAnimation(
                    "/character/Dark_Oracle_1/PNG/PNG/Hurt/hurt_",
                    12, 1, targetWidth, targetHeight));

            rightAnimations.put(PlayerState.CROUCHING, loadAnimation(
                    "/character/Dark_Oracle_1/PNG/PNG/Pickup/pickup_",
                    4, 1, pickupWidth, pickupHeight));

            rightAnimations.put(PlayerState.SLIDE, loadAnimation(
                    "/character/Dark_Oracle_1/PNG/PNG/Sliding/slide_",
                    6, 0.5, slideWidth, slideHeight));

            rightAnimations.put(PlayerState.DEATH, loadAnimation(
                    "/character/Dark_Oracle_1/PNG/PNG/Dying/die_",
                    15, 4, targetWidth, targetHeight));

            leftAnimations.put(PlayerState.IDLE, loadAnimation(
                    "/character/Dark_Oracle_1/PNG/PNG/Idle/LEFT_idle_",
                    18, 2.5, targetWidth, targetHeight));

            leftAnimations.put(PlayerState.RUNNING, loadAnimation(
                    "/character/Dark_Oracle_1/PNG/PNG/Run/LEFT_run_",
                    12, 0.7, targetWidth, targetHeight));

            leftAnimations.put(PlayerState.JUMPING, loadAnimation(
                    "/character/Dark_Oracle_1/PNG/PNG/Jump/LEFT_jump_",
                    12, 0.6, targetWidth, targetHeight));

            leftAnimations.put(PlayerState.FALLING, loadAnimation(
                    "/character/Dark_Oracle_1/PNG/PNG/Fall/LEFT_fall_",
                    4, 1.5, targetWidth, targetHeight));

            leftAnimations.put(PlayerState.CROUCHING, loadAnimation(
                    "/character/Dark_Oracle_1/PNG/PNG/Pickup/LEFT_pickup_",
                    4, 1, pickupWidth, pickupHeight));

            leftAnimations.put(PlayerState.HURT, loadAnimation(
                    "/character/Dark_Oracle_1/PNG/PNG/Hurt/LEFT_hurt_",
                    12, 1, targetWidth, targetHeight));

            leftAnimations.put(PlayerState.SLIDE, loadAnimation(
                    "/character/Dark_Oracle_1/PNG/PNG/Sliding/LEFT_slide_",
                    6, 0.5, slideWidth, slideHeight));

            currentAnimation = rightAnimations.get(PlayerState.IDLE);

            if (currentAnimation != null) {
                Image firstFrame = currentAnimation.getCurrentFrame();
                if (firstFrame != null) {
                    this.width = firstFrame.getWidth() * scale;
                    this.height = firstFrame.getHeight() * scale;
                }
            }

        } catch (Exception e) {
            System.err.println("Failed to initialize animation: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private Animation loadAnimation(String basePath, int frameCount, double duration,
                                    double targetWidth, double targetHeight) {
        Image[] frames = new Image[frameCount];

        for (int i = 0; i < frameCount; i++) {
            int frameNumber = i + 1;
            String path = basePath + frameNumber + ".png";

            Image image = loadImage(path, targetWidth, targetHeight);

            frames[i] = image;
        }

        return new Animation(frames, duration);
    }

    public void updateAnimationState(PlayerState newState) {
        boolean directionChanged = false;
        boolean stateChanged = (currentState != newState);

        // Check if direction has changed
        if (facingRight) {
            directionChanged = (currentAnimation != null &&
                    !rightAnimations.containsValue(currentAnimation));
        } else {
            directionChanged = (currentAnimation != null &&
                    !leftAnimations.containsValue(currentAnimation));
        }

        // Update animation if state or direction changed
        if (stateChanged || directionChanged) {
            currentState = newState;

            Animation newAnimation;
            if (facingRight) {
                newAnimation = rightAnimations.get(currentState);
            } else {
                newAnimation = leftAnimations.get(currentState);
            }

            if (newAnimation != null) {
                currentAnimation = newAnimation;
                currentAnimation.reset();
            } else {
                if (facingRight) {
                    currentAnimation = rightAnimations.get(PlayerState.IDLE);
                } else {
                    currentAnimation = leftAnimations.get(PlayerState.IDLE);
                }
                if (currentAnimation != null) {
                    currentAnimation.reset();
                }
            }
        }
    }

    private Image loadImage(String path, double targetWidth, double targetHeight) {
        try {
            URL imageUrl = getClass().getResource(path);
            if (imageUrl != null) {
                return new Image(imageUrl.toExternalForm(),
                        targetWidth,
                        targetHeight,
                        true,
                        false);
            } else {
                // Fallback to direct path
                return new Image(path,
                        targetWidth,
                        targetHeight,
                        true,
                        false);
            }
        } catch (Exception e) {
            System.err.println("Failed to load image: " + path);
            e.printStackTrace();
            return null;
        }
    }

    public boolean isFacingRight(){
        return facingRight;
    }

    public void setFacingRight(boolean facingRight) {
        this.facingRight = facingRight;
    }

    private void updateHitboxes() {
        // Head hitbox (full width, top 70% of height)
        headHitboxWidth = this.width;
        headHitboxHeight = this.height * 0.7;
        headHitboxX = this.x;
        headHitboxY = this.y;

        // Legs hitbox (60% width, bottom 30% of height)
        legsHitboxWidth = this.width * 0.6;
        legsHitboxHeight = this.height * 0.3;
        legsHitboxX = this.x + (this.width * 0.2); // 20% offset from left
        legsHitboxY = this.y + (this.height * 0.7); // 70% offset from top
    }

    // Add these getter methods
    public double[] getHeadHitbox() {
        return new double[] {headHitboxX, headHitboxY, headHitboxWidth, headHitboxHeight};
    }

    public double[] getLegsHitbox() {
        return new double[] {legsHitboxX, legsHitboxY, legsHitboxWidth, legsHitboxHeight};
    }

    @Override
    public void setPosition(double x, double y) {
        super.setPosition(x, y);
        updateHitboxes();
    }

    public void startSliding() {
        if (isOnGround && !isSliding) {
            isSliding = true;
            normalSpeed = this.speed;
            this.speed = this.speed * SLIDING_SPEED_MULTIPLIER;  // Increase speed while sliding
        }
    }

    public void stopSliding() {
        if (isSliding) {
            isSliding = false;
            this.speed = normalSpeed;  // Restore normal speed
        }
    }

    public boolean isSliding() {
        return isSliding;
    }

    public double getYRenderOffset() {
        return isSliding ? SLIDE_Y_OFFSET : 0;
    }

    public PlayerState getCurrentState() {
        return currentState;
    }

    public void setLives(int currLives){
        this.lives = currLives;
    }

     public void setJumping(boolean jumping) {
         this.isJumping = jumping;
         if (!jumping) {
             this.coyoteTimeCounter = 0;
         }
     }

}