package UnitTests;

import cz.cvut.fel.pjv.keyquest_gameengine.Model.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PlayerTest {

    private Player player;

    @BeforeEach
    void setUp() {
        player = new Player(0, 0, 1.0);
    }

    @Test
    void takeDamage_PlayerWithFullLives_DecreasesLivesAndBecomesInvulnerable() {
        int initialLives = player.getLives();
        assertFalse(player.isInvulnerable());

        player.takeDamage();

        assertEquals(initialLives - 1, player.getLives());
        assertTrue(player.isInvulnerable());
        assertNotEquals(0, player.getVelocityY());
    }

    @Test
    void takeDamage_InvulnerablePlayer_NoDamageDealt() {
        // ARRANGE
        player.takeDamage();
        int livesAfterFirstHit = player.getLives();

        player.takeDamage();

        // ASSERT
        assertEquals(livesAfterFirstHit, player.getLives());
    }

    @Test
    void takeDamage_PlayerWithOneLive_PlayerDies() {
        // ARRANGE
        player.setLives(1);

        // ACT
        player.takeDamage();

        // ASSERT
        assertEquals(0, player.getLives());
        assertFalse(player.isAlive());
    }

    @Test
    void jump_PlayerOnGround_StartsJumping() {
        // ARRANGE
        player.setOnGround(true);

        // ACT
        player.jump();

        // ASSERT
        assertTrue(player.isJumping());
        assertFalse(player.isOnGround());
        assertTrue(player.getVelocityY() < 0);
    }

    @Test
    void jump_PlayerInAir_NoDoubleJump() {
        // ARRANGE
        player.setOnGround(false);
        player.setJumping(true);
        double initialVelocity = 5.0;
        player.setVelocityY(initialVelocity);

        // ACT
        player.jump();

        // ASSERT
        assertTrue(player.isJumping());
        assertEquals(initialVelocity, player.getVelocityY());
    }
}