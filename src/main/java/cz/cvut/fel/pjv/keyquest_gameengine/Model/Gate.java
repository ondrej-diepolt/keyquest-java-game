package cz.cvut.fel.pjv.keyquest_gameengine.Model;

import cz.cvut.fel.pjv.keyquest_gameengine.Logging.GameLogger;
import javafx.scene.image.Image;

/**
 * Represents a gate that can be opened with a key to complete a level.
 * Gates have two states - open and closed - with different visual representations.
 */
public class Gate extends WorldObject {
    private boolean closed;
    private Image closeGateImage;
    private Image openGateImage;

    /**
     * Creates a new gate at the specified position.
     *
     * @param x X-coordinate position
     * @param y Y-coordinate position
     * @param id Unique identifier for this gate
     * @param sprite The image to use for the closed gate
     * @param open_gate The image to use for the open gate
     * @param scale Scale factor for the sprites
     */
    public Gate(double x, double y, String id, Image sprite, Image open_gate, double scale) {
        super(x, y, id, sprite, scale);
        this.closeGateImage = sprite;
        this.openGateImage = open_gate;
        closeGate();
    }

    /**
     * Closes the gate, preventing the player from passing through.
     */
    public void closeGate() {
        boolean wasAlreadyClosed = closed;
        closed = true;

        if (!wasAlreadyClosed) {
            GameLogger.info("Gate '" + getId() + "' has been closed");
        }
    }

    /**
     * Opens the gate, allowing the player to pass through and complete the level.
     */
    public void openGate() {
        boolean wasAlreadyOpen = !closed;
        closed = false;

        if (!wasAlreadyOpen) {
            GameLogger.info("Gate '" + getId() + "' has been opened");
        }
    }

    /**
     * Gets the sprite image based on the gate's current state.
     *
     * @return The closed or open gate image depending on the gate's state
     */
    @Override
    public Image getSprite() {
        if (closed) {
            return closeGateImage;
        } else {
            return openGateImage;
        }
    }

    /**
     * Checks if the gate is currently closed.
     *
     * @return True if the gate is closed, false if open
     */
    public boolean getClosed() {
        return closed;
    }

    /**
     * Checks if the gate is currently open.
     *
     * @return True if the gate is open, false if closed
     */
    public boolean isOpen() {
        return !closed;
    }
}