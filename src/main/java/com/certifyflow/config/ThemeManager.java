package com.certifyflow.config;

import javafx.scene.Scene;

public class ThemeManager {
    private static ThemeManager instance;
    private boolean isDarkMode = false;
    private static final String DARK_MODE_CLASS = "dark-mode";

    private ThemeManager() {}

    public static ThemeManager getInstance() {
        if (instance == null) {
            instance = new ThemeManager();
        }
        return instance;
    }

    public void toggleTheme(Scene scene) {
        if (scene == null) return;
        
        isDarkMode = !isDarkMode;
        if (isDarkMode) {
            scene.getRoot().getStyleClass().add(DARK_MODE_CLASS);
        } else {
            scene.getRoot().getStyleClass().remove(DARK_MODE_CLASS);
        }
    }

    public boolean isDarkMode() {
        return isDarkMode;
    }
}
