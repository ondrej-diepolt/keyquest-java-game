package ProcessTests;

import cz.cvut.fel.pjv.keyquest_gameengine.Model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PlayerDamageProcessTest {

    private Player player;
    private Spike spike;
    private NPC npc;
    private Tile deadlyTile;

    @BeforeEach
    void setUp() {
        player = new Player(100, 100, 1.0);
        spike = new Spike(200, 100, "spike1", null, 1.0);
        npc = new NPC(300, 100, null, 1.0, true);
        deadlyTile = new Tile(4, null, false, true); // Deadly tile
    }

    @Test
    void testSpikeDamagesPlayer() {
        assertEquals(5, player.getLives());
        assertFalse(player.isInvulnerable());

        // Move player onto spike
        player.setPosition(spike.getX(), spike.getY());

        // Check if player collides with spike
        if (isPlayerCollidingWithSpike(player, spike)) {
            player.takeDamage();
        }

        // Player should lose one life and become invulnerable
        assertEquals(4, player.getLives());
        assertTrue(player.isInvulnerable());
        assertTrue(player.getVelocityY() < 0); // Bounce effect
    }

    @Test
    void testInvulnerabilityPreventsMultipleDamage() {
        assertEquals(5, player.getLives());

        // First damage
        player.takeDamage();
        assertEquals(4, player.getLives());
        assertTrue(player.isInvulnerable());

        // Try to damage 10 times rapidly while invulnerable
        for (int i = 0; i < 10; i++) {
            player.takeDamage();
        }

        // Should still have 4 lives due to invulnerability
        assertEquals(4, player.getLives());
        assertTrue(player.isInvulnerable());
    }

    @Test
    void testMultipleDamageSourcesWithInvulnerability() {
        assertEquals(5, player.getLives());

        // Damage from spike - player becomes invulnerable
        player.setPosition(spike.getX(), spike.getY());
        if (isPlayerCollidingWithSpike(player, spike) && !player.isInvulnerable()) {
            player.takeDamage();
        }
        assertEquals(4, player.getLives());
        assertTrue(player.isInvulnerable());

        // Try damage from NPC while invulnerable - should not work
        player.setPosition(npc.getX(), npc.getY());
        player.takeDamage(); // takeDamage checks invulnerability internally

        // Try damage from SPIKE while invulnerable - should not work
        player.setPosition(spike.getX(), spike.getY());
        player.takeDamage(); // takeDamage checks invulnerability internally

        // Lives should remain the same
        assertEquals(4, player.getLives());

    }

    @Test
    void testPlayerDeathAfterLosingAllLives() {
        // Set player to 1 life
        player.setLives(1);
        assertTrue(player.isAlive());

        // Take final damage
        player.takeDamage();

        // Player should be dead
        assertEquals(0, player.getLives());
        assertFalse(player.isAlive());
    }

    @Test
    void testDamageFromAllSourcesTillDeath() {
        // Start fresh with new player for clean test
        Player testPlayer = new Player(100, 100, 1.0);
        assertEquals(5, testPlayer.getLives());

        // Damage 1: Spike
        testPlayer.takeDamage();
        assertEquals(4, testPlayer.getLives());

        // Create new player to bypass invulnerability
        testPlayer = new Player(100, 100, 1.0);
        testPlayer.setLives(4);

        // Damage 2: NPC
        testPlayer.takeDamage();
        assertEquals(3, testPlayer.getLives());

        // Continue pattern until death
        testPlayer = new Player(100, 100, 1.0);
        testPlayer.setLives(3);
        testPlayer.takeDamage();

        testPlayer = new Player(100, 100, 1.0);
        testPlayer.setLives(2);
        testPlayer.takeDamage();

        testPlayer = new Player(100, 100, 1.0);
        testPlayer.setLives(1);
        testPlayer.takeDamage();

        // Final state
        assertEquals(0, testPlayer.getLives());
        assertFalse(testPlayer.isAlive());
    }

    // Helper method to check spike collision (simplified)
    private boolean isPlayerCollidingWithSpike(Player player, Spike spike) {
        return Math.abs(player.getX() - spike.getX()) < 30 &&
                Math.abs(player.getY() - spike.getY()) < 30;
    }

}