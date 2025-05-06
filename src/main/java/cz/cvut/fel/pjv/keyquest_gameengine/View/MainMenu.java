package cz.cvut.fel.pjv.keyquest_gameengine.View;

import cz.cvut.fel.pjv.keyquest_gameengine.Logging.GameLogger;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.scene.layout.Background;

/**
 * Main menu screen for the game.
 * Displays play options, help screen, and level selection.
 */
public class MainMenu {
    private final Stage stage;
    private final Image backgroundImage;
    private Scene mainMenuScene;
    private Scene levelSelectScene;
    private Scene helpScene;

    private MenuCallback callback;

    /**
     * Creates a new main menu.
     *
     * @param stage The JavaFX stage to render to
     */
    public MainMenu(Stage stage) {
        this.stage = stage;
        this.backgroundImage = new Image("BGR.png");
    }

    /**
     * Interface for menu button callbacks.
     */
    public interface MenuCallback {
        /**
         * Called when the Play button is clicked.
         */
        void onPlayClicked();

        /**
         * Called when the Exit button is clicked.
         */
        void onExitClicked();

        /**
         * Called when Level 1 is selected.
         */
        void onLevel1Clicked();

        /**
         * Called when Level 2 is selected.
         */
        void onLevel2Clicked();

        /**
         * Called when Level 3 is selected.
         */
        void onLevel3Clicked();
    }

    /**
     * Sets the callback for menu button actions.
     *
     * @param callback The MenuCallback implementation
     */
    public void setMenuCallback(MenuCallback callback) {
        this.callback = callback;
    }

    /**
     * Shows the main menu screen.
     */
    public void showMenu() {
        if (mainMenuScene == null) {
            createMainMenuScene();
        }

        stage.setScene(mainMenuScene);
        stage.show();
        GameLogger.info("Main menu displayed");
    }

    /**
     * Creates the main menu scene with buttons.
     */
    private void createMainMenuScene() {
        Button playButton = new Button("Play Game");
        Button helpButton = new Button("Help");
        Button exitButton = new Button("Exit");

        playButton.setPrefWidth(200);
        playButton.setPrefHeight(50);
        playButton.setFont(FontManager.getFont(20));

        exitButton.setPrefWidth(200);
        exitButton.setPrefHeight(50);
        exitButton.setFont(FontManager.getFont(20));

        helpButton.setPrefWidth(200);
        helpButton.setPrefHeight(50);
        helpButton.setFont(FontManager.getFont(20));

        applyButtonStyle(playButton);
        applyButtonStyle(helpButton);
        applyButtonStyle(exitButton);

        playButton.setOnAction(e -> {
            showLevelSelect();
        });

        helpButton.setOnAction(e -> {
            showHelpScreen();
        });

        exitButton.setOnAction(e -> {
            if (callback != null) {
                callback.onExitClicked();
            }
        });

        Button loggingToggleButton = new Button("Toggle Logging");
        loggingToggleButton.setPrefWidth(200);
        loggingToggleButton.setPrefHeight(50);
        loggingToggleButton.setFont(FontManager.getFont(20));
        applyButtonStyle(loggingToggleButton);

        loggingToggleButton.setOnAction(e -> {
            boolean newState = !GameLogger.isLoggingEnabled();
            if (newState) {
                GameLogger.setLoggingEnabled(true);
                GameLogger.setFileLoggingEnabled(true);
                GameLogger.info("Logging enabled via UI");
            } else {
                GameLogger.info("Logging disabled via UI");
                GameLogger.setFileLoggingEnabled(false);
                GameLogger.setLoggingEnabled(false);
            }
            loggingToggleButton.setText("Logging: " + (newState ? "ON" : "OFF"));
        });


        VBox menuLayout = new VBox(20);
        menuLayout.setAlignment(Pos.CENTER);
        menuLayout.getChildren().addAll(playButton, helpButton, exitButton, loggingToggleButton);

        // Set background
        setBackground(menuLayout);

        // Create scene
        mainMenuScene = new Scene(menuLayout, 800, 600);

        // Set stage properties
        stage.setTitle("KeyQuest");
        stage.setResizable(false);
    }

    /**
     * Shows the help screen with game instructions.
     */
    private void showHelpScreen() {
        if (helpScene == null) {
            createHelpScene();
        }

        stage.setScene(helpScene);
    }

