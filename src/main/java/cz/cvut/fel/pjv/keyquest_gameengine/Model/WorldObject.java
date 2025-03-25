package cz.cvut.fel.pjv.keyquest_gameengine.Model;

import javafx.scene.image.Image;

public abstract class WorldObject {
    // Position
    protected double x;
    protected double y;

    // Dimensions
    protected double width;
    protected double height;

    // Graphics
    protected Image sprite;
    protected double scale = 1.0;

    // Identifier
    protected String id;


    /**
     * Basic constructor with essential parameters
     */
    public WorldObject(double x, double y, String id, Image sprite, double scale) {
        this.x = x;
        this.y = y;
        this.id = id;
        this.sprite = sprite;
        this.scale = scale;

        if (sprite != null) {
            this.width = sprite.getWidth() * scale;
            this.height = sprite.getHeight() * scale;
        }
    }

    public double getX() { return x; }

    public double getY() { return y; }

    public double getWidth() { return width; }

    public double getHeight() { return height; }

    public Image getSprite() { return sprite; }

    public String getId() { return id; }

    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }


    public double[] getHitbox() {
        return new double[] {x, y, width, height};
    }
}
