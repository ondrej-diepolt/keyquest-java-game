package cz.cvut.fel.pjv.keyquest_gameengine.Model;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.logging.Logger;
import cz.cvut.fel.pjv.keyquest_gameengine.Logging.GameLogger;

/**
 * Handles saving and loading game progress to/from disk.
 * This utility class provides methods for persisting game state between play sessions.
 */
public class SaveManager {
    private static final String SAVE_DIRECTORY = "saves";
    private static final String SAVE_FILE = "game_progress.json";
    private static final String CURRENT_LEVEL_PREFIX = "current_level_";
    private static final String CURRENT_LEVEL_SUFFIX = ".json";

    /**
     * Saves the player's game progress to a JSON file.
     *
     * @param progress The GameProgress object to save
     * @return true if the save was successful
     */
    public static boolean saveGameProgress(GameProgress progress) {
        GameLogger.info("Attempting to save game progress");
        try {
            File saveDir = new File(SAVE_DIRECTORY);
            if (!saveDir.exists()) {
                saveDir.mkdirs();
            }

            JSONObject saveData = new JSONObject();

            JSONArray completedArray = new JSONArray();
            for (boolean completed : progress.getLevelCompleted()) {
                completedArray.put(completed);
            }
            saveData.put("levelCompleted", completedArray);

            JSONArray unlockedArray = new JSONArray();
            for (boolean unlocked : progress.getLevelUnlocked()) {
                unlockedArray.put(unlocked);
            }
            saveData.put("levelUnlocked", unlockedArray);

            saveData.put("lastPlayedLevel", progress.getLastPlayedLevel());

            String savePath = SAVE_DIRECTORY + File.separator + SAVE_FILE;
            try (java.io.FileWriter file = new java.io.FileWriter(savePath)) {
                file.write(saveData.toString(4));
            }
            GameLogger.info("Game progress saved successfully to: " + savePath);
            return true;

        } catch (java.io.IOException e) {
            GameLogger.error("Failed to save game progress: " + e.getMessage());
            return false;
        }
    }

    /**
     * Loads the player's game progress from a JSON file.
     * If no save file exists, returns a new GameProgress with default values.
     *
     * @return The loaded GameProgress object
     */
    public static GameProgress loadGameProgress() {
        GameLogger.info("Attempting to load game progress");
        try {
            String savePath = SAVE_DIRECTORY + File.separator + SAVE_FILE;
            File saveFile = new File(savePath);

            if (!saveFile.exists()) {
                GameLogger.info("No save file found, creating new game progress");
                return new GameProgress();
            }

            String content = new String(Files.readAllBytes(Paths.get(savePath)));
            JSONObject saveData = new JSONObject(content);

            GameProgress progress = new GameProgress();

            // Load completed levels
            if (saveData.has("levelCompleted")) {
                JSONArray completedArray = saveData.getJSONArray("levelCompleted");
                for (int i = 0; i < completedArray.length(); i++) {
                    if (i < progress.getLevelCompleted().length) {
                        progress.setLevelCompleted(i, completedArray.getBoolean(i));
                    }
                }
            }

            // Load unlocked levels
            if (saveData.has("levelUnlocked")) {
                JSONArray unlockedArray = saveData.getJSONArray("levelUnlocked");
                for (int i = 0; i < unlockedArray.length(); i++) {
                    if (i < progress.getLevelUnlocked().length) {
                        progress.setLevelUnlocked(i, unlockedArray.getBoolean(i));
                    }
                }
            }

            // Load last played level
            if (saveData.has("lastPlayedLevel")) {
                progress.setLastPlayedLevel(saveData.getInt("lastPlayedLevel"));
            }

            return progress;

        } catch (Exception e) {
            GameLogger.exception("Error loading game progress", e);
            return new GameProgress();
        }
    }

