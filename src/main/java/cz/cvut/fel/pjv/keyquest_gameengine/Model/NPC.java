package cz.cvut.fel.pjv.keyquest_gameengine.Model;

import javafx.scene.image.Image;

public class NPC extends Creature{
    private boolean hostile;
    private boolean dead;

    public NPC(double x, double y, Image sprite, double scale, boolean hostile) {
        super(x, y, sprite, scale);

        this.hostile = hostile;
        this.dead = false;
    }

    public void setDead(boolean dead) {
        this.dead = dead;
    }

    public boolean isAlive() {
        return (!dead);
    }
}
