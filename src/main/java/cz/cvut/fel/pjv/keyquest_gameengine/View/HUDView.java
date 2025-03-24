package cz.cvut.fel.pjv.keyquest_gameengine.View;

import cz.cvut.fel.pjv.keyquest_gameengine.Model.Player;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

public class HUDView {
    private GraphicsContext gc;
    private Image heartImage;

    private final double panelHeight = 60;
    private double panelWidth;
    private double panelY;

    private final Color panelBackgroundColor = new Color(0.3, 0.3, 0.3, 1.0);
    private final Color panelBorderColor = new Color(0.8, 0.8, 0.8, 1.0);

    public HUDView(GraphicsContext gc,double screenWidth, double screenHeight) {
        this.gc = gc;
        this.panelWidth = screenWidth;
        this.panelY = screenHeight - panelHeight;
        heartImage = new Image("heart.png");
    }

    public void render(Player player) {
        drawPanel();
        drawHearts(player.getLives(), Player.getINITIAL_LIVES());

    }

    public void drawPanel(){
        gc.setFill(panelBackgroundColor);
        gc.fillRect(0, panelY, panelWidth, panelHeight);

        // Draw panel border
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

    public void updateDimensions(double screenWidth, double screenHeight) {
        this.panelWidth = screenWidth;
        this.panelY = screenHeight - panelHeight;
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