    /**
     * Saves the current level state to a JSON file.
     * Deletes any other level state files to ensure only one level is saved at a time.
     *
     * @param levelFileName The name of the level file
     * @param levelState JSONObject containing the current level state
     * @return true if the save was successful
     */
    public static boolean saveCurrentLevelState(String levelFileName, JSONObject levelState) {
        GameLogger.info("Attempting to save current level state for: " + levelFileName);
        try {
            File saveDir = new File(SAVE_DIRECTORY);
            if (!saveDir.exists()) {
                saveDir.mkdirs();
            }

            deleteOtherLevelStates(levelFileName);

            // E.g., "test.json" is saved as "current_level_test.json"
            String levelName = levelFileName.replace(".json", "");
            String savePath = SAVE_DIRECTORY + File.separator +
                    CURRENT_LEVEL_PREFIX + levelName + CURRENT_LEVEL_SUFFIX;

            try (java.io.FileWriter file = new java.io.FileWriter(savePath)) {
                file.write(levelState.toString(4));
            }
            GameLogger.info("Level state saved successfully to: " + savePath);
            return true;

        } catch (java.io.IOException e) {
            GameLogger.exception("Error saving level state for " + levelFileName, e);
            return false;
        }
    }

    /**
     * Deletes the saved state for a specific level.
     *
     * @param levelFileName The name of the level file
     * @return true if the file was deleted or didn't exist
     */
    public static boolean deleteCurrentLevelState(String levelFileName) {
        GameLogger.info("Attempting to delete current level state for: " + levelFileName);
        String levelName = levelFileName.replace(".json", "");
        String savePath = SAVE_DIRECTORY + File.separator +
                CURRENT_LEVEL_PREFIX + levelName + CURRENT_LEVEL_SUFFIX;

        File saveFile = new File(savePath);
        if (saveFile.exists()) {
            boolean deleted = saveFile.delete();
            GameLogger.info("Level state " + (deleted ? "deleted successfully" : "could not be deleted") + ": " + savePath);
            return deleted;
        }

        GameLogger.info("No save file found to delete for level: " + levelFileName);
        return false;
    }

    /**
     * Loads the current level state from a JSON file.
     *
     * @param levelFileName The name of the level file
     * @return JSONObject containing the level state, or null if no save exists
     */
    public static JSONObject loadCurrentLevelState(String levelFileName) {
        GameLogger.info("Attempting to load current level state for: " + levelFileName);
        try {
            String levelName = levelFileName.replace(".json", "");
            String savePath = SAVE_DIRECTORY + File.separator + CURRENT_LEVEL_PREFIX + levelName + CURRENT_LEVEL_SUFFIX;
            File saveFile = new File(savePath);

            if (!saveFile.exists()) {
                GameLogger.info("Save file not found: " + savePath);
                return null;
            }

            String content = new String(Files.readAllBytes(Paths.get(savePath)));
            GameLogger.info("Loaded save content length: " + content.length());
            return new JSONObject(content);
        } catch (Exception e) {
            GameLogger.exception("Error loading level state for " + levelFileName, e);
            return null;
        }
    }

    /**
     * Deletes all saved level states except for the specified level.
     * Used to ensure only one level state is saved at a time.
     *
     * @param levelFileName The name of the level file to keep
     */
    private static void deleteOtherLevelStates(String levelFileName) {
        GameLogger.info("Cleaning up other level states, keeping only: " + levelFileName);
        String levelToKeep = levelFileName.replace(".json", "");
        String pathToKeep = CURRENT_LEVEL_PREFIX + levelToKeep + CURRENT_LEVEL_SUFFIX;

        File saveDir = new File(SAVE_DIRECTORY);
        if (!saveDir.exists()) {
            return;
        }

        File[] files = saveDir.listFiles();
        if (files != null) {
            for (File file : files) {
                String fileName = file.getName();
                if (fileName.startsWith(CURRENT_LEVEL_PREFIX) &&
                        fileName.endsWith(CURRENT_LEVEL_SUFFIX) &&
                        !fileName.equals(pathToKeep)) {
                    file.delete();
                    GameLogger.info("Deleted saved state: " + fileName);
                }
            }
        }
    }

    /**
     * Checks if a saved state exists for the specified level.
     *
     * @param levelFileName The name of the level file
     * @return true if a saved state exists, false otherwise
     */
    public static boolean hasCurrentLevelState(String levelFileName) {
        String levelName = levelFileName.replace(".json", "");
        String savePath = SAVE_DIRECTORY + File.separator +
                CURRENT_LEVEL_PREFIX + levelName + CURRENT_LEVEL_SUFFIX;

        File saveFile = new File(savePath);
        boolean exists = saveFile.exists();
        GameLogger.info("Checking for saved state for level " + levelFileName + ": " + (exists ? "found" : "not found"));
        return exists;
    }
}