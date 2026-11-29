package ir.ac.kntu.ui.controller;

import ir.ac.kntu.model.notification.Notification;
import ir.ac.kntu.model.users.regular.RegularUser;
import ir.ac.kntu.service.notification.NotificationService;
import ir.ac.kntu.ui.utils.UIStyleHelper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.ArrayList;

public final class NotificationController {
    private final Stage stage;
    private final RegularUser user;
    private final ListView<String> notificationList = new ListView<>();
    private final Label unreadLabel = new Label();
    private final Label messageLabel = new Label();
    private ArrayList<Notification> notifications = new ArrayList<>();

    private NotificationController(Stage stage, RegularUser user) {
        this.stage = stage;
        this.user = user;
    }

    public static Parent getPane(Stage stage, RegularUser user) {
        Parent content = new NotificationController(stage, user).buildPane();
        return RegularUserPageLayout.wrap(stage, user, content);
    }

    private Parent buildPane() {
        VBox card = new VBox(14);
        card.setMaxWidth(720);
        card.setPadding(new Insets(25));
        card.setStyle("""
                    -fx-background-color: -app-surface;
                    -fx-background-radius: 18;
                    -fx-effect: dropshadow(
                        gaussian, rgba(0,0,0,0.12), 18, 0.2, 0, 4
                    );
                """);

        card.getChildren().addAll(
                createHeader(),
                notificationList,
                createActions(),
                messageLabel,
                createBackButton()
        );

        configureList();
        refreshList();

        StackPane root = new StackPane(card);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: -app-background;");
        return root;
    }

    private VBox createHeader() {
        Label title = new Label("Notification Inbox");
        title.setStyle(
                "-fx-font-size: 24px; -fx-font-weight: bold; "
                        + "-fx-text-fill: -app-heading-text;"
        );

        Label subtitle = new Label(
                "View reservation and return-date notifications."
        );
        subtitle.setStyle(
                "-fx-font-size: 13px; -fx-text-fill: -app-muted-text;"
        );

        unreadLabel.setStyle(
                "-fx-font-size: 13px; -fx-font-weight: bold; "
                        + "-fx-text-fill: -app-info-text;"
        );
        return new VBox(4, title, subtitle, unreadLabel);
    }

    private void configureList() {
        notificationList.setPrefHeight(380);
        notificationList.setFixedCellSize(64);
        notificationList.setPlaceholder(
                new Label("You have not received any notifications.")
        );
        notificationList.setStyle("""
                    -fx-background-radius: 12;
                    -fx-border-radius: 12;
                    -fx-border-color: -app-border;
                    -fx-background-color: -app-surface-alt;
                    -fx-font-size: 13px;
                    -fx-padding: 6;
                """);
        VBox.setVgrow(notificationList, Priority.ALWAYS);
    }

    private HBox createActions() {
        Button markSelected = createButton(
                "Mark Selected as Read", "-app-primary-blue"
        );
        markSelected.setOnAction(event -> markSelectedAsRead());

        Button markAll = createButton("Mark All as Read", "-app-primary-green");
        markAll.setOnAction(event -> markAllAsRead());

        HBox actions = new HBox(10, markSelected, markAll);
        actions.setAlignment(Pos.CENTER_RIGHT);
        return actions;
    }

    private Button createBackButton() {
        Button backButton = createButton(
                "\u2190 Back to Dashboard", "-app-neutral-button"
        );
        backButton.setOnAction(event -> goBack());
        return backButton;
    }

    private Button createButton(String text, String color) {
        Button button = new Button(text);
        button.setPrefHeight(40);
        button.setStyle(
                "-fx-background-color: " + color + ";"
                        + "-fx-text-fill: white;"
                        + "-fx-font-size: 13px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-background-radius: 10;"
                        + "-fx-cursor: hand;"
                        + "-fx-padding: 9 16 9 16;"
        );
        return button;
    }

    private void refreshList() {
        notifications = NotificationService.getNotifications(user);
        notificationList.getItems().clear();
        for (Notification notification : notifications) {
            notificationList.getItems().add(formatRow(notification));
        }
        int unreadCount = NotificationService.getUnreadCount(user);
        unreadLabel.setText(unreadCount + " unread notifications");
    }

    private String formatRow(Notification notification) {
        String state = notification.isRead() ? "[READ] " : "[NEW]  ";
        return state + NotificationService.getTitle(notification)
                + "\n" + NotificationService.getMessage(notification)
                + "  |  Received: " + notification.getCreatedDate();
    }

    private void markSelectedAsRead() {
        int selectedIndex = notificationList.getSelectionModel()
                .getSelectedIndex();
        if (selectedIndex < 0) {
            showMessage("Please select a notification first.", false);
            return;
        }
        notifications.get(selectedIndex).markAsRead();
        refreshList();
        showMessage("The notification was marked as read.", true);
    }

    private void markAllAsRead() {
        for (Notification notification : notifications) {
            notification.markAsRead();
        }
        refreshList();
        showMessage("All notifications were marked as read.", true);
    }

    private void showMessage(String message, boolean success) {
        UIStyleHelper.showNotification(messageLabel, message, success);
    }

    private void goBack() {
        Scene scene = new Scene(
                RegularUserDashboardController.getDashboardPane(stage, user),
                stage.getScene().getWidth(),
                stage.getScene().getHeight()
        );
        UIStyleHelper.switchScene(stage, scene);
    }
}
