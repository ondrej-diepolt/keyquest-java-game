package cz.cvut.fel.pjv.keyquest_gameengine.Logging;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.logging.*;

/**
 * Central logging utility for the KeyQuest game.
 * Provides methods for logging at different levels and configurable output destinations.
 */
public class GameLogger {
    private static final Logger LOGGER = Logger.getLogger("KeyQuest");
    private static boolean loggingEnabled = false;
    private static FileHandler fileHandler = null;
    private static final String LOG_DIRECTORY = "logs";
    private static final String LOG_FILE_PREFIX = "keyquest_";
    private static final String LOG_FILE_SUFFIX = ".log";
    private static final int LOG_FILE_LIMIT = 1000000; // 1MB
    private static final int LOG_FILE_COUNT = 3; // Keep 3 rotated files

    static {
        LOGGER.setUseParentHandlers(false);

        // Create and configure console handler
        ConsoleHandler consoleHandler = new ConsoleHandler();
        consoleHandler.setFormatter(new SimpleFormatter());
        LOGGER.addHandler(consoleHandler);

        // Initial state is disabled
        setLoggingEnabled(false);
    }

    /**
     * Enables or disables logging system-wide.
     *
     * @param enabled True to enable logging, false to disable
     */
    public static void setLoggingEnabled(boolean enabled) {
        loggingEnabled = enabled;
        Level level = enabled ? Level.INFO : Level.OFF;

        LOGGER.setLevel(level);
        for (Handler handler : LOGGER.getHandlers()) {
            handler.setLevel(level);
        }
    }

    /**
     * Enables logging to a file in addition to console.
     * Creates log files in a "logs" directory with automatic rotation.
     *
     * @param enabled True to enable file logging, false to disable
     * @return True if file logging was successfully configured
     */
    public static boolean setFileLoggingEnabled(boolean enabled) {
        if (enabled) {
            if (fileHandler != null) {
                return true; // Already enabled
            }

            try {
                // Create logs directory if it doesn't exist
                File logDir = new File(LOG_DIRECTORY);
                if (!logDir.exists()) {
                    logDir.mkdirs();
                }

                // Create timestamp for log file name
                String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
                String logFilePath = LOG_DIRECTORY + File.separator +
                        LOG_FILE_PREFIX + timestamp + LOG_FILE_SUFFIX;

                // Create file handler with rotation
                fileHandler = new FileHandler(logFilePath, LOG_FILE_LIMIT, LOG_FILE_COUNT, true);
                fileHandler.setFormatter(new SimpleFormatter());
                fileHandler.setLevel(loggingEnabled ? Level.INFO : Level.OFF);

                LOGGER.addHandler(fileHandler);
                info("File logging enabled to: " + logFilePath);
                return true;
            } catch (IOException e) {
                System.err.println("Failed to initialize file logging: " + e.getMessage());
                return false;
            }
        } else {
            // Disable file logging
            if (fileHandler != null) {
                fileHandler.close();
                LOGGER.removeHandler(fileHandler);
                fileHandler = null;
                return true;
            }
            return true; // Already disabled
        }
    }

    /**
     * Sets the logging level when logging is enabled.
     *
     * @param level The logging level to use
     */
    public static void setLoggingLevel(Level level) {
        if (loggingEnabled) {
            LOGGER.setLevel(level);
            for (Handler handler : LOGGER.getHandlers()) {
                handler.setLevel(level);
            }
        }
    }

    /**
     * Checks if logging is currently enabled.
     *
     * @return True if logging is enabled
     */
    public static boolean isLoggingEnabled() {
        return loggingEnabled;
    }

    /**
     * Logs a message at INFO level.
     *
     * @param message Message to log
     */
    public static void info(String message) {
        LOGGER.info(message);
    }

    /**
     * Logs a message at WARNING level.
     *
     * @param message Message to log
     */
    public static void warning(String message) {
        LOGGER.warning(message);
    }

    /**
     * Logs a message at SEVERE (ERROR) level.
     *
     * @param message Message to log
     */
    public static void error(String message) {
        LOGGER.severe(message);
    }

    /**
     * Logs a message at FINE (DEBUG) level.
     *
     * @param message Message to log
     */
    public static void debug(String message) {
        LOGGER.fine(message);
    }

    /**
     * Logs an exception with stack trace at ERROR level.
     *
     * @param message Message to describe the exception context
     * @param e The exception to log
     */
    public static void exception(String message, Exception e) {
        LOGGER.log(Level.SEVERE, message, e);
    }

    /**
     * Closes all handlers and releases resources.
     * Should be called when the application is shutting down.
     */
    public static void shutdown() {
        for (Handler handler : LOGGER.getHandlers()) {
            handler.close();
        }
    }
}