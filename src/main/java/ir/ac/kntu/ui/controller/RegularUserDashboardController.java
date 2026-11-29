package ir.ac.kntu.ui.controller;

import ir.ac.kntu.model.finance.Transaction;
import ir.ac.kntu.model.notification.Notification;
import ir.ac.kntu.model.users.regular.RegularUser;
import ir.ac.kntu.service.notification.NotificationService;
import ir.ac.kntu.service.system.DashboardStatisticsService;
import ir.ac.kntu.ui.utils.UIStyleHelper;
import javafx.concurrent.Task;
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

import java.util.List;

public final class RegularUserDashboardController {
    private static final String BLUE = "-app-primary-blue";
    private static final String WHITE = "white";

    private RegularUserDashboardController() {
    }

    public static Parent getDashboardPane(
            Stage stage, RegularUser regularUser
    ) {
        VBox card = new VBox(14);
        card.setPrefWidth(660);
        card.setMaxWidth(660);
        card.setPadding(new Insets(25));
        card.setStyle("""
                    -fx-background-color: -app-surface;
                    -fx-background-radius: 18;
                    -fx-effect: dropshadow(
                        gaussian, rgba(0,0,0,0.12), 18, 0.2, 0, 4
                    );
                """);

        card.getChildren().addAll(
                createHeader(regularUser),
                createSummary(regularUser),
                createNotificationSummary(stage, regularUser),
                createSectionTitle("Recent Transactions"),
                createTransactionList(regularUser),
                createSectionTitle("Quick Actions"),
                createMenu(stage, regularUser)
        );

        StackPane root = new StackPane(card);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: -app-background;");
        return RegularUserPageLayout.wrap(stage, regularUser, root);
    }

    private static VBox createNotificationSummary(
            Stage stage, RegularUser regularUser
    ) {
        Label title = new Label("Notifications");
        title.setStyle(
                "-fx-font-size: 14px; -fx-font-weight: bold; "
                        + "-fx-text-fill: -app-text-secondary;"
        );

        Label unreadLabel = new Label();
        unreadLabel.setStyle(
                "-fx-font-size: 12px; -fx-font-weight: bold; "
                        + "-fx-text-fill: -app-info-text;"
        );
        HBox heading = new HBox(10, title, unreadLabel);
        heading.setAlignment(Pos.CENTER_LEFT);

        Label latestMessage = new Label();
        latestMessage.setWrapText(true);
        latestMessage.setStyle(
                "-fx-font-size: 12px; -fx-text-fill: -app-secondary-text;"
        );
        HBox.setHgrow(latestMessage, Priority.ALWAYS);

        Button openInbox = createInboxButton(stage, regularUser);

        HBox content = new HBox(12, latestMessage, openInbox);
        content.setAlignment(Pos.CENTER_LEFT);

        VBox box = new VBox(7, heading, content);
        box.setPadding(new Insets(12));
        box.setStyle(
                "-fx-background-color: -app-info-surface; "
                        + "-fx-background-radius: 12;"
        );

        Runnable refresh = () -> refreshNotificationSummary(
                regularUser, unreadLabel, latestMessage
        );
        refresh.run();
        startDueDateCheck(regularUser, refresh);
        return box;
    }

    private static Button createInboxButton(
            Stage stage, RegularUser regularUser
    ) {
        Button button = new Button("Open Inbox");
        button.setStyle("""
                    -fx-background-color: -app-primary-blue;
                    -fx-text-fill: white;
                    -fx-font-size: 12px;
                    -fx-font-weight: bold;
                    -fx-background-radius: 9;
                    -fx-cursor: hand;
                    -fx-padding: 8 13 8 13;
                """);
        button.setOnAction(event -> openPane(
                stage,
                NotificationController.getPane(stage, regularUser)
        ));
        return button;
    }

    private static void refreshNotificationSummary(
            RegularUser user, Label unreadLabel, Label latestMessage
    ) {
        List<Notification> notifications =
                NotificationService.getNotifications(user);
        int unreadCount = NotificationService.getUnreadCount(user);
        unreadLabel.setText(unreadCount + " unread");

        if (notifications.isEmpty()) {
            latestMessage.setText("No notifications yet.");
            UIStyleHelper.animateNotification(latestMessage);
            return;
        }
        Notification latest = notifications.get(0);
        latestMessage.setText(
                NotificationService.getTitle(latest) + ": "
                        + NotificationService.getMessage(latest)
        );
        UIStyleHelper.animateNotification(latestMessage);
    }

    private static void startDueDateCheck(
            RegularUser user, Runnable refresh
    ) {
        Task<Void> checkTask = new Task<>() {
            @Override
            protected Void call() {
                NotificationService.checkUpcomingDueDates(user);
                return null;
            }
        };
        checkTask.setOnSucceeded(event -> refresh.run());

        Thread checkThread = new Thread(
                checkTask, "due-date-notification-check"
        );
        checkThread.setDaemon(true);
        checkThread.start();
    }

    private static VBox createHeader(RegularUser regularUser) {
        Label title = new Label("Dashboard");
        title.setStyle(
                "-fx-font-size: 24px; -fx-font-weight: bold; "
                        + "-fx-text-fill: -app-heading-text;"
        );

        Label subtitle = new Label(
                "Here is your library summary  |  User ID: "
                        + regularUser.getId()
        );
        subtitle.setStyle(
                "-fx-font-size: 13px; -fx-text-fill: -app-muted-text;"
        );
        return new VBox(4, title, subtitle);
    }

