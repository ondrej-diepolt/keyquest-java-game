package cz.cvut.fel.pjv.keyquest_gameengine.View;

import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class GameView {
    private final Stage stage;
    private Canvas canvas;
    private GraphicsContext gc;
    private Scene scene;

    private PauseMenuCallback pauseMenuCallback;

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

    public interface PauseMenuCallback {
        void onContinueClicked();
        void onRestartClicked();
        void onSaveGameClicked();
    }

    public void renderPauseMenu() {
        StackPane root = (StackPane) scene.getRoot();

        while (root.getChildren().size() > 1) {
            root.getChildren().remove(1);
        }

        double screenWidth = scene.getWidth();
        double screenHeight = scene.getHeight();

        gc.setFill(new javafx.scene.paint.Color(0, 0, 0, 0.7));
        gc.fillRect(0, 0, screenWidth, screenHeight);

        gc.setFill(javafx.scene.paint.Color.WHITE);
        gc.setFont(FontManager.getBoldFont(36));
        gc.setTextAlign(javafx.scene.text.TextAlignment.CENTER);
        gc.fillText("Game Paused", screenWidth / 2, screenHeight / 2 - 120);

        Button continueButton = new Button("Continue");
        Button restartButton = new Button("Restart");
        Button saveButton = new Button("Save Game");

        continueButton.setPrefWidth(200);
        continueButton.setPrefHeight(50);
        continueButton.setFont(FontManager.getFont(20));

        restartButton.setPrefWidth(200);
        restartButton.setPrefHeight(50);
        restartButton.setFont(FontManager.getFont(20));

        saveButton.setPrefWidth(200);
        saveButton.setPrefHeight(50);
        saveButton.setFont(FontManager.getFont(20));

        applyButtonStyle(continueButton);
        applyButtonStyle(saveButton);
        applyButtonStyle(restartButton);

        VBox buttonBox = new VBox(20);
        buttonBox.getChildren().addAll(continueButton, restartButton, saveButton);
        buttonBox.setAlignment(javafx.geometry.Pos.CENTER);

        continueButton.setOnAction(e -> {
            clearPauseMenu();

            if (pauseMenuCallback != null) {
                pauseMenuCallback.onContinueClicked();
            }
        });

        restartButton.setOnAction(e -> {
            clearPauseMenu();

            if (pauseMenuCallback != null) {
                pauseMenuCallback.onRestartClicked();
            }
        });

        saveButton.setOnAction(e -> {
            if (pauseMenuCallback != null) {
                pauseMenuCallback.onSaveGameClicked();
            }
        });

        root.getChildren().add(buttonBox);
    }

    private void applyButtonStyle(Button button) {
        String baseStyle = getButtonBaseStyle();
        String bgColor = "#555555";
        String textColor = "white";

        button.setStyle(baseStyle + "-fx-background-color: " + bgColor + "; -fx-text-fill: " + textColor + ";");

        setupHoverEffect(button, bgColor, textColor);
    }

    private void setupHoverEffect(Button button, String bgColor, String textColor) {
        button.setOnMouseEntered(null);
        button.setOnMouseExited(null);

        button.setOnMouseEntered(e -> {
            String baseStyle = getButtonBaseStyle();
            button.setStyle(baseStyle +
                    "-fx-background-color: " + bgColor + "; " +
                    "-fx-text-fill: " + textColor + "; " +
                    "-fx-border-color: black;");
        });

        button.setOnMouseExited(e -> {
            String baseStyle = getButtonBaseStyle();
            button.setStyle(baseStyle +
                    "-fx-background-color: " + bgColor + "; " +
                    "-fx-text-fill: " + textColor + "; " +
                    "-fx-border-color: transparent;");
        });
    }

    // Přidaná metoda pro základní styl tlačítek (zkopírováno z MainMenu)
    private String getButtonBaseStyle() {
        return "-fx-focus-color: transparent; " +
                "-fx-faint-focus-color: transparent; " +
                "-fx-border-color: transparent; " +
                "-fx-border-width: 1px; " +
                "-fx-border-radius: 3px; " +
                "-fx-background-radius: 3px; " +
                "-fx-cursor: hand; " +
                "-fx-padding: 5px 15px; ";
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
        gc.setFont(FontManager.getBoldFont(36));
        gc.setTextAlign(javafx.scene.text.TextAlignment.CENTER);
        gc.fillText("You Died!", screenWidth / 2, screenHeight / 2 - 20);

        gc.setFont(FontManager.getFont(20));
        gc.fillText("Press Space to Restart", screenWidth / 2, screenHeight / 2 + 20);

        gc.setTextAlign(javafx.scene.text.TextAlignment.LEFT);
    }

    public void renderWinScreen(int completionTime) {
        double screenWidth = scene.getWidth();
        double screenHeight = scene.getHeight();

        gc.setFill(new javafx.scene.paint.Color(0, 0.73, 0, 0.7)); // Zelené pozadí
        gc.fillRect(0, 0, screenWidth, screenHeight);

        gc.setFill(javafx.scene.paint.Color.WHITE);
        gc.setFont(FontManager.getBoldFont(36));
        gc.setTextAlign(javafx.scene.text.TextAlignment.CENTER);
        gc.fillText("Level Complete!", screenWidth / 2, screenHeight / 2 - 50);

        int minutes = completionTime / 60;
        int seconds = completionTime % 60;
        String timeText = String.format("Time: %02d:%02d", minutes, seconds);

        gc.setFont(FontManager.getFont(24));
        gc.fillText(timeText, screenWidth / 2, screenHeight / 2);

        gc.setFont(FontManager.getFont(20));
        gc.fillText("Press Space to Return to Main Menu", screenWidth / 2, screenHeight / 2 + 50);

        gc.setTextAlign(javafx.scene.text.TextAlignment.LEFT);
    }

    public GraphicsContext getGraphicsContext() {
        return gc;
    }

    public Scene getScene() {
        return scene;
    }

    public void setPauseMenuCallback(PauseMenuCallback callback) {
        this.pauseMenuCallback = callback;
    }

    public void clearPauseMenu() {
        StackPane root = (StackPane) scene.getRoot();

        while (root.getChildren().size() > 1) {
            root.getChildren().remove(1);
        }
    }

    public void drawHitbox(double x, double y, double width, double height, javafx.scene.paint.Color color) {
        gc.save();

        // Set the stroke color and style
        gc.setStroke(color);
        gc.setLineWidth(2);
        gc.setLineDashes(4, 4);

        // Draw the rectangle outline
        gc.strokeRect(x, y, width, height);

        // Restore the graphics context to its previous state
        gc.restore();
    }
}