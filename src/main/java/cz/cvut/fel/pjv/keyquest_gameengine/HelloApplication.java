package cz.cvut.fel.pjv.keyquest_gameengine;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    private final Image bgr = new Image("background_test.png");

    private final Canvas canvas = new Canvas(bgr.getWidth(), bgr.getHeight());


    @Override
    public void start(Stage stage){
        StackPane root = new StackPane(canvas);

        drawBackground();
        drawItems();

        Scene scene = new Scene(root, bgr.getWidth(), bgr.getHeight());
        stage.setTitle("KeyQuest");
        stage.setResizable(false);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }

    private void drawBackground() {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.drawImage(bgr, 0, 0);
    }

    private void drawItems() {


    }
}