    /**
     * Creates the help screen with game instructions.
     */
    private void createHelpScene() {
        javafx.scene.text.Text titleText = new javafx.scene.text.Text("Game Help");
        titleText.setFont(FontManager.getBoldFont(32));
        titleText.setFill(javafx.scene.paint.Color.WHITE);

        javafx.scene.text.Text goalTitle = new javafx.scene.text.Text("Game Goal");
        goalTitle.setFont(FontManager.getBoldFont(18));
        goalTitle.setFill(javafx.scene.paint.Color.WHITE);

        javafx.scene.text.Text goalText = new javafx.scene.text.Text(
                "Find all key fragments in the level, craft them into a complete key,\n" +
                        "and use it to open the gate to finish the level."
        );
        goalText.setFont(FontManager.getFont(14));
        goalText.setFill(javafx.scene.paint.Color.WHITE);

        javafx.scene.text.Text howToTitle = new javafx.scene.text.Text("How to Play");
        howToTitle.setFont(FontManager.getBoldFont(18));
        howToTitle.setFill(javafx.scene.paint.Color.WHITE);

        javafx.scene.text.Text howToText = new javafx.scene.text.Text(
                "1. Move through the level by running and jumping on platforms\n" +
                        "2. Collect all key fragments (press Down/S when standing over them)\n" +
                        "3. Craft the complete key when you have all fragments (press E)\n" +
                        "4. Find the gate and open it with your key (press E)\n" +
                        "5. Avoid or eliminate enemies by jumping on their heads\n" +
                        "6. Watch out for spikes and other hazards"
        );
        howToText.setFont(FontManager.getFont(14));
        howToText.setFill(javafx.scene.paint.Color.WHITE);

        javafx.scene.text.Text controlsTitle = new javafx.scene.text.Text("Controls");
        controlsTitle.setFont(FontManager.getBoldFont(18));
        controlsTitle.setFill(javafx.scene.paint.Color.WHITE);

        javafx.scene.text.Text controlsText = new javafx.scene.text.Text(
                "Arrow Left/Right or A/D- Move left/right\n" +
                        "Spacebar or Up Arrow or W - Jump\n" +
                        "Down Arrow or S - Pick-up Item\n" +
                        "E - Craft key/Open gate\n" +
                        "Esc - Pause game/Save game"
        );
        controlsText.setFont(FontManager.getFont(14));
        controlsText.setFill(javafx.scene.paint.Color.WHITE);

        // Create a back button to return to the main menu
        Button backButton = new Button("Back to Menu");
        backButton.setPrefWidth(160);
        backButton.setPrefHeight(40);
        backButton.setFont(FontManager.getFont(18));
        applyButtonStyle(backButton);

        backButton.setOnAction(e -> {
            showMenu();
        });

        VBox helpLayout = new VBox(20);
        helpLayout.setAlignment(Pos.CENTER);
        helpLayout.getChildren().addAll(
                titleText,
                goalTitle,
                goalText,
                howToTitle,
                howToText,
                controlsTitle,
                controlsText,
                backButton
        );

        helpLayout.setPadding(new javafx.geometry.Insets(30, 50, 30, 50));

        setBackground(helpLayout);

        helpScene = new Scene(helpLayout, 800, 600);
    }

    /**
     * Creates the level selection screen.
     */
    private void createLevelSelectScene() {
        // Create level buttons
        Button level1Button = new Button("Level 1");
        Button level2Button = new Button("Level 2");
        Button level3Button = new Button("Level 3");
        Button backButton = new Button("Back");

        // Style buttons
        level1Button.setPrefWidth(200);
        level1Button.setPrefHeight(50);
        level1Button.setFont(FontManager.getFont(20));

        level2Button.setPrefWidth(200);
        level2Button.setPrefHeight(50);
        level2Button.setFont(FontManager.getFont(20));

        level3Button.setPrefWidth(200);
        level3Button.setPrefHeight(50);
        level3Button.setFont(FontManager.getFont(20));

        backButton.setPrefWidth(200);
        backButton.setPrefHeight(50);
        backButton.setFont(FontManager.getFont(20));

        applyButtonStyle(level1Button);
        applyButtonStyle(level2Button);
        applyButtonStyle(level3Button);
        applyButtonStyle(backButton);

        // Set button actions
        level1Button.setOnAction(e -> {
            if (callback != null) {
                callback.onLevel1Clicked();
            }
        });

        level2Button.setOnAction(e -> {
            if (callback != null) {
                callback.onLevel2Clicked();
            }
        });

        level3Button.setOnAction(e -> {
            if (callback != null) {
                callback.onLevel3Clicked();
            }
        });

        backButton.setOnAction(e -> {
            showMenu();
        });

        VBox levelSelectLayout = new VBox(20);
        levelSelectLayout.setAlignment(Pos.CENTER);
        levelSelectLayout.getChildren().addAll(level1Button, level2Button, level3Button, backButton);

        // Set background
        setBackground(levelSelectLayout);

        // Create scene
        levelSelectScene = new Scene(levelSelectLayout, 800, 600);
    }

    /**
     * Shows the level selection screen.
     */
    private void showLevelSelect() {
        if (levelSelectScene == null) {
            createLevelSelectScene();
        }

        stage.setScene(levelSelectScene);
        GameLogger.info("Level selection screen displayed");
    }

    /**
     * Sets the background color for a layout.
     *
     * @param layout The layout to set background for
     */
    private void setBackground(VBox layout) {
        // Create a solid color background (dark blue)
        javafx.scene.paint.Color backgroundColor = javafx.scene.paint.Color.web("#1A2238");

        // Apply the background fill
        layout.setBackground(new Background(
                new javafx.scene.layout.BackgroundFill(
                        backgroundColor,
                        javafx.scene.layout.CornerRadii.EMPTY,
                        javafx.geometry.Insets.EMPTY
                )
        ));
    }

    /**
     * Updates which levels are available based on game progress.
     */
    public void updateLevelAvailability(boolean level1Available, boolean level2Available, boolean level3Available,
                                        boolean level1Completed, boolean level2Completed, boolean level3Completed) {

        if (levelSelectScene == null) {
            createLevelSelectScene();
        }

        VBox levelSelectLayout = (VBox) levelSelectScene.getRoot();
        if (levelSelectLayout.getChildren().size() >= 4) {
            Button level1Button = (Button) levelSelectLayout.getChildren().get(0);
            Button level2Button = (Button) levelSelectLayout.getChildren().get(1);
            Button level3Button = (Button) levelSelectLayout.getChildren().get(2);

            level1Button.setDisable(!level1Available);
            level2Button.setDisable(!level2Available);
            level3Button.setDisable(!level3Available);

            updateButtonStyle(level1Button, level1Available, level1Completed);
            updateButtonStyle(level2Button, level2Available, level2Completed);
            updateButtonStyle(level3Button, level3Available, level3Completed);
        }

        GameLogger.info("Level availability updated: L1=" + (level1Available ? "available" : "locked") +
                (level1Completed ? "/completed" : "") +
                ", L2=" + (level2Available ? "available" : "locked") +
                (level2Completed ? "/completed" : "") +
                ", L3=" + (level3Available ? "available" : "locked") +
                (level3Completed ? "/completed" : ""));
    }

    /**
     * Updates a button's style based on availability and completion status.
     *
     * @param button The button to update
     * @param available True if the level is available
     * @param completed True if the level is completed
     */
    private void updateButtonStyle(Button button, boolean available, boolean completed) {
        String baseStyle = getButtonBaseStyle();
        String bgColor;
        String textColor;

        if (!available) {
            bgColor = "#AAAAAA";
            textColor = "#555555";
            button.setOpacity(0.7);
        } else if (completed) {
            bgColor = "#4CAF50";
            textColor = "white";
            button.setOpacity(1.0);
        } else {
            bgColor = "#555555";
            textColor = "white";
            button.setOpacity(1.0);
        }

        button.setStyle(baseStyle + "-fx-background-color: " + bgColor + "; -fx-text-fill: " + textColor + ";");

        if (available) {
            setupHoverEffect(button, bgColor, textColor);
        }
    }

    /**
     * Applies default style to a button.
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
     * Sets up hover effects for a button.
     *
     * @param button The button to add hover effects to
     * @param bgColor Background color
     * @param textColor Text color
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
     * Gets base CSS style for buttons.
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
}