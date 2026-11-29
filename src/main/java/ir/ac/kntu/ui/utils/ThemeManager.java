package ir.ac.kntu.ui.utils;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;

import java.util.Objects;
import java.util.prefs.Preferences;

public final class ThemeManager {
    private static final String LIGHT_THEME = "theme-light";
    private static final String DARK_THEME = "theme-dark";
    private static final String THEME_BUTTON_ID = "theme-button";
    private static final String PREFERENCE_KEY = "dark-theme";
    // Saving the theme
    private static final Preferences PREFERENCES =
            Preferences.userNodeForPackage(ThemeManager.class);
    private static final String STYLESHEET = Objects.requireNonNull(
            ThemeManager.class.getResource("/styles/theme.css")
    ).toExternalForm();

    private static boolean darkTheme = PREFERENCES.getBoolean(
            PREFERENCE_KEY, false
    );

    private ThemeManager() {
    }

    public static void prepareScene(Scene scene) {
        if (!scene.getStylesheets().contains(STYLESHEET)) {
            scene.getStylesheets().add(STYLESHEET);
        }
        applyThemeClass(scene.getRoot());
        addThemeButton(scene);
    }

    public static void prepareParent(Parent parent) {
        if (!parent.getStylesheets().contains(STYLESHEET)) {
            parent.getStylesheets().add(STYLESHEET);
        }
        applyThemeClass(parent);
    }

    private static void addThemeButton(Scene scene) {
        if (!(scene.getRoot() instanceof StackPane root)) {
            return;
        }

        HBox controls = UIStyleHelper.getTopRightControls(root);
        Button button = findThemeButton(controls);
        if (button == null) {
            button = new Button();
            button.setId(THEME_BUTTON_ID);
            button.getStyleClass().add("theme-button");
            button.setFocusTraversable(false);
            button.setOnAction(event -> toggleTheme(scene));
            controls.getChildren().add(0, button);
        }
        updateButtonText(button);
    }

    private static Button findThemeButton(HBox controls) {
        for (javafx.scene.Node child : controls.getChildren()) {
            if (child instanceof Button button
                    && THEME_BUTTON_ID.equals(button.getId())) {
                return button;
            }
        }
        return null;
    }

    private static void toggleTheme(Scene scene) {
        darkTheme = !darkTheme;
        PREFERENCES.putBoolean(PREFERENCE_KEY, darkTheme);
        applyThemeClass(scene.getRoot());

        StackPane root = (StackPane) scene.getRoot();
        Button button = findThemeButton(
                UIStyleHelper.getTopRightControls(root)
        );
        updateButtonText(button);
    }

    private static void applyThemeClass(Parent root) {
        root.getStyleClass().removeAll(LIGHT_THEME, DARK_THEME);
        root.getStyleClass().add(darkTheme ? DARK_THEME : LIGHT_THEME);
    }

    private static void updateButtonText(Button button) {
        button.setText(darkTheme ? "Light theme" : "Dark theme");
    }
}
