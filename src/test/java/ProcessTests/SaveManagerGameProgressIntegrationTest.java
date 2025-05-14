package ProcessTests;

import cz.cvut.fel.pjv.keyquest_gameengine.Model.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration test for SaveManager and GameProgress classes.
 * Tests the complete save/load process including file system interactions.
 */
public class SaveManagerGameProgressIntegrationTest {

    private Path saveFile;
    private Path savesDir;

    @BeforeEach
    void setUp() {
        // Define paths for save directory and file
        savesDir = Paths.get("saves");
        saveFile = savesDir.resolve("game_progress.json");

        // Create saves directory if it doesn't exist
        if (!Files.exists(savesDir)) {
            try {
                Files.createDirectories(savesDir);
            } catch (Exception e) {
                fail("Could not create test directory: " + e.getMessage());
            }
        }
    }

    @AfterEach
    void tearDown() {
        // Clean up after test - delete save file and empty directory
        try {
            if (Files.exists(saveFile)) {
                Files.delete(saveFile);
            }

            // Delete saves directory if empty
            if (Files.exists(savesDir) && Files.isDirectory(savesDir)) {
                File[] files = savesDir.toFile().listFiles();
                if (files == null || files.length == 0) {
                    Files.delete(savesDir);
                }
            }
        } catch (Exception e) {
            System.err.println("Cleanup error (non-critical): " + e.getMessage());
        }
    }

    @Test
    void testSaveAndLoadGameProgress() {
        // PROCESS: Player completes level and game saves progress

        // Step 1: Create game progress with completed levels
        GameProgress progress = new GameProgress();
        progress.setLevelCompleted(0, true);  // Level 1 completed
        progress.setLevelUnlocked(1, true);   // Level 2 unlocked
        progress.setLastPlayedLevel(0);       // Last played Level 1

        // Step 2: Save progress using SaveManager
        boolean saved = SaveManager.saveGameProgress(progress);

        // Verify save was successful
        assertTrue(saved, "SaveManager should return true for successful save");
        assertTrue(Files.exists(saveFile), "Save file should be created on disk");

        // Step 3: Later, player launches game which loads progress
        GameProgress loadedProgress = SaveManager.loadGameProgress();

        // Verify loaded progress matches saved data
        assertTrue(loadedProgress.isLevelCompleted(0), "Level 1 should be marked completed");
        assertTrue(loadedProgress.isLevelUnlocked(1), "Level 2 should be unlocked");
        assertFalse(loadedProgress.isLevelCompleted(1), "Level 2 should not be completed");
        assertEquals(0, loadedProgress.getLastPlayedLevel(), "Last played level should be 0");
    }

    @Test
    void testProgressAfterCompletingMoreLevels() {
        // PROCESS: Player first completes level 1, then later completes level 2

        // Step 1: Initial progress - Level 1 completed
        GameProgress initialProgress = new GameProgress();
        initialProgress.setLevelCompleted(0, true);  // Level 1 completed
        initialProgress.setLevelUnlocked(1, true);   // Level 2 unlocked

        // Save initial progress
        SaveManager.saveGameProgress(initialProgress);

        // Step 2: Player completes level 2
        GameProgress updatedProgress = SaveManager.loadGameProgress();
        updatedProgress.setLevelCompleted(1, true);  // Level 2 completed
        updatedProgress.setLevelUnlocked(2, true);   // Level 3 unlocked
        updatedProgress.setLastPlayedLevel(1);       // Last played Level 2

        // Save updated progress
        SaveManager.saveGameProgress(updatedProgress);

        // Step 3: Verify final state when loading again
        GameProgress finalProgress = SaveManager.loadGameProgress();

        // Both levels should be completed
        assertTrue(finalProgress.isLevelCompleted(0), "Level 1 should remain completed");
        assertTrue(finalProgress.isLevelCompleted(1), "Level 2 should now be completed");
        assertTrue(finalProgress.isLevelUnlocked(2), "Level 3 should be unlocked");
        assertEquals(1, finalProgress.getLastPlayedLevel(), "Last played level should be 1");
    }

    @Test
    void testLoadProgressWhenNoSaveExists() {
        // PROCESS: New player starts game with no existing save

        // Step 1: Ensure no save file exists
        try {
            if (Files.exists(saveFile)) {
                Files.delete(saveFile);
            }
        } catch (Exception e) {
            fail("Could not delete existing save file: " + e.getMessage());
        }

        // Step 2: Game attempts to load player progress
        GameProgress newGameProgress = SaveManager.loadGameProgress();

        // Step 3: Verify defaults for new player
        assertNotNull(newGameProgress, "Should create new progress object");
        assertTrue(newGameProgress.isLevelUnlocked(0), "First level should be unlocked by default");
        assertFalse(newGameProgress.isLevelUnlocked(1), "Second level should not be unlocked by default");
        assertFalse(newGameProgress.isLevelCompleted(0), "No levels should be completed");
    }

    @Test
    void testCorruptedSaveFile() {
        // PROCESS: Game handles corrupted save file

        // Step 1: Create a corrupted save file
        try {
            Files.writeString(saveFile, "{this is not valid JSON", StandardOpenOption.CREATE);
        } catch (Exception e) {
            fail("Could not create test file: " + e.getMessage());
        }

        // Step 2: Game attempts to load progress from corrupted file
        GameProgress loadedProgress = SaveManager.loadGameProgress();

        // Step 3: Verify game gracefully handles corruption by creating new progress
        assertNotNull(loadedProgress, "Should create new progress even with corrupted file");
        assertTrue(loadedProgress.isLevelUnlocked(0), "First level should be unlocked by default");
        assertFalse(loadedProgress.isLevelUnlocked(1), "Second level should not be unlocked");
    }
}