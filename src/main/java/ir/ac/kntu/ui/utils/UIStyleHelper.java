package ir.ac.kntu.ui.utils;

import ir.ac.kntu.service.system.DayContainer;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

public class UIStyleHelper {
    private static final String TOP_RIGHT_CONTROLS_ID =
            "top-right-controls";

    public static void switchScene(Stage stage, Scene newScene) {
        boolean maximized = stage.isMaximized();
        Parent newRoot = newScene.getRoot();
        showCurrentDay(newRoot);
        ThemeManager.prepareScene(newScene);
        newRoot.setOpacity(0.0);
        stage.setScene(newScene);

        if (maximized) {
            stage.setMaximized(true);
        }

        Duration pageDuration = Duration.millis(250);
        FadeTransition pageFade = new FadeTransition(pageDuration, newRoot);
        pageFade.setFromValue(0.0);
        pageFade.setToValue(1.0);

        TranslateTransition pageSlide = new TranslateTransition(
                pageDuration, newRoot
        );
        pageSlide.setFromY(12);
        pageSlide.setToY(0);

        new ParallelTransition(pageFade, pageSlide).play();
    }

    public static void prepareScene(Scene scene) {
        ThemeManager.prepareScene(scene);
    }

    public static void styleDialog(Dialog<?> dialog) {
        ThemeManager.prepareParent(dialog.getDialogPane());
    }

    public static void showNotification(Label label, String message,
                                        boolean success) {
        String color = success ? "-app-success-text" : "-app-error-text";
        label.setText(message);
        label.setStyle(
                "-fx-font-size: 12px; -fx-font-weight: bold; "
                        + "-fx-text-fill:" + color + ";"
        );

        animateNotification(label);
    }

    public static void animateNotification(Node notification) {
        Duration duration = Duration.millis(300);
        FadeTransition fade = new FadeTransition(
                duration, notification
        );
        fade.setFromValue(0.0);
        fade.setToValue(1.0);

        TranslateTransition slide = new TranslateTransition(
                duration, notification
        );
        slide.setFromY(-8);
        slide.setToY(0);

        new ParallelTransition(fade, slide).play();
    }

    public static void showCurrentDay(Parent root) {
        if (!(root instanceof StackPane stackPane)) {
            return;
        }

        HBox controls = getTopRightControls(stackPane);
        Label dayLabel = findDayLabel(controls);
        if (dayLabel == null) {
            dayLabel = new Label();
            dayLabel.setId("current-day-label");
            dayLabel.setMouseTransparent(true);
            dayLabel.setStyle("""
                    -fx-background-color: #34495e;
                    -fx-background-radius: 10;
                    -fx-text-fill: white;
                    -fx-font-size: 13px;
                    -fx-font-weight: bold;
                    -fx-padding: 8 13 8 13;
                    """);
            controls.getChildren().add(dayLabel);
        }
        dayLabel.setText("Day: " + DayContainer.getCurrentDay());
    }

    public static HBox getTopRightControls(StackPane stackPane) {
        for (javafx.scene.Node child : stackPane.getChildren()) {
            if (child instanceof HBox controls
                    && TOP_RIGHT_CONTROLS_ID.equals(controls.getId())) {
                return controls;
            }
        }

        HBox controls = new HBox(8);
        controls.setId(TOP_RIGHT_CONTROLS_ID);
        controls.setAlignment(Pos.CENTER_RIGHT);
        controls.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        controls.setPickOnBounds(false);
        StackPane.setAlignment(controls, Pos.TOP_RIGHT);
        StackPane.setMargin(controls, new Insets(14));
        stackPane.getChildren().add(controls);
        return controls;
    }

    private static Label findDayLabel(HBox controls) {
        for (javafx.scene.Node child : controls.getChildren()) {
            if (child instanceof Label label
                    && "current-day-label".equals(label.getId())) {
                return label;
            }
        }
        return null;
    }

    // making containers
    public static StackPane createMainContainer() {
        VBox root = new VBox(15);
        root.setAlignment(Pos.CENTER);
        root.setPrefSize(480, 420);
        root.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: -app-surface; -fx-background-radius: 12px; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.15), 15, 0, 0, 0);");

        StackPane backgroundPane = new StackPane(root);
        backgroundPane.setAlignment(Pos.CENTER);
        backgroundPane.setPadding(new Insets(20));
        backgroundPane.setStyle("-fx-background-color: -app-background;");

        return backgroundPane;
    }

    // making interesting buttons
    public static Button createStyledButton(String text, String bgColor, String textColor) {
        Button btn = new Button(text);
        String normalStyle =
                "-fx-background-color: " + bgColor + "; " +
                        "-fx-text-fill: " + textColor + "; " +
                        "-fx-font-size: 14px; " +
                        "-fx-font-weight: bold; " +
                        "-fx-padding: 12px 20px; " +
                        "-fx-background-radius: 8px; " +
                        "-fx-cursor: hand;";

        String hoverStyle =
                "-fx-background-color: derive(" + bgColor + ", -15%); " +
                        "-fx-text-fill: " + textColor + "; " +
                        "-fx-font-size: 14px; " +
                        "-fx-font-weight: bold; " +
                        "-fx-padding: 12px 20px; " +
                        "-fx-background-radius: 8px; " +
                        "-fx-cursor: hand;";

        btn.setStyle(normalStyle);
        ScaleTransition buttonScale = new ScaleTransition(
                Duration.millis(120), btn
        );
        btn.setOnMouseEntered(e -> {
            btn.setStyle(hoverStyle);
            animateButtonScale(buttonScale, 1.03);
        });
        btn.setOnMouseExited(e -> {
            btn.setStyle(normalStyle);
            animateButtonScale(buttonScale, 1.0);
        });


        btn.setMinWidth(280); // these are useless because the size of the size of the VBox is fixed so these are not going to change
        btn.setMaxWidth(300);

        return btn;
    }

    private static void animateButtonScale(
            ScaleTransition transition, double scale
    ) {
        transition.stop();
        transition.setToX(scale);
        transition.setToY(scale);
        transition.playFromStart();
    }

    // making interesting text Boxes
    public static void styleTextField(TextInputControl field, String promptText) {
        field.setPromptText(promptText);
        field.setMaxWidth(280);
        field.setStyle(
                "-fx-background-radius: 6px; " +
                        "-fx-border-color: -app-border; " +
                        "-fx-border-radius: 6px; " +
                        "-fx-padding: 8px; " +
                        "-fx-font-size: 13px;"
        );
    }

    public static TextField createField(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setPrefHeight(40);
        field.setStyle("""
                    -fx-background-radius: 10;
                    -fx-border-radius: 10;
                    -fx-border-color: -app-border;
                    -fx-border-width: 1.2;
                    -fx-font-size: 13px;
                    -fx-padding: 0 12 0 12;
                """);
        return field;
    }

    public static VBox createLabeledBox(String labelText, Control field) {
        Label label = new Label(labelText);
        label.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: -app-text;");

        VBox box = new VBox(6, label, field);
        return box;
    }
}
