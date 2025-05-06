package cz.cvut.fel.pjv.keyquest_gameengine.Model;

import cz.cvut.fel.pjv.keyquest_gameengine.Logging.GameLogger;
import javafx.scene.image.Image;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a key that can be crafted from fragments and used to open gates.
 * A key is a special item that requires the player to collect specific fragments
 * before it can be crafted and used to complete a level.
 */
public class Key extends Item {
    private String keyId;
    private List<String> requiredFragmentIds;
    private boolean hasAllFragments;
    private boolean crafted = false;

    /**
     * Creates a new Key with the specified position, ID, and image.
     *
     * @param x Initial X position
     * @param y Initial Y position
     * @param id Unique identifier for this item
     * @param keyId The unique identifier for this key type
     * @param sprite The image to use for this key
     * @param scale Scale factor for the sprite
     * @param visible Whether the key should be visible initially
     */
    public Key(double x, double y, String id, String keyId, Image sprite, double scale, boolean visible) {
        super(x, y, id, sprite, scale, visible);
        this.keyId = keyId;
        this.requiredFragmentIds = new ArrayList<>();
        this.hasAllFragments = false;
    }

    /**
     * Default constructor for a key with no position.
     * Creates a key at position (0,0) with a default ID.
     */
    public Key() {
        super(0, 0, "default_key", null, 1.0, false);
        this.keyId = "default_key";
        this.requiredFragmentIds = new ArrayList<>();
    }

    /**
     * Gets the key ID.
     *
     * @return The unique identifier for this key type
     */
    public String getKeyId() {
        return keyId;
    }

    /**
     * Gets the list of required fragment IDs.
     *
     * @return List of fragment IDs needed to craft this key
     */
    public List<String> getRequiredFragmentIds() {
        return new ArrayList<>(requiredFragmentIds);
    }

    /**
     * Adds a required fragment ID.
     *
     * @param fragmentId The ID of the fragment to add
     */
    public void addRequiredFragment(String fragmentId) {
        if (!requiredFragmentIds.contains(fragmentId)) {
            requiredFragmentIds.add(fragmentId);
        }
    }

    /**
     * Sets multiple required fragments at once.
     *
     * @param fragmentIds List of fragment IDs required
     */
    public void setRequiredFragments(List<String> fragmentIds) {
        this.requiredFragmentIds = new ArrayList<>(fragmentIds);
    }

    /**
     * Sets whether all fragments have been collected.
     *
     * @param hasAllFragments True if all required fragments are collected
     */
    public void setHasAllFragments(boolean hasAllFragments) {
        boolean changed = this.hasAllFragments != hasAllFragments;
        this.hasAllFragments = hasAllFragments;

        if (changed && hasAllFragments) {
            GameLogger.info("Key '" + keyId + "' has all fragments collected");
        }
    }

    /**
     * Checks if all required fragments have been collected.
     *
     * @return True if all fragments are collected, false otherwise
     */
    public boolean hasAllFragments() {
        return hasAllFragments;
    }

    /**
     * Checks if the key has been crafted from its fragments.
     *
     * @return True if the key has been crafted, false otherwise
     */
    public boolean isCrafted() {
        return crafted;
    }

    /**
     * Sets the visibility of the key.
     *
     * @param visible True to make the key visible, false to hide it
     */
    @Override
    public void setVisible(boolean visible) {
        boolean changed = this.visible != visible;
        super.setVisible(visible);

        if (changed) {
            GameLogger.info("Key '" + keyId + "' visibility set to: " + visible);
        }
    }

    /**
     * Sets the crafted state of the key.
     *
     * @param crafted True if the key is crafted, false otherwise
     */
    public void setCrafted(boolean crafted) {
        boolean changed = this.crafted != crafted;
        this.crafted = crafted;

        if (changed && crafted) {
            GameLogger.info("Key '" + keyId + "' has been crafted");
        }
    }
}