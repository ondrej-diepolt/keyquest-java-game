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
        // Create main menu scene if not already created
        if (mainMenuScene == null) {
            createMainMenuScene();
        }

        stage.setScene(mainMenuScene);
        stage.show();
    }

    private void createMainMenuScene() {
        Button playButton = new Button("Play Game");
        Button exitButton = new Button("Exit");

        playButton.setPrefWidth(200);
        playButton.setPrefHeight(50);
        playButton.setFont(FontManager.getFont(20));

        exitButton.setPrefWidth(200);
        exitButton.setPrefHeight(50);
        exitButton.setFont(FontManager.getFont(20));

        playButton.setOnAction(e -> {
            showLevelSelect();
        });

        exitButton.setOnAction(e -> {
            if (callback != null) {
                callback.onExitClicked();
            }
        });

        VBox menuLayout = new VBox(20);
        menuLayout.setAlignment(Pos.CENTER);
        menuLayout.getChildren().addAll(playButton, exitButton);

        // Set background
        setBackground(menuLayout);

        // Create scene
        mainMenuScene = new Scene(menuLayout, 800, 600);

        // Set stage properties
        stage.setTitle("KeyQuest");
        stage.setResizable(false);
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
        String baseStyle;
        String noFocusBorder = "-fx-focus-color: transparent; -fx-faint-focus-color: transparent;";

        if (!available) {
            baseStyle = "-fx-background-color: #AAAAAA; -fx-text-fill: #555555;" + noFocusBorder;
            button.setOpacity(0.7);
        } else if (completed) {
            baseStyle = "-fx-background-color: #4CAF50; -fx-text-fill: white;" + noFocusBorder;
            button.setOpacity(1.0);
        } else {
            baseStyle = "-fx-background-color: #555555; -fx-text-fill: white;" + noFocusBorder;
            button.setOpacity(1.0);
        }

        button.setStyle(baseStyle);

    }


}