package cz.cvut.fel.pjv.keyquest_gameengine.View;

import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class GameView {
    private final Stage stage;
    private Canvas canvas;
    private GraphicsContext gc;
    private Scene scene;

    public GameView(Stage stage) {
        this.stage = stage;
    }

    public void initializeScene(double width, double height) {
        canvas = new Canvas(width, height);
        gc = canvas.getGraphicsContext2D();

        StackPane root = new StackPane(canvas);
        scene = new Scene(root, width, height);

        stage.setTitle("KeyQuest");
        stage.setResizable(false);
        stage.setScene(scene);
        stage.show();
    }

    public void drawBackground(Image backgroundImage) {
        gc.drawImage(backgroundImage, 0, 0);
    }

    public void drawCharacter(Image characterImage, double x, double y, double width, double height, boolean facingRight) {
        gc.setImageSmoothing(false);
        gc.drawImage(characterImage, x, y, width, height);
        gc.restore();
    }

    public void drawItem(Image itemImage, double x, double y, double width, double height) {
        gc.setImageSmoothing(false);
        gc.drawImage(itemImage, x, y, width, height);
    }

    public void drawTile(Image tileImage, double x, double y, double width, double height) {
        if (tileImage != null) {
            // Cast to int to ensure pixel-perfect positioning
            int pixelX = (int)x;
            int pixelY = (int)y;
            // Draw with exact tile size
            gc.drawImage(tileImage, pixelX, pixelY, width, height);
        }
    }

    public void drawNPC(Image npcImage, double x, double y, double width, double height) {
        gc.setImageSmoothing(false);
        gc.drawImage(npcImage, x, y, width, height);
        gc.restore();
    }
    /**
     * Displays a simple pause text overlay when the game is paused.
     */
    public void renderPauseMenu() {
        double screenWidth = scene.getWidth();
        double screenHeight = scene.getHeight();

        gc.setFill(new javafx.scene.paint.Color(0, 0, 0, 0.7));
        gc.fillRect(0, 0, screenWidth, screenHeight);

        gc.setFill(javafx.scene.paint.Color.WHITE);
        gc.setFont(new javafx.scene.text.Font("Arial", 36));
        gc.setTextAlign(javafx.scene.text.TextAlignment.CENTER);
        gc.fillText("Game Paused", screenWidth / 2, screenHeight / 2 - 20);
        gc.setFont(new javafx.scene.text.Font("Arial", 20));
        gc.fillText("Press Esc to Resume", screenWidth / 2, screenHeight / 2 + 20);

        gc.setTextAlign(javafx.scene.text.TextAlignment.LEFT);
    }

    public void renderDeathAnimation() {
//        1. Close up
//        2. Death Animation
//        3.DeathScreen
        renderDeathScreen();
    }

    /**
     * Displays a death screen when the player loses all lives.
     */
    public void renderDeathScreen() {
        double screenWidth = scene.getWidth();
        double screenHeight = scene.getHeight();

        gc.setFill(new javafx.scene.paint.Color(0.73, 0, 0, 0.7));
        gc.fillRect(0, 0, screenWidth, screenHeight);

        gc.setFill(javafx.scene.paint.Color.WHITE);
        gc.setFont(new javafx.scene.text.Font("Arial", 36));
        gc.setTextAlign(javafx.scene.text.TextAlignment.CENTER);
        gc.fillText("You Died!", screenWidth / 2, screenHeight / 2 - 20);

        gc.setFont(new javafx.scene.text.Font("Arial", 20));
        gc.fillText("Press Space to Restart", screenWidth / 2, screenHeight / 2 + 20);

        gc.setTextAlign(javafx.scene.text.TextAlignment.LEFT);
    }

    public GraphicsContext getGraphicsContext() {
        return gc;
    }

    public Scene getScene() {
        return scene;
    }

    public void drawHitbox(double x, double y, double width, double height, javafx.scene.paint.Color color) {
        gc.save();

        // Set the stroke color and style
        gc.setStroke(color);
        gc.setLineWidth(2);
        gc.setLineDashes(4, 4); // Optional: makes a dashed line for better visibility

        // Draw the rectangle outline
        gc.strokeRect(x, y, width, height);

        // Restore the graphics context to its previous state
        gc.restore();
    }
}