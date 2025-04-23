
package cz.cvut.fel.pjv.keyquest_gameengine.Model;

import javafx.scene.image.Image;

public class Gate extends WorldObject{
    private boolean closed;
    private Image closeGateImage;
    private Image openGateImage;

    public Gate(double x, double y, String id, Image sprite,Image open_gate, double scale) {
        super(x, y, id, sprite, scale);
        this.closeGateImage = sprite;
        this.openGateImage = open_gate;
        closeGate();
    }

    public void closeGate(){
        closed = true;
    }
    public void openGate(){
        closed = false;
    }
    @Override
    public Image getSprite() {
        if (closed) {
            return closeGateImage;
        } else {
            return openGateImage;
        }
    }
    public boolean getClosed(){
        return closed;
    }

    public boolean isOpen() {
        return !closed;
    }


}
