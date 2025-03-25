package cz.cvut.fel.pjv.keyquest_gameengine.Model;

import javafx.scene.image.Image;

public class Spike extends WorldObject {
    private boolean active = true;
    private boolean deadly = true;

    public Spike(double x, double y, String id, Image sprite, double scale) {
        super(x, y, id, sprite, scale);
    }

    @Override
    public double[] getHitbox() {
        double hitboxWidth = getWidth() * 0.6;
        double hitboxX = getX() + hitboxWidth / 2;

        return new double[] {hitboxX, getY(), hitboxWidth, getHeight()};
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}