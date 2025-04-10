package cz.cvut.fel.pjv.keyquest_gameengine.Model;

import javafx.scene.image.Image;

public class Animation {
    private Image[] frames;
    private double duration;
    private double frameTime;
    private int currentFrameIndex;
    private double elapsedTime;

    public Animation(Image[] frames, double duration) {
        this.frames = frames;
        this.duration = duration;
        this.frameTime = duration / frames.length;
        this.currentFrameIndex = 0;
        this.elapsedTime = 0;
    }

    public void update(double deltaTime) {
        elapsedTime += deltaTime;

        if (elapsedTime >= frameTime) {
            currentFrameIndex = (currentFrameIndex + 1) % frames.length;
            elapsedTime -= frameTime;
        }
    }

    public Image getCurrentFrame() {
        return frames[currentFrameIndex];
    }

    public void reset() {
        currentFrameIndex = 0;
        elapsedTime = 0;
    }
    public Image[] getFrames() {
        return frames;
    }

    public double getDuration() {
        return duration;
    }
}