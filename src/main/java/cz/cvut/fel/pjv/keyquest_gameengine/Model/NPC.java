package cz.cvut.fel.pjv.keyquest_gameengine.Model;

import javafx.scene.image.Image;

/**
 * Represents a non-player character in the game.
 * NPCs are creatures that move automatically in the game world and
 * can interact with the player. They can be eliminated by the player
 * jumping on their head.
 */
public class NPC extends Creature {
    private boolean hostile;
    private boolean dead;
    private boolean isMovingRight = false;

    /**
     * Creates a new NPC at the specified position.
     *
     * @param x Initial X position
     * @param y Initial Y position
     * @param sprite The image to use for this NPC
     * @param scale Scale factor for the sprite
     * @param hostile Whether this NPC is hostile to the player
     */
    public NPC(double x, double y, Image sprite, double scale, boolean hostile) {
        super(x, y, sprite, scale);

        this.hostile = hostile;
        this.dead = false;
    }

    /**
     * Sets whether this NPC is dead (eliminated).
     *
     * @param dead True if the NPC is dead, false otherwise
     */
    public void setDead(boolean dead) {
        this.dead = dead;
    }

    /**
     * Checks if this NPC is still alive.
     *
     * @return True if the NPC is alive, false if eliminated
     */
    public boolean isAlive() {
        return (!dead);
    }

    /**
     * Checks if the NPC is moving to the right.
     *
     * @return True if moving right, false if moving left
     */
    public boolean isMovingRight() {
        return isMovingRight;
    }

    /**
     * Sets the movement direction of the NPC.
     *
     * @param movingRight True to move right, false to move left
     */
    public void setMovingRight(boolean movingRight) {
        this.isMovingRight = movingRight;
    }

    /**
     * Updates the NPC's position based on its current movement direction.
     * Called during the game loop to handle automatic movement.
     */
    public void updateMovement() {
        if (isMovingRight) {
            this.x += speed;
        } else {
            this.x -= speed;
        }
    }
}