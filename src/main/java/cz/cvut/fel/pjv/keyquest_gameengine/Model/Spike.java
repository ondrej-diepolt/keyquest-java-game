package cz.cvut.fel.pjv.keyquest_gameengine.Model;

import javafx.scene.image.Image;

public class Spike extends WorldObject {
    private boolean active = true;
    private boolean deadly = true;

    public Spike(double x, double y, String id, Image sprite, double scale) {
        super(x, y, id, sprite, scale);
    }

    /**
     * Calculate the width of the triangle at a specific y position (height)
     * @param y The y-coordinate to check
     * @return The width of the triangle at height y, or 0 if y is outside the triangle
     */
    public double getWidthAtHeight(double y) {
        // If y is above or below the triangle, return 0
        if (y < getY() || y > getY() + getHeight()) {
            return 0;
        }

        // Calculate how far down the triangle we are (0 at top, 1 at bottom)
        double percentDown = (y - getY()) / getHeight();

        // Calculate width at this height (0 at top, full width at bottom)
        return getWidth() * percentDown;
    }

    /**
     * Get the left and right x-coordinates of the triangle at a specific y position
     * @param y The y-coordinate to check
     * @return array containing [leftX, rightX], or null if y is outside the triangle
     */
    public double[] getXBoundsAtHeight(double y) {
        // If y is above or below the triangle, return null
        if (y < getY() || y > getY() + getHeight()) {
            return null;
        }

        // Calculate width at this height
        double width = getWidthAtHeight(y);

        // Calculate the middle point
        double middleX = getX() + getWidth() / 2;

        // Calculate left and right edges at this height
        double leftX = middleX - width / 2;
        double rightX = middleX + width / 2;

        return new double[] {leftX, rightX};
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}