package cz.cvut.fel.pjv.keyquest_gameengine.Model;

import cz.cvut.fel.pjv.keyquest_gameengine.Logging.GameLogger;
import javafx.scene.image.Image;

/**
 * Represents a key fragment that the player can collect to craft a complete key.
 * Key fragments are scattered throughout levels and must be collected
 * to craft a complete key to finish a level.
 */
public class KeyFragment extends Item {
    private String fragmentId;
    private String keyId;

    /**
     * Creates a new key fragment at the specified position.
     *
     * @param x Initial X position
     * @param y Initial Y position
     * @param id Unique identifier for this fragment
     * @param fragmentId The type of fragment (e.g., "keyFragment1")
     * @param sprite The image to use for this fragment
     * @param scale Scale factor for the sprite
     * @param visible Whether the fragment should be visible initially
     */
    public KeyFragment(double x, double y, String id, String fragmentId, Image sprite, double scale, boolean visible) {
        super(x, y, id, sprite, scale, visible);
        this.fragmentId = fragmentId;
    }

    /**
     * Gets the fragment ID.
     *
     * @return The type of this key fragment
     */
    public String getFragmentId() {
        return fragmentId;
    }

    /**
     * Sets whether this fragment has been collected.
     *
     * @param collected True if the fragment has been collected
     */
    @Override
    public void setCollected(boolean collected) {
        boolean changed = this.collected != collected;
        super.setCollected(collected);

        if (changed && collected) {
            GameLogger.info("Key fragment '" + fragmentId + "' has been collected");
        }
    }
}