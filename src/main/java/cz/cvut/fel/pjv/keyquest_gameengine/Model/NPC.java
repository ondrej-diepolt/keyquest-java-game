package cz.cvut.fel.pjv.keyquest_gameengine.Model;

public class NPC extends Creature{
    private boolean hostile;
    private boolean dead;

    public NPC(double x, double y, boolean hostile) {
        this.hostile = hostile;
        this.dead = false;
        this.x = x;
        this.y = y;
    }

    public boolean isAlive() {
        return (!dead);
    }
}
