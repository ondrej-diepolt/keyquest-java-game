package cz.cvut.fel.pjv.keyquest_gameengine.View;

import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.io.InputStream;

public class FontManager {
    private static Font customFont;
    private static final String FALLBACK_FONT = "Arial";
    private static final double DEFAULT_SIZE = 20.0;

    public static void initialize() {
        loadCustomFont();
    }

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

    public static Font getFont(double size) {
        if (customFont != null) {
            return Font.font(customFont.getFamily(), size);
        } else {
            return Font.font(FALLBACK_FONT, size);
        }
    }

    public static Font getBoldFont(double size) {
        if (customFont != null) {
            return Font.font(customFont.getFamily(), FontWeight.BOLD, size);
        } else {
            return Font.font(FALLBACK_FONT, FontWeight.BOLD, size);
        }
    }

    public static Font getItalicFont(double size) {
        if (customFont != null) {
            return Font.font(customFont.getFamily(), FontWeight.NORMAL, javafx.scene.text.FontPosture.ITALIC, size);
        } else {
            return Font.font(FALLBACK_FONT, FontWeight.NORMAL, javafx.scene.text.FontPosture.ITALIC, size);
        }
    }
}