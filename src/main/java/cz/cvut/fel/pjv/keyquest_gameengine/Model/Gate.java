package cz.cvut.fel.pjv.keyquest_gameengine.Model;

import javafx.scene.image.Image;

public class Gate extends WorldObject{
    private boolean closed;

    public Gate(double x, double y, String id, Image sprite, double scale) {
        super(x, y, id, sprite, scale);
        closeGate();
    }

    public void closeGate(){
        closed = true;
    }
    public void openGate(){
        closed = false;
    }

    public boolean getClosed(){
        return closed;
    }


}
