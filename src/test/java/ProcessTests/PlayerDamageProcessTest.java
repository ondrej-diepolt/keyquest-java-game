package ProcessTests;

import cz.cvut.fel.pjv.keyquest_gameengine.Model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Process test for player damage mechanics.
 * Tests the flow of different damage sources, invulnerability mechanics,
 * and death conditions in the game.
 */
public class PlayerDamageProcessTest {

    private Player player;
    private Spike spike;
    private NPC zombie;
    private TileMap tileMap;
    private int initialLives;

    @BeforeEach
    void setUp() {
        // Create player
        player = new Player(100, 100, 1.0);
        initialLives = player.getLives(); // Should be 5 by default

        // Create spike obstacle
        spike = new Spike(200, 100, "spike1", null, 1.0);

        // Create hostile NPC
        zombie = new NPC(300, 100, null, 1.0, true);

        // Set up a simple tile map with a deadly tile
        int[][] mapData = {
                {0, 0, 0},   // Normal tiles
                {0, 4, 0},   // Middle has deadly tile (id 4)
                {1, 1, 1}    // Solid ground
        };
        tileMap = new TileMap(mapData, 32, 32);

        // Add tile definitions
        java.util.Map<Integer, Tile> tileDefinitions = new java.util.HashMap<>();
        tileDefinitions.put(0, new Tile(0, null, false, false)); // Air
        tileDefinitions.put(1, new Tile(1, null, true, false));  // Solid
        tileDefinitions.put(4, new Tile(4, null, false, true));  // Deadly

        tileMap.populateTileMap(tileDefinitions);
    }

    @Test
    void testDamageProcessFromSpikes() {
        // Verify initial state
        assertEquals(initialLives, player.getLives());
        assertFalse(player.isInvulnerable());

        // Simulate player walking into a spike
        player.setPosition(spike.getX(), spike.getY());

        // Check for collision and handle it
        if (isPlayerCollidingWithSpike(player, spike)) {
            player.takeDamage();
        }

        // Verify player took damage and is now invulnerable
        assertEquals(initialLives - 1, player.getLives());
        assertTrue(player.isInvulnerable());

        // Simulate additional collision while invulnerable - should not take damage
        if (isPlayerCollidingWithSpike(player, spike) && !player.isInvulnerable()) {
            player.takeDamage();
        }

        // Verify player didn't take additional damage
        assertEquals(initialLives - 1, player.getLives(),
                "Player should not take damage while invulnerable");
    }

    @Test
    void testDamageProcessFromNPC() {
        // Initial state
        assertEquals(initialLives, player.getLives());

        // Player collides with enemy NPC
        player.setPosition(zombie.getX(), zombie.getY());

        // Side collision with enemy damages the player
        if (isCollidingWithNPC(player, zombie)) {
            player.takeDamage();
        }

        // Verify damage and invulnerability
        assertEquals(initialLives - 1, player.getLives());
        assertTrue(player.isInvulnerable());

        // Player jumps on NPC's head - should kill NPC, not damage player
        // First set player above NPC
        player.setPosition(zombie.getX(), zombie.getY() - 30);
        player.setVelocityY(5.0); // Falling

        if (isJumpingOnNPCHead(player, zombie)) {
            zombie.setDead(true);
            player.setVelocityY(-7.0); // Bounce
        }

        // Verify NPC is dead and player didn't lose more lives
        assertTrue(zombie.isAlive() == false);
        assertEquals(initialLives - 1, player.getLives());
    }

    @Test
    void testDamageProcessFromDeadlyTile() {
        // Position player above deadly tile
        int deadlyTileX = 1;
        int deadlyTileY = 1;
        player.setPosition(deadlyTileX * 32, 0);

        // Simulate falling onto the deadly tile
        player.setPosition(player.getX(), deadlyTileY * 32);

        // Check collision with deadly tile
        int playerTileX = (int)(player.getX() / tileMap.getTileWidth());
        int playerTileY = (int)(player.getY() / tileMap.getTileHeight());

        if (tileMap.isDeadlyAt(playerTileX, playerTileY)) {
            player.takeDamage();
        }

        // Verify player took damage
        assertEquals(initialLives - 1, player.getLives());
        assertTrue(player.isInvulnerable());
    }

    @Test
    void testDeathAfterMultipleDamage() {
        // Set player to 1 life
        player.setLives(1);
        assertTrue(player.isAlive());

        // Take final damage
        player.takeDamage();

        // Verify player is dead
        assertEquals(0, player.getLives());
        assertFalse(player.isAlive());
    }

    // Helper methods (simplified from GameController's methods)

    private boolean isPlayerCollidingWithSpike(Player player, Spike spike) {
        // Simple collision detection using distances
        return Math.abs(player.getX() - spike.getX()) < 30 &&
                Math.abs(player.getY() - spike.getY()) < 30;
    }

    private boolean isCollidingWithNPC(Player player, NPC npc) {
        // Simple collision detection using distances
        return Math.abs(player.getX() - npc.getX()) < 30 &&
                Math.abs(player.getY() - npc.getY()) < 30;
    }

    private boolean isJumpingOnNPCHead(Player player, NPC npc) {
        // Check if player is above NPC and falling
        return Math.abs(player.getX() - npc.getX()) < 30 &&
                player.getY() + player.getHeight() - 5 <= npc.getY() &&
                player.getVelocityY() > 0;
    }
}