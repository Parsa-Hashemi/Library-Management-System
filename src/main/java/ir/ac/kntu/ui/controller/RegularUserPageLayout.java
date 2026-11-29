package ir.ac.kntu.ui.controller;

import ir.ac.kntu.model.users.regular.RegularUser;
import ir.ac.kntu.service.notification.NotificationService;
import ir.ac.kntu.ui.utils.UIStyleHelper;
import javafx.animation.KeyFrame;
import javafx.animation.RotateTransition;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.HashMap;
import java.util.Map;

public final class RegularUserPageLayout {
    private static final String BELL = "\uD83D\uDD14";
    private static final Map<String, Integer> LAST_UNREAD_COUNTS =
            new HashMap<>();

    private RegularUserPageLayout() {
    }

    public static Parent wrap(
            Stage stage, RegularUser user, Parent pageContent
    ) {
        Label unreadBadge = createUnreadBadge();
        Button bellButton = createBellButton(stage, user);
        HBox header = createHeader(user, bellButton, unreadBadge);
        keepUnreadCountCurrent(header, bellButton, unreadBadge, user);

        BorderPane page = new BorderPane();
        page.setTop(header);
        page.setCenter(pageContent);

        StackPane root = new StackPane(page);
        root.setStyle("-fx-background-color: -app-background;");
        return root;
    }

    private static HBox createHeader(
            RegularUser user, Button bellButton, Label unreadBadge
    ) {
        Label name = new Label(
                user.getFirstName() + " " + user.getLastName()
        );
        name.setStyle(
                "-fx-font-size: 14px; -fx-font-weight: bold; "
                        + "-fx-text-fill: -app-text;"
        );

        HBox header = new HBox(6, name, bellButton, unreadBadge);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(9, 18, 9, 18));
        header.setStyle("""
                -fx-background-color: -app-surface;
                -fx-border-color: transparent transparent -app-border transparent;
                """);
        return header;
    }

    private static Button createBellButton(
            Stage stage, RegularUser user
    ) {
        Button bellButton = new Button(BELL);
        bellButton.getStyleClass().add("notification-bell");
        bellButton.setAccessibleText("Open notifications");
        bellButton.setFocusTraversable(false);
        bellButton.setOnAction(event -> openNotifications(stage, user));
        return bellButton;
    }

    private static Label createUnreadBadge() {
        Label badge = new Label();
        badge.setMinSize(22, 22);
        badge.setAlignment(Pos.CENTER);
        badge.setStyle("""
                -fx-background-color: -app-primary-red;
                -fx-background-radius: 11;
                -fx-text-fill: white;
                -fx-font-size: 11px;
                -fx-font-weight: bold;
                -fx-padding: 2 6 2 6;
                """);
        return badge;
    }

    private static void keepUnreadCountCurrent(
            HBox header, Button bellButton,
            Label unreadBadge, RegularUser user
    ) {
        unreadBadge.setText(String.valueOf(
                NotificationService.getUnreadCount(user)
        ));
        Runnable refresh = () -> refreshUnreadCount(
                bellButton, unreadBadge, user
        );

        Timeline timer = new Timeline(new KeyFrame(
                Duration.seconds(1), event -> refresh.run()
        ));
        timer.setCycleCount(Timeline.INDEFINITE);
        header.sceneProperty().addListener(
                (observable, oldScene, newScene) -> {
                    if (newScene == null) {
                        timer.stop();
                    } else {
                        refresh.run();
                        timer.play();
                    }
                }
        );
    }

    private static void refreshUnreadCount(
            Button bellButton, Label unreadBadge, RegularUser user
    ) {
        int previousCount = LAST_UNREAD_COUNTS.getOrDefault(
                user.getId(), 0
        );
        int unreadCount = NotificationService.getUnreadCount(user);
        unreadBadge.setText(String.valueOf(unreadCount));
        if (unreadCount > previousCount) {
            animateBell(bellButton);
        }
        LAST_UNREAD_COUNTS.put(user.getId(), unreadCount);
    }

    private static void animateBell(Button bellButton) {
        RotateTransition ring = new RotateTransition(
                Duration.millis(110), bellButton
        );
        ring.setFromAngle(-25);
        ring.setToAngle(25);
        ring.setCycleCount(6);
        ring.setAutoReverse(true);
        ring.setDelay(Duration.millis(150));
        ring.setOnFinished(event -> bellButton.setRotate(0));
        ring.playFromStart();
    }

    private static void openNotifications(
            Stage stage, RegularUser user
    ) {
        Scene currentScene = stage.getScene();
        Scene notificationScene = new Scene(
                NotificationController.getPane(stage, user),
                currentScene.getWidth(),
                currentScene.getHeight()
        );
        UIStyleHelper.switchScene(stage, notificationScene);
    }
}
