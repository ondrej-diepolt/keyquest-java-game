package cz.cvut.fel.pjv.keyquest_gameengine;

import cz.cvut.fel.pjv.keyquest_gameengine.Controller.GameController;
import javafx.application.Application;
import javafx.stage.Stage;


public class Main extends Application {

    @Override
    public void start(Stage stage) {
        GameController gameController = new GameController(stage);
        gameController.start();

    }

    public static void main(String[] args) {
        launch();
    }

}