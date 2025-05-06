package cz.cvut.fel.pjv.keyquest_gameengine;

import cz.cvut.fel.pjv.keyquest_gameengine.Controller.GameController;
import cz.cvut.fel.pjv.keyquest_gameengine.Logging.GameLogger;
import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
        // Parameters that determine if logging is on or not
        Parameters params = getParameters();
        if (params.getNamed().containsKey("logging") ||
                params.getUnnamed().contains("--logging") ||
                params.getUnnamed().contains("-l")) {
            GameLogger.setLoggingEnabled(true);
            GameLogger.setFileLoggingEnabled(true); // Přidejte tento řádek
            GameLogger.info("Logging enabled via command line parameter");
        }

        GameController gameController = new GameController(stage);
        gameController.start();
    }

    @Override
    public void stop() throws Exception {
        // Automatically called
        GameLogger.info("Application shutting down");
        GameLogger.shutdown();
        super.stop();
    }

    public static void main(String[] args) {
        launch(args);
    }
}