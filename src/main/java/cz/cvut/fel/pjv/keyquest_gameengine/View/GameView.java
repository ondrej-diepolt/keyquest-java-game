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

    public void drawCharacter(Image characterImage, double x, double y, double width, double height) {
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

    public GraphicsContext getGraphicsContext() {
        return gc;
    }

    public Scene getScene() {
        return scene;
    }
}