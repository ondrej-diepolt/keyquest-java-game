package cz.cvut.fel.pjv.keyquest_gameengine.View;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.scene.layout.Background;

public class MainMenu {
    private final Stage stage;
    private final Image backgroundImage;
    private Scene mainMenuScene;
    private Scene levelSelectScene;
    private Scene helpScene;

    private MenuCallback callback;

    public MainMenu(Stage stage) {
        this.stage = stage;
        this.backgroundImage = new Image("BGR.png");
    }

    public interface MenuCallback {
        void onPlayClicked();
        void onExitClicked();
        void onLevel1Clicked();
        void onLevel2Clicked();
        void onLevel3Clicked();
    }

    public void setMenuCallback(MenuCallback callback) {
        this.callback = callback;
    }


    public void showMenu() {
        if (mainMenuScene == null) {
            createMainMenuScene();
        }

        stage.setScene(mainMenuScene);
        stage.show();
    }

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

        VBox menuLayout = new VBox(20);
        menuLayout.setAlignment(Pos.CENTER);
        menuLayout.getChildren().addAll(playButton, helpButton, exitButton);

        // Set background
        setBackground(menuLayout);

        // Create scene
        mainMenuScene = new Scene(menuLayout, 800, 600);

        // Set stage properties
        stage.setTitle("KeyQuest");
        stage.setResizable(false);
    }

    private void showHelpScreen() {
        if (helpScene == null) {
            createHelpScene();
        }

        stage.setScene(helpScene);
    }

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

    private void showLevelSelect() {
        if (levelSelectScene == null) {
            createLevelSelectScene();
        }

        stage.setScene(levelSelectScene);
    }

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
    }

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