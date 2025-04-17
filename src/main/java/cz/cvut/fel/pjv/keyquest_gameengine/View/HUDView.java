package cz.cvut.fel.pjv.keyquest_gameengine.View;

import cz.cvut.fel.pjv.keyquest_gameengine.Model.Item;
import cz.cvut.fel.pjv.keyquest_gameengine.Model.Key;
import cz.cvut.fel.pjv.keyquest_gameengine.Model.KeyFragment;
import cz.cvut.fel.pjv.keyquest_gameengine.Model.Player;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.ArrayList;
import java.util.List;

public class HUDView {
    private GraphicsContext gc;
    private Image heartImage;

    private final double panelHeight = 60;
    private double panelWidth;
    private double panelY;

    // Inventory slot constants
    private final double SLOT_SIZE = 40;
    private final double SLOT_PADDING = 5;
    private final double SLOT_SPACING = 10;
    private final Color EMPTY_SLOT_COLOR = new Color(0.2, 0.2, 0.2, 0.7);
    private final Color SLOT_BORDER_COLOR = new Color(0.6, 0.6, 0.6, 1.0);

    private List<KeyFragment> keyFragments = new ArrayList<>();
    private Key key;

    private final Color panelBackgroundColor = new Color(0.3, 0.3, 0.3, 1.0);
    private final Color panelBorderColor = new Color(0.8, 0.8, 0.8, 1.0);

    public HUDView(GraphicsContext gc, double screenWidth, double screenHeight) {
        this.gc = gc;
        this.panelWidth = screenWidth;
        this.panelY = screenHeight - panelHeight;
        heartImage = new Image("heart.png");
    }

    /**
     * Initialize inventory slots with references to the actual items
     */
    public void initializeInventory(List<KeyFragment> fragments, Key key) {
        this.keyFragments = new ArrayList<>(fragments);
        this.key = key;
    }

    public void render(Player player) {
        drawPanel();
        drawHearts(player.getLives(), Player.getINITIAL_LIVES());
        drawInventorySlots(player);
    }

    public void drawPanel() {
        gc.setFill(panelBackgroundColor);
        gc.fillRect(0, panelY, panelWidth, panelHeight);

        // panel border
        gc.setStroke(panelBorderColor);
        gc.setLineWidth(2);
        gc.strokeRect(0, panelY, panelWidth, panelHeight);
    }

    private void drawHearts(int lives, int maxLives) {
        for (int i = 0; i < maxLives; i++) {
            if (i < lives) {
                gc.drawImage(heartImage, 10 + (i * 35), panelY + 15, 40, 40);
            }
        }
    }

    /**
     * Draw inventory slots with items if they're collected
     */
    private void drawInventorySlots(Player player) {
        int totalSlots = keyFragments.size() + 1; // +1 for key

        double totalWidth = (totalSlots * SLOT_SIZE) + ((totalSlots - 1) * SLOT_SPACING);
        double startX = (panelWidth - totalWidth) / 2;
        double slotY = panelY + (panelHeight - SLOT_SIZE) / 2;

        List<Item> playerInventory = player.getInventory();

        for (int i = 0; i < keyFragments.size(); i++) {
            KeyFragment fragment = keyFragments.get(i);
            double slotX = startX + (i * (SLOT_SIZE + SLOT_SPACING));

            // Always draw the empty slot
            drawEmptySlot(slotX, slotY);

            // Check if player has this fragment
            boolean hasVisibleFragment = false;
            for (Item item : playerInventory) {
                if (item instanceof KeyFragment) {
                    KeyFragment playerFragment = (KeyFragment) item;
                    if (playerFragment.getFragmentId().equals(fragment.getFragmentId())
                            && playerFragment.isVisible()) {
                        hasVisibleFragment = true;
                        break;
                    }
                }
            }

            // If player has the fragment, draw it in the slot
            if (hasVisibleFragment && fragment.getSprite() != null) {
                double itemSize = SLOT_SIZE - (2 * SLOT_PADDING);
                drawItem(
                        fragment.getSprite(),
                        slotX + SLOT_PADDING,
                        slotY + SLOT_PADDING,
                        itemSize,
                        itemSize
                );
            }
        }

        double keySlotX = startX + (keyFragments.size() * (SLOT_SIZE + SLOT_SPACING));
        drawEmptyKeySlot(keySlotX, slotY);

        boolean hasKey = false;
        for (Item item : playerInventory) {
            if (item.getId().contains("key_")) {
                hasKey = true;
                break;
            }
        }

        if (hasKey && key != null && key.getSprite() != null) {
            double itemSize = SLOT_SIZE - (2 * SLOT_PADDING);
            drawItem(
                    key.getSprite(),
                    keySlotX + SLOT_PADDING,
                    slotY + SLOT_PADDING,
                    itemSize,
                    itemSize
            );
        }
    }

    /**
     * Draw an empty inventory slot
     */
    private void drawEmptySlot(double x, double y) {
        gc.setFill(EMPTY_SLOT_COLOR);
        gc.fillRect(x, y, SLOT_SIZE, SLOT_SIZE);

        // Draw slot border
        gc.setStroke(SLOT_BORDER_COLOR);
        gc.setLineWidth(1);
        gc.strokeRect(x, y, SLOT_SIZE, SLOT_SIZE);
    }

    /**
     * Draw an empty key slot (slightly different style)
     */
    private void drawEmptyKeySlot(double x, double y) {
        gc.setFill(EMPTY_SLOT_COLOR);
        gc.fillRect(x, y, SLOT_SIZE, SLOT_SIZE);

        gc.setStroke(Color.GOLD);
        gc.setLineWidth(2);
        gc.strokeRect(x, y, SLOT_SIZE, SLOT_SIZE);
    }

    /**
     * Draw an item at a specific position
     */
    public void drawItem(Image itemImage, double x, double y, double width, double height) {
        gc.setImageSmoothing(false);
        gc.drawImage(itemImage, x, y, width, height);
    }

    /**
     * Draws the timer on the right side of the panel
     * @param elapsedSeconds Total elapsed time in seconds
     */
    public void drawTimer(int elapsedSeconds) {
        int minutes = elapsedSeconds / 60;
        int seconds = elapsedSeconds % 60;
        String timeText = String.format("%02d:%02d", minutes, seconds);

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 24));

        double textX = panelWidth - 100;
        double textY = panelY + (panelHeight / 2) + 8;

        gc.fillText(timeText, textX, textY);
    }

    /**
     * Gets the panel height
     * @return Height of the bottom panel
     */
    public double getPanelHeight() {
        return panelHeight;
    }

    /**
     * Gets the Y position of the panel
     * @return Y coordinate of the top of the panel
     */
    public double getPanelY() {
        return panelY;
    }
}