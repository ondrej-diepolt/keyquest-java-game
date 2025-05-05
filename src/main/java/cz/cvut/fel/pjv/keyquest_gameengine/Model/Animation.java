package cz.cvut.fel.pjv.keyquest_gameengine.Model;

import javafx.scene.image.Image;

/**
 * Represents an animation composed of multiple frames displayed in sequence.
 * This class manages frame timing and sequencing for sprite animations in the game.
 */
public class Animation {
    private final Image[] frames;
    private final double duration;
    private double frameTime;
    private int currentFrameIndex;
    private double elapsedTime;

    /**
     * Creates a new animation with the specified frames and duration.
     *
     * @param frames Array of image frames that compose the animation
     * @param duration Total time in seconds for the complete animation cycle
     */
    public Animation(Image[] frames, double duration) {
        this.frames = frames;
        this.duration = duration;
        this.frameTime = duration / frames.length;
        this.currentFrameIndex = 0;
        this.elapsedTime = 0;
    }

    /**
     * Updates the animation state based on elapsed time.
     * This should be called in the game loop to advance the animation.
     *
     * @param deltaTime Time elapsed since the last update in seconds
     */
    public void update(double deltaTime) {
        elapsedTime += deltaTime;

        if (elapsedTime >= frameTime) {
            currentFrameIndex = (currentFrameIndex + 1) % frames.length;
            elapsedTime -= frameTime;
        }
    }

    /**
     * Gets the current frame image of the animation.
     *
     * @return The current frame as an Image object
     */
    public Image getCurrentFrame() {
        return frames[currentFrameIndex];
    }

    /**
     * Resets the animation to its initial state.
     * Sets the current frame to the first frame and resets elapsed time.
     */
    public void reset() {
        currentFrameIndex = 0;
        elapsedTime = 0;
    }

    /**
     * Gets all frames of this animation.
     *
     * @return Array of Image objects representing animation frames
     */
    public Image[] getFrames() {
        return frames;
    }

    /**
     * Gets the total duration of the animation.
     *
     * @return Total animation duration in seconds
     */
    public double getDuration() {
        return duration;
    }
}