package cz.cvut.fel.pjv.keyquest_gameengine.Model;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.logging.Logger;

/**
 * Handles saving and loading game progress to/from disk
 */
public class SaveManager {
    private static final String SAVE_DIRECTORY = "saves";
    private static final String SAVE_FILE = "game_progress.json";

    /**
     * Saves the player's game progress to a JSON file
     * @param progress The GameProgress object to save
     * @return true if the save was successful
     */
    public static boolean saveGameProgress(GameProgress progress) {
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
            return true;

        } catch (java.io.IOException e) {
            return false;
        }
    }
}