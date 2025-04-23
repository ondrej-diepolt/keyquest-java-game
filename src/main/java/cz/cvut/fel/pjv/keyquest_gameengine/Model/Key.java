package cz.cvut.fel.pjv.keyquest_gameengine.Model;

import javafx.scene.image.Image;
import java.util.ArrayList;
import java.util.List;

public class Key extends Item {
    private String keyId;
    private List<String> requiredFragmentIds;
    private boolean hasAllFragments;
    private boolean crafted = false;

    /**
     * Creates a new Key with the specified position, ID, and image
     *
     * @param x Initial X position
     * @param y Initial Y position
     * @param id Unique identifier for this item
     * @param keyId The unique identifier for this key type
     * @param sprite The image to use for this key
     * @param scale Scale factor for the sprite
     */
    public Key(double x, double y, String id, String keyId, Image sprite, double scale, boolean visible) {
        super(x, y, id, sprite, scale, visible);
        this.keyId = keyId;
        this.requiredFragmentIds = new ArrayList<>();
        this.hasAllFragments = false;
    }

    /**
     * Default constructor for a key with no position
     */
    public Key() {
        super(0, 0, "default_key", null, 1.0, false);
        this.keyId = "default_key";
        this.requiredFragmentIds = new ArrayList<>();
    }

    /**
     * Get the key ID
     * @return The unique identifier for this key type
     */
    public String getKeyId() {
        return keyId;
    }

    /**
     * Get the list of required fragment IDs
     * @return List of fragment IDs needed to craft this key
     */
    public List<String> getRequiredFragmentIds() {
        return new ArrayList<>(requiredFragmentIds);
    }

    /**
     * Add a required fragment ID
     * @param fragmentId The ID of the fragment to add
     */
    public void addRequiredFragment(String fragmentId) {
        if (!requiredFragmentIds.contains(fragmentId)) {
            requiredFragmentIds.add(fragmentId);
        }
    }

    /**
     * Set multiple required fragments at once
     * @param fragmentIds List of fragment IDs required
     */
    public void setRequiredFragments(List<String> fragmentIds) {
        this.requiredFragmentIds = new ArrayList<>(fragmentIds);
    }

    public void setHasAllFragments(boolean hasAllFragments) {
        this.hasAllFragments = hasAllFragments;
    }

    public boolean hasAllFragments() {
        return hasAllFragments;
    }

    public boolean isCrafted() {
        return crafted;
    }

    public void setCrafted(boolean crafted) {
        this.crafted = crafted;
    }
}