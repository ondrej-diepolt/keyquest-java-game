package cz.cvut.fel.pjv.keyquest_gameengine.View;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;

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
        playButton.setFont(Font.font(20));

        exitButton.setPrefWidth(200);
        exitButton.setPrefHeight(50);
        exitButton.setFont(Font.font(20));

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
        level1Button.setFont(Font.font(20));

        level2Button.setPrefWidth(200);
        level2Button.setPrefHeight(50);
        level2Button.setFont(Font.font(20));

        level3Button.setPrefWidth(200);
        level3Button.setPrefHeight(50);
        level3Button.setFont(Font.font(20));

        backButton.setPrefWidth(200);
        backButton.setPrefHeight(50);
        backButton.setFont(Font.font(20));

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
        // Create level select scene if not already created
        if (levelSelectScene == null) {
            createLevelSelectScene();
        }

        stage.setScene(levelSelectScene);
    }

    private void setBackground(VBox layout) {
        BackgroundImage background = new BackgroundImage(
                backgroundImage,
                BackgroundRepeat.NO_REPEAT,
                BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER,
                new BackgroundSize(
                        BackgroundSize.AUTO,
                        BackgroundSize.AUTO,
                        false,
                        false,
                        true,
                        true
                )
        );

        layout.setBackground(new Background(background));
    }



}