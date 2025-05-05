package cz.cvut.fel.pjv.keyquest_gameengine.View;

import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.io.InputStream;

/**
 * Utility class for managing and loading fonts.
 * Provides access to custom fonts with different styles and sizes.
 */
public class FontManager {
    private static Font customFont;
    private static final String FALLBACK_FONT = "Arial";
    private static final double DEFAULT_SIZE = 20.0;

    /**
     * Initializes the font manager by loading the custom font.
     * Should be called at application startup.
     */
    public static void initialize() {
        loadCustomFont();
    }

    /**
     * Loads the custom font from resources.
     */
    private static void loadCustomFont() {
        try {
            // Load font file from resources
            String fontPath = "/fonts/Jersey10.ttf";
            InputStream is = FontManager.class.getResourceAsStream(fontPath);
            if (is == null) {
                System.err.println("Could not find font file: " + fontPath);
                return;
            }

            customFont = Font.loadFont(is, DEFAULT_SIZE);
            is.close();

            if (customFont == null) {
                System.err.println("Failed to load font from: " + fontPath);
            } else {
                System.out.println("Successfully loaded font: " + customFont.getName());
            }
        } catch (Exception e) {
            System.err.println("Error loading custom font: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Gets the custom font at the specified size.
     * Falls back to default font if custom font not available.
     *
     * @param size Font size in points
     * @return Font object at the specified size
     */
    public static Font getFont(double size) {
        if (customFont != null) {
            return Font.font(customFont.getFamily(), size);
        } else {
            return Font.font(FALLBACK_FONT, size);
        }
    }

    /**
     * Gets a bold version of the custom font at the specified size.
     * Falls back to bold default font if custom font not available.
     *
     * @param size Font size in points
     * @return Bold font object at the specified size
     */
    public static Font getBoldFont(double size) {
        if (customFont != null) {
            return Font.font(customFont.getFamily(), FontWeight.BOLD, size);
        } else {
            return Font.font(FALLBACK_FONT, FontWeight.BOLD, size);
        }
    }

    /**
     * Gets an italic version of the custom font at the specified size.
     * Falls back to italic default font if custom font not available.
     *
     * @param size Font size in points
     * @return Italic font object at the specified size
     */
    public static Font getItalicFont(double size) {
        if (customFont != null) {
            return Font.font(customFont.getFamily(), FontWeight.NORMAL, javafx.scene.text.FontPosture.ITALIC, size);
        } else {
            return Font.font(FALLBACK_FONT, FontWeight.NORMAL, javafx.scene.text.FontPosture.ITALIC, size);
        }
    }
}