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

    private MenuCallback callback;

    public MainMenu(Stage stage) {
        this.stage = stage;
        this.backgroundImage = new Image("BGR.png");
    }

    public interface MenuCallback {
        void onPlayClicked();
        void onExitClicked();
    }

    public void setMenuCallback(MenuCallback callback) {
        this.callback = callback;
    }


    public void showMenu() {

        // Create buttons
        Button playButton = new Button("Play Game");
        Button exitButton = new Button("Exit");

        // Style buttons
        playButton.setPrefWidth(200);
        playButton.setPrefHeight(50);
        playButton.setFont(Font.font(20));

        exitButton.setPrefWidth(200);
        exitButton.setPrefHeight(50);
        exitButton.setFont(Font.font(20));

        playButton.setOnAction(e -> {
            if (callback != null) {
                callback.onPlayClicked();
            }
        });

        exitButton.setOnAction(e -> {
            if (callback != null) {
                callback.onExitClicked();
            }
        });

        VBox menuLayout = new VBox(20);
        menuLayout.setAlignment(Pos.CENTER);
        menuLayout.getChildren().addAll(playButton, exitButton);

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

        menuLayout.setBackground(new Background(background));


        // Create scene
        Scene menuScene = new Scene(menuLayout, 800, 600);

        // Set stage properties
        stage.setTitle("KeyQuest");
        stage.setResizable(false);
        stage.setScene(menuScene);
        stage.show();
    }

}