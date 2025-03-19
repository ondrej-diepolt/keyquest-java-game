package cz.cvut.fel.pjv.keyquest_gameengine.Model;

import javafx.scene.image.Image;
import java.util.List;

public class Key extends Item{
    private String keyId;
    private List<KeyFragment> requiredFragmentIds;


    public Key(int x, int y, String id, String keyId, Image sprite, double scale) {
        super(x, y, id, sprite, scale);

        this.keyId = keyId;

    }
}
