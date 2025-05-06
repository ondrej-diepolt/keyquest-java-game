package cz.cvut.fel.pjv.keyquest_gameengine.View;

import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Handles rendering of the game's graphical elements.
 *
 * This class is responsible for drawing all visual components including the game world,
 * characters, items, and UI overlays. It manages the JavaFX stage and scene,
 * providing methods to render game elements with proper positioning and scaling.
 * It also handles the rendering of special screens like pause menu, death screen,
 * and win screen.
 *
 * The GameView forms part of the MVC pattern, serving as the View component
 * that translates the game model into visible elements for the player.
 */
public class GameView {
    private final Stage stage;
    private Canvas canvas;
    private GraphicsContext gc;
    private Scene scene;

    private PauseMenuCallback pauseMenuCallback;

    /**
     * Creates a new GameView attached to the specified stage.
     *
     * @param stage The JavaFX stage to render the game on
     */
    public GameView(Stage stage) {
        this.stage = stage;
    }

    /**
     * Initializes the game scene with specified dimensions.
     * Creates a canvas and graphics context for rendering.
     *
     * @param width Width of the game viewport in pixels
     * @param height Height of the game viewport in pixels
     */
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

    /**
     * Draws the background image.
     *
     * @param backgroundImage Image to use as the background
     */
    public void drawBackground(Image backgroundImage) {
        gc.drawImage(backgroundImage, 0, 0);
    }

    /**
     * Draws the player character with proper orientation.
     *
     * @param characterImage The sprite image to draw
     * @param x X-coordinate for drawing
     * @param y Y-coordinate for drawing
     * @param width Width of the character in pixels
     * @param height Height of the character in pixels
     * @param facingRight True if character should face right, false if left
     */
    public void drawCharacter(Image characterImage, double x, double y, double width, double height, boolean facingRight) {
        gc.setImageSmoothing(false);
        gc.drawImage(characterImage, x, y, width, height);
        gc.restore();
    }

    /**
     * Draws an item in the game world.
     *
     * @param itemImage The sprite image to draw
     * @param x X-coordinate for drawing
     * @param y Y-coordinate for drawing
     * @param width Width of the item in pixels
     * @param height Height of the item in pixels
     */
    public void drawItem(Image itemImage, double x, double y, double width, double height) {
        gc.setImageSmoothing(false);
        gc.drawImage(itemImage, x, y, width, height);
    }

    /**
     * Draws a single tile of the level map.
     * Ensures pixel-perfect positioning for tile-based rendering.
     *
     * @param tileImage The tile image to draw
     * @param x X-coordinate for drawing
     * @param y Y-coordinate for drawing
     * @param width Width of the tile in pixels
     * @param height Height of the tile in pixels
     */
    public void drawTile(Image tileImage, double x, double y, double width, double height) {
        if (tileImage != null) {
            // Cast to int to ensure pixel-perfect positioning
            int pixelX = (int)x;
            int pixelY = (int)y;
            // Draw with exact tile size
            gc.drawImage(tileImage, pixelX, pixelY, width, height);
        }
    }

    /**
     * Draws an NPC character in the game world.
     *
     * @param npcImage The sprite image to draw
     * @param x X-coordinate for drawing
     * @param y Y-coordinate for drawing
     * @param width Width of the NPC in pixels
     * @param height Height of the NPC in pixels
     */
    public void drawNPC(Image npcImage, double x, double y, double width, double height) {
        gc.setImageSmoothing(false);
        gc.drawImage(npcImage, x, y, width, height);
        gc.restore();
    }

    /**
     * Interface for pause menu button callbacks.
     * Allows the controller to handle button click events.
     */
    public interface PauseMenuCallback {
        /**
         * Called when the Continue button is clicked.
         */
        void onContinueClicked();

        /**
         * Called when the Restart button is clicked.
         */
        void onRestartClicked();

        /**
         * Called when the Save Game button is clicked.
         */
        void onSaveGameClicked();
    }

    /**
     * Renders the pause menu overlay with buttons.
     * Creates a semi-transparent background and displays Continue,
     * Restart, and Save Game buttons.
     */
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

    /**
     * Applies a consistent visual style to menu buttons.
     *
     * @param button The button to style
     */
    private void applyButtonStyle(Button button) {
        String baseStyle = getButtonBaseStyle();
        String bgColor = "#555555";
        String textColor = "white";

        button.setStyle(baseStyle + "-fx-background-color: " + bgColor + "; -fx-text-fill: " + textColor + ";");

        setupHoverEffect(button, bgColor, textColor);
    }

    /**
     * Sets up hover effects for button interaction.
     * Changes the button's appearance when the mouse hovers over it.
     *
     * @param button The button to add hover effects to
     * @param bgColor Background color of the button
     * @param textColor Text color of the button
     */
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

    /**
     * Returns the base CSS style used for buttons.
     *
     * @return CSS style string
     */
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

    /**
     * Renders a death animation sequence.
     * Currently just shows the death screen directly.
     */
    public void renderDeathAnimation() {
        renderDeathScreen();
    }

    /**
     * Displays a death screen when the player loses all lives.
     * Shows a game over message and restart instructions.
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

    /**
     * Displays a win screen when the player completes a level.
     * Shows completion time and instructions to continue.
     *
     * @param completionTime Time taken to complete the level in seconds
     */
    public void renderWinScreen(int completionTime) {
        double screenWidth = scene.getWidth();
        double screenHeight = scene.getHeight();

        gc.setFill(new javafx.scene.paint.Color(0, 0.73, 0, 0.7)); // Green background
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

    /**
     * Gets the graphics context for drawing operations.
     *
     * @return The GraphicsContext object
     */
    public GraphicsContext getGraphicsContext() {
        return gc;
    }

    /**
     * Gets the JavaFX scene object.
     *
     * @return The Scene object
     */
    public Scene getScene() {
        return scene;
    }

    /**
     * Sets the callback handler for pause menu button events.
     *
     * @param callback The PauseMenuCallback implementation
     */
    public void setPauseMenuCallback(PauseMenuCallback callback) {
        this.pauseMenuCallback = callback;
    }

    /**
     * Clears the pause menu by removing all children except the canvas.
     */
    public void clearPauseMenu() {
        StackPane root = (StackPane) scene.getRoot();

        while (root.getChildren().size() > 1) {
            root.getChildren().remove(1);
        }
    }

    /**
     * Draws a hitbox for debugging collision detection.
     *
     * @param x X-coordinate of the hitbox
     * @param y Y-coordinate of the hitbox
     * @param width Width of the hitbox
     * @param height Height of the hitbox
     * @param color Color to draw the hitbox outline
     */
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