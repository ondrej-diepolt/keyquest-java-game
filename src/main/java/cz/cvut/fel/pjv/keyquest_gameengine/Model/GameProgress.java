package cz.cvut.fel.pjv.keyquest_gameengine.Model;

import org.json.JSONObject;

/**
 * Stores the player's game progress, including which levels have been completed
 * and unlocked for future play sessions.
 */
public class GameProgress {
    private boolean[] levelCompleted;
    private boolean[] levelUnlocked;
    private int lastPlayedLevel;
    private JSONObject currentLevelState;

    /**
     * Creates a new GameProgress object with default values.
     * The first level is unlocked by default.
     */
    public GameProgress() {
        this.levelCompleted = new boolean[3];
        this.levelUnlocked = new boolean[3];

        this.levelUnlocked[0] = true;
        this.lastPlayedLevel = 0;
    }

    /**
     * Returns whether a specific level has been completed.
     *
     * @param levelIndex The level to check (0-based index)
     * @return true if the level has been completed
     */
    public boolean isLevelCompleted(int levelIndex) {
        if (levelIndex >= 0 && levelIndex < levelCompleted.length) {
            return levelCompleted[levelIndex];
        }
        return false;
    }

    /**
     * Sets the completion status of a level.
     * If a level is marked as completed, the next level is automatically unlocked.
     *
     * @param levelIndex The level to update (0-based index)
     * @param completed Whether the level is completed
     */
    public void setLevelCompleted(int levelIndex, boolean completed) {
        if (levelIndex >= 0 && levelIndex < levelCompleted.length) {
            levelCompleted[levelIndex] = completed;

            if (completed && levelIndex + 1 < levelUnlocked.length) {
                levelUnlocked[levelIndex + 1] = true;
            }
        }
    }

    /**
     * Returns whether a specific level has been unlocked.
     *
     * @param levelIndex The level to check (0-based index)
     * @return true if the level has been unlocked
     */
    public boolean isLevelUnlocked(int levelIndex) {
        if (levelIndex >= 0 && levelIndex < levelUnlocked.length) {
            return levelUnlocked[levelIndex];
        }
        return false;
    }

    /**
     * Sets the unlock status of a level.
     *
     * @param levelIndex The level to update (0-based index)
     * @param unlocked Whether the level is unlocked
     */
    public void setLevelUnlocked(int levelIndex, boolean unlocked) {
        if (levelIndex >= 0 && levelIndex < levelUnlocked.length) {
            levelUnlocked[levelIndex] = unlocked;
        }
    }

    /**
     * Gets the index of the last played level.
     *
     * @return The index of the last played level
     */
    public int getLastPlayedLevel() {
        return lastPlayedLevel;
    }

    /**
     * Sets the last played level.
     *
     * @param levelIndex The index of the last played level
     */
    public void setLastPlayedLevel(int levelIndex) {
        if (levelIndex >= 0 && levelIndex < levelCompleted.length) {
            this.lastPlayedLevel = levelIndex;
        }
    }

    /**
     * Gets a copy of the level completion status array.
     *
     * @return Array indicating which levels are completed
     */
    public boolean[] getLevelCompleted() {
        return levelCompleted.clone();
    }

    /**
     * Gets a copy of the level unlock status array.
     *
     * @return Array indicating which levels are unlocked
     */
    public boolean[] getLevelUnlocked() {
        return levelUnlocked.clone();
    }

    /**
     * Gets the stored state of the current level.
     *
     * @return JSONObject containing the current level state
     */
    public JSONObject getCurrentLevelState() {
        return currentLevelState;
    }

    /**
     * Sets the current level state.
     *
     * @param levelState JSONObject representing the level state to save
     */
    public void setCurrentLevelState(JSONObject levelState) {
        this.currentLevelState = levelState;
    }
}