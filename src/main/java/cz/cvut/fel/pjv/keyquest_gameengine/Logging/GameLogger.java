package cz.cvut.fel.pjv.keyquest_gameengine.Logging;

import java.util.logging.ConsoleHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public class GameLogger {
    private static final Logger LOGGER = Logger.getLogger("KeyQuest");
    private static boolean loggingEnabled = false;

    static {
        LOGGER.setUseParentHandlers(false);
        ConsoleHandler handler = new ConsoleHandler();
        handler.setFormatter(new SimpleFormatter());
        LOGGER.addHandler(handler);

        setLoggingEnabled(false);
    }

    public static void setLoggingEnabled(boolean enabled) {
        loggingEnabled = enabled;
        if (enabled) {
            LOGGER.setLevel(Level.INFO);
            for (java.util.logging.Handler handler : LOGGER.getHandlers()) {
                handler.setLevel(Level.INFO);
            }
        } else {
            LOGGER.setLevel(Level.OFF);
            for (java.util.logging.Handler handler : LOGGER.getHandlers()) {
                handler.setLevel(Level.OFF);
            }
        }
    }

    public static boolean isLoggingEnabled() {
        return loggingEnabled;
    }

    public static void info(String message) {
        LOGGER.info(message);
    }

    public static void warning(String message) {
        LOGGER.warning(message);
    }

    public static void error(String message) {
        LOGGER.severe(message);
    }

    public static void debug(String message) {
        LOGGER.fine(message);
    }
}