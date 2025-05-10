package ProcessTests;

import cz.cvut.fel.pjv.keyquest_gameengine.Model.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;

public class SaveManagerGameProgressIntegrationTest {

    private Path saveFile;

    @BeforeEach
    void setUp() {
        // Get the path where SaveManager will save the file
        saveFile = Paths.get("saves", "game_progress.json");
    }

    @AfterEach
    void tearDown() {
        // Clean up after test
        try {
            if (Files.exists(saveFile)) {
                Files.delete(saveFile);
            }
            // Delete saves directory if empty
            Path savesDir = Paths.get("saves");
            if (Files.exists(savesDir) && Files.isDirectory(savesDir)) {
                File[] files = savesDir.toFile().listFiles();
                if (files == null || files.length == 0) {
                    Files.delete(savesDir);
                }
            }
        } catch (Exception e) {
            // Ignore cleanup errors
        }
    }

    @Test
    void testSaveAndLoadGameProgress() {
        // Create game progress with some data
        GameProgress progress = new GameProgress();
        progress.setLevelCompleted(0, true);
        progress.setLevelCompleted(1, true);
        progress.setLevelUnlocked(2, true);
        progress.setLastPlayedLevel(1);

        // Save using SaveManager
        boolean saved = SaveManager.saveGameProgress(progress);
        assertTrue(saved, "Save should be successful");

        // Verify file was created
        assertTrue(Files.exists(saveFile), "Save file should exist");

        // Load the progress back
        GameProgress loadedProgress = SaveManager.loadGameProgress();

        // Verify loaded data matches what we saved
        assertTrue(loadedProgress.isLevelCompleted(0));
        assertTrue(loadedProgress.isLevelCompleted(1));
        assertFalse(loadedProgress.isLevelCompleted(2));
        assertTrue(loadedProgress.isLevelUnlocked(2));
        assertEquals(1, loadedProgress.getLastPlayedLevel());
    }

    @Test
    void testLoadProgressWhenNoSaveExists() {
        // Make sure no save file exists
        try {
            if (Files.exists(saveFile)) {
                Files.delete(saveFile);
            }
        } catch (Exception e) {
            // Ignore
        }

        // Try to load progress
        GameProgress loadedProgress = SaveManager.loadGameProgress();

        // Should return new GameProgress with defaults
        assertNotNull(loadedProgress);
        assertTrue(loadedProgress.isLevelUnlocked(0)); // First level always unlocked
        assertFalse(loadedProgress.isLevelUnlocked(1));
        assertFalse(loadedProgress.isLevelCompleted(0));
        assertEquals(0, loadedProgress.getLastPlayedLevel());
    }
}