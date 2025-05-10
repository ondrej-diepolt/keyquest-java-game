package ProcessTests;

import cz.cvut.fel.pjv.keyquest_gameengine.Model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class LevelCompletionProcessTest {

    private Player player;
    private Key key;
    private Gate gate;
    private List<KeyFragment> keyFragments;

    @BeforeEach
    void setUp() {
        // Create player at starting position
        player = new Player(100, 100, 1.0);

        // Create key without image
        key = new Key(200, 200, "test_key", "level1_key", null, 1.0, false);
        List<String> requiredFragments = new ArrayList<>();
        requiredFragments.add("fragment1");
        requiredFragments.add("fragment2");
        requiredFragments.add("fragment3");
        key.setRequiredFragments(requiredFragments);

        // Create key fragments near player position
        keyFragments = new ArrayList<>();
        keyFragments.add(new KeyFragment(100, 100, "frag1", "fragment1", null, 1.0, true));
        keyFragments.add(new KeyFragment(200, 100, "frag2", "fragment2", null, 1.0, true));
        keyFragments.add(new KeyFragment(300, 100, "frag3", "fragment3", null, 1.0, true));

        // Create gate
        gate = new Gate(500, 100, "test_gate", null, null, 1.0);
    }

    @Test
    void testCompleteLevel_SimulateGameplay() {
        assertTrue(player.getInventory().isEmpty());
        assertFalse(player.hasCompleteKey());

        // Collect all fragments
        for (KeyFragment fragment : keyFragments) {
            // Player moves to fragment position
            player.setPosition(fragment.getX(), fragment.getY());
            player.setOnGround(true);
            player.crouch();

            // Check if player is over item and crouching
            if (isPlayerOverItem(player, fragment) && player.isCrouching()) {
                player.pickupItem(fragment);
                fragment.setCollected(true);
            }

            player.standUp();
        }

        assertEquals(3, player.getInventory().size());

        // Check if player has all fragments needed for the key
        assertTrue(playerHasAllFragments());

        // Simulate crafting key (press E)
        if (playerHasAllFragments()) {
            key.setHasAllFragments(true);
            key.setVisible(true);

            // Key appears at player position
            key.setPosition(player.getX(), player.getY());

            // Player picks up the key
            player.crouch();
            player.pickupItem(key);
            player.setHaveCompleteKey(true);
            player.standUp();
        }

        assertTrue(player.hasCompleteKey());

        // Simulate opening gate (press E at gate)
        player.setPosition(gate.getX(), gate.getY());

        if (player.hasCompleteKey() && isPlayerNearGate(player, gate)) {
            gate.openGate();
        }

        assertFalse(gate.getClosed());
    }

    @Test
    void testCannotPickupItem_WhileInAir() {
        assertTrue(player.getInventory().isEmpty());

        // Try to collect all fragments while in air
        for (KeyFragment fragment : keyFragments) {
            // Player moves to fragment position but is in air
            player.setPosition(fragment.getX(), fragment.getY());
            player.setOnGround(false);  // Player is jumping/falling
            player.crouch();

            // Check if player is over item and crouching but NOT on ground
            if (isPlayerOverItem(player, fragment) && player.isCrouching() && player.isOnGround()) {
                player.pickupItem(fragment);
                fragment.setCollected(true);
            }

            player.standUp();
        }

        // Should not have collected anything while in air
        assertEquals(0, player.getInventory().size());

        // Now collect fragments properly while on ground
        for (KeyFragment fragment : keyFragments) {
            // Player moves to fragment position
            player.setPosition(fragment.getX(), fragment.getY());
            player.setOnGround(true);  // Player is on ground now
            player.crouch();

            // Check if player is over item and crouching and on ground
            if (isPlayerOverItem(player, fragment) && player.isCrouching() && player.isOnGround()) {
                player.pickupItem(fragment);
                fragment.setCollected(true);
            }

            player.standUp();
        }

        // Now should have all fragments
        assertEquals(3, player.getInventory().size());
    }

    // Helper method to check collision (simplified)
    private boolean isPlayerOverItem(Player player, Item item) {
        return player.getX() == item.getX() && player.getY() == item.getY();
    }

    // Helper method to check if player has all fragments
    private boolean playerHasAllFragments() {
        int collectedFragments = 0;
        for (Item item : player.getInventory()) {
            if (item instanceof KeyFragment) {
                collectedFragments++;
            }
        }
        return collectedFragments == key.getRequiredFragmentIds().size();
    }

    // Helper method to check if player is near gate
    private boolean isPlayerNearGate(Player player, Gate gate) {
        double distance = Math.abs(player.getX() - gate.getX()) + Math.abs(player.getY() - gate.getY());
        return distance < 50; // 50 pixels threshold
    }
}