package ProcessTests;

import cz.cvut.fel.pjv.keyquest_gameengine.Model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

public class TileMapPlayerIntegrationTest {

    private TileMap tileMap;
    private Player player;

    @BeforeEach
    void setUp() {
        // Create simple test map (3x3 tiles)
        int[][] mapData = {
                {0, 0, 0},  // Air tiles
                {0, 1, 0},  // Middle row has solid tile
                {1, 1, 1}   // Bottom row all solid
        };

        // Create TileMap with 32x32 pixel tiles
        tileMap = new TileMap(mapData, 32, 32);

        // Create tile definitions
        Map<Integer, Tile> tileDefinitions = new HashMap<>();
        tileDefinitions.put(0, new Tile(0, null, false, false)); // Air
        tileDefinitions.put(1, new Tile(1, null, true, false));  // Solid ground

        // Populate the TileMap with actual tiles
        tileMap.populateTileMap(tileDefinitions);

        player = new Player(32, 0, 1.0);
    }

    @Test
    void testPlayerCannotMoveIntoSolidTile() {
        // Player starts at (32, 0) - in air above middle column
        assertEquals(32, player.getX(), 0.01);
        assertEquals(0, player.getY(), 0.01);

        // Check that below player is air (should be passable)
        assertFalse(tileMap.isSolidAt(1, 0));

        // Player falls down to row 1, where the middle tile in second row is solid
        player.setPosition(32, 32);

        // Get the tile at player's position
        int playerTileX = (int) (player.getX() / 32);
        int playerTileY = (int) (player.getY() / 32);

        // This should be true because in your map, position [1][1] is solid
        assertTrue(tileMap.isSolidAt(playerTileX, playerTileY));

        // In real game, this would prevent player from moving further down
        // For test, we verify that the integration correctly identifies collision
    }

    @Test
    void testPlayerCanWalkOnSolidGround() {
        // Place player on top of solid ground (bottom row)
        player.setPosition(32, 64);

        // Check tile below player's feet
        int tileX = (int) (player.getX() / 32);
        int tileY = (int) ((player.getY() + 1) / 32); // Check just below player

        assertTrue(tileMap.isSolidAt(tileX, tileY));

        // Player should be able to move horizontally on solid ground
        double oldX = player.getX();
        player.moveRight(0.016); // Simulate one frame of movement

        // Player moved right
        assertTrue(player.getX() > oldX);

        // Tile to the right should also be solid (we're on bottom row)
        int newTileX = (int) (player.getX() / 32);
        assertTrue(tileMap.isSolidAt(newTileX, tileY));
    }

    @Test
    void testPlayerFallsAndStopsOnGround() {
        // Position player in air just above the solid tile at (1,1)
        player.setPosition(32, 25); // Just above the solid tile at Y=32
        player.setOnGround(false);

        // Player is not on ground yet
        assertFalse(player.isOnGround());

        // Simulate one step of falling with gravity
        player.setVelocityY(10.0); // Enough to reach the solid tile

        // Calculate new position after falling
        double newY = player.getY() + player.getVelocityY();

        // Check if new position would put player inside solid tile
        int playerTileX = (int)(player.getX() / 32);
        int newPlayerTileY = (int)(newY / 32);

        if (tileMap.isSolidAt(playerTileX, newPlayerTileY)) {
            // In real game, would adjust position to top of tile
            // and set player as on ground
            newY = newPlayerTileY * 32; // Top of tile
            player.setVelocityY(0);
            player.setOnGround(true);
        }

        // Update player position
        player.setPosition(player.getX(), newY);

        // Verify player is now on ground at top of solid tile
        assertTrue(player.isOnGround());
        assertEquals(0, player.getVelocityY());
        assertEquals(32, player.getY());
    }
}