    private static HBox createSummary(RegularUser regularUser) {
        VBox borrowed = createInfoCard(
                "Borrowed Items",
                String.valueOf(
                        DashboardStatisticsService.getBorrowedItemCount(
                                regularUser
                        )
                ),
                "-app-info-surface",
                "-app-info-text"
        );
        VBox reservations = createInfoCard(
                "Active Reservations",
                String.valueOf(
                        DashboardStatisticsService.getActiveReservationCount(
                                regularUser
                        )
                ),
                "-app-success-surface",
                "-app-success-text"
        );
        VBox debts = createInfoCard(
                "Current Debts",
                formatMoney(
                        DashboardStatisticsService.getCurrentDebt(regularUser)
                ),
                "-app-warning-surface",
                "-app-warning-text"
        );

        HBox summary = new HBox(12, borrowed, reservations, debts);
        HBox.setHgrow(borrowed, Priority.ALWAYS);
        HBox.setHgrow(reservations, Priority.ALWAYS);
        HBox.setHgrow(debts, Priority.ALWAYS);
        return summary;
    }

    private static VBox createInfoCard(
            String heading, String value, String background, String color
    ) {
        Label title = new Label(heading);
        title.setStyle("-fx-font-size: 12px; -fx-text-fill: -app-secondary-text;");

        Label number = new Label(value);
        number.setStyle(
                "-fx-font-size: 18px; -fx-font-weight: bold; "
                        + "-fx-text-fill: " + color + ";"
        );

        VBox box = new VBox(4, title, number);
        box.setPadding(new Insets(14));
        box.setMaxWidth(Double.MAX_VALUE);
        box.setStyle(
                "-fx-background-color: " + background + "; "
                        + "-fx-background-radius: 12;"
        );
        return box;
    }

    private static Label createSectionTitle(String text) {
        Label label = new Label(text);
        label.setStyle(
                "-fx-font-size: 15px; -fx-font-weight: bold; "
                        + "-fx-text-fill: -app-text-secondary;"
        );
        return label;
    }

    private static ListView<String> createTransactionList(
            RegularUser regularUser
    ) {
        ListView<String> list = new ListView<>();
        list.setMinHeight(130);
        list.setPrefHeight(150);
        list.setFixedCellSize(38);
        list.setPlaceholder(new Label("No transactions yet."));
        list.setStyle("""
                    -fx-background-radius: 12;
                    -fx-border-radius: 12;
                    -fx-border-color: -app-border;
                    -fx-background-color: -app-surface-alt;
                    -fx-font-size: 13px;
                    -fx-padding: 6;
                """);
        VBox.setVgrow(list, Priority.ALWAYS);

        List<String> rows = DashboardStatisticsService
                .getRecentTransactions(regularUser)
                .stream()
                .map(transaction -> formatTransaction(transaction))
                .toList();
        list.getItems().setAll(rows);
        return list;
    }

    private static String formatTransaction(Transaction transaction) {
        return transaction.toShortString() + "  |  "
                + transaction.getTimeDate().toLocalDate();
    }

    private static HBox createMenu(
            Stage stage, RegularUser regularUser
    ) {
        VBox leftColumn = createLeftMenu(stage, regularUser);
        VBox rightColumn = createRightMenu(stage, regularUser);
        HBox menu = new HBox(12, leftColumn, rightColumn);
        menu.setAlignment(Pos.CENTER);
        return menu;
    }

    private static VBox createLeftMenu(
            Stage stage, RegularUser regularUser
    ) {
        Button search = createButton("Search Items", BLUE);
        Button wallet = createButton("Wallet Management", BLUE);
        Button support = createButton("Support Messages", BLUE);
        Button reservations = createButton("Reservations", BLUE);

        search.setOnAction(event -> openPane(
                stage,
                SearchController.getSearchMenuPane(stage, regularUser)
        ));
        wallet.setOnAction(event -> openPane(
                stage,
                WalletManagementController.getPane(stage, regularUser)
        ));
        support.setOnAction(event -> openPane(
                stage,
                SupportMessagesController.getPane(stage, regularUser)
        ));
        reservations.setOnAction(event -> openPane(
                stage,
                ReservationController.getPane(stage, regularUser)
        ));

        return new VBox(10, search, wallet, support, reservations);
    }

    private static VBox createRightMenu(
            Stage stage, RegularUser regularUser
    ) {
        Button loan = createButton("Loan & Borrowed Items", BLUE);
        Button fines = createButton("Fines and Debts", "-app-primary-orange");
        Button account = createButton("Account Settings", "-app-neutral-button");
        Button logout = createButton("Logout", "-app-primary-red");

        loan.setOnAction(event -> openPane(
                stage,
                LoanController.getPane(stage, regularUser)
        ));
        fines.setOnAction(event -> openPane(
                stage,
                FineController.getPane(stage, regularUser)
        ));
        account.setOnAction(event -> openPane(
                stage,
                AccountSettingsController.getPane(stage, regularUser)
        ));
        logout.setOnAction(event -> openPane(
                stage,
                RegularUserLoginController.getLoginPane(stage)
        ));

        return new VBox(10, loan, fines, account, logout);
    }

    private static Button createButton(String text, String color) {
        return UIStyleHelper.createStyledButton(text, color, WHITE);
    }

    private static void openPane(Stage stage, Parent pane) {
        Scene scene = new Scene(
                pane,
                stage.getScene().getWidth(),
                stage.getScene().getHeight()
        );
        UIStyleHelper.switchScene(stage, scene);
    }

    private static String formatMoney(double amount) {
        return String.format("%,.2f Tomans", amount);
    }
}
