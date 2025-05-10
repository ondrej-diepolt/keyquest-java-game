package UnitTests;

import cz.cvut.fel.pjv.keyquest_gameengine.Model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.List;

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

    @Test
    void pickupItem_WhenPickingUpKeyFragment_ShouldCallGetFragmentId() {
        // ARRANGE
        KeyFragment mockFragment = mock(KeyFragment.class);
        when(mockFragment.getFragmentId()).thenReturn("fragment1");
        when(mockFragment.getId()).thenReturn("key_fragment_1");

        // ACT
        player.pickupItem(mockFragment);

        // ASSERT
        List<Item> inventory = player.getInventory();
        assertTrue(inventory.contains(mockFragment));
        verify(mockFragment).getFragmentId();
    }

    @Test
    void pickupItem_MultipleItems_ShouldMaintainInventoryOrder() {
        // ARRANGE
        Item item1 = mock(Item.class);
        Item item2 = mock(Item.class);
        KeyFragment fragment = mock(KeyFragment.class);

        when(item1.getId()).thenReturn("item1");
        when(item2.getId()).thenReturn("item2");
        when(fragment.getFragmentId()).thenReturn("fragment1");

        // ACT
        player.pickupItem(item1);
        player.pickupItem(fragment);
        player.pickupItem(item2);

        // ASSERT
        List<Item> inventory = player.getInventory();
        assertEquals(3, inventory.size());
        assertEquals(item1, inventory.get(0));
        assertEquals(fragment, inventory.get(1));
        assertEquals(item2, inventory.get(2));
    }

    @Test
    void pickupItem_WhenPickingUpCompleteKey_ShouldSetHasCompleteKey() {
        // ARRANGE
        Key mockKey = mock(Key.class);
        when(mockKey.getId()).thenReturn("complete_key");
        assertFalse(player.hasCompleteKey());

        // ACT
        player.pickupItem(mockKey);

        // ASSERT
        assertTrue(player.getInventory().contains(mockKey));
        assertTrue(player.hasCompleteKey());
    }

    @Test
    void setHaveCompleteKey_WhenRemovingKeyStatus_ShouldKeepKeyInInventory() {
        // ARRANGE
        Key mockKey = mock(Key.class);
        when(mockKey.getId()).thenReturn("complete_key");
        player.pickupItem(mockKey);
        assertTrue(player.hasCompleteKey()); // ověříme výchozí stav

        // ACT
        player.setHaveCompleteKey(false);

        // ASSERT
        assertTrue(player.getInventory().contains(mockKey)); // klíč zůstává v inventáři
        assertFalse(player.hasCompleteKey()); // ale status je false
    }
}