package ir.ac.kntu.ui.controller;

import ir.ac.kntu.model.finance.Transaction;
import ir.ac.kntu.model.finance.Wallet;
import ir.ac.kntu.model.users.regular.RegularUser;
import ir.ac.kntu.ui.utils.UIStyleHelper;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.ArrayList;

public final class WalletManagementController {

    private WalletManagementController() {
    }

    public static Parent getPane(
            Stage stage, RegularUser regularUser
    ) {
        Wallet wallet = regularUser.getWallet();

        StackPane root = new StackPane();
        root.setPadding(new Insets(25));
        root.setStyle("-fx-background-color: -app-background;");

        VBox card = new VBox(14);
        card.setMaxWidth(700);
        card.setMaxHeight(620);
        card.setPadding(new Insets(25));
        card.setStyle("""
                    -fx-background-color: -app-surface;
                    -fx-background-radius: 18;
                    -fx-effect: dropshadow(
                        gaussian, rgba(0,0,0,0.12), 18, 0.2, 0, 4
                    );
                """);

        Label title = new Label("Wallet Management");
        title.setStyle(
                "-fx-font-size: 24px; -fx-font-weight: bold; "
                        + "-fx-text-fill: -app-heading-text;"
        );

        Label subtitle = new Label(
                "Check your balance, add funds, and view transactions"
        );
        subtitle.setStyle(
                "-fx-font-size: 13px; -fx-text-fill: -app-muted-text;"
        );

        Label balanceTitle = new Label("Available Balance");
        balanceTitle.setStyle(
                "-fx-font-size: 13px; -fx-text-fill: -app-secondary-text;"
        );

        Label balanceLabel = new Label(formatBalance(wallet));
        balanceLabel.setStyle(
                "-fx-font-size: 25px; -fx-font-weight: bold; "
                        + "-fx-text-fill: -app-info-text;"
        );

        VBox balanceBox = new VBox(4, balanceTitle, balanceLabel);
        balanceBox.setPadding(new Insets(14));
        balanceBox.setStyle(
                "-fx-background-color: -app-info-surface; "
                        + "-fx-background-radius: 12;"
        );

        TextField amountField = new TextField();
        amountField.setPromptText("Enter deposit amount");
        amountField.setPrefHeight(42);
        amountField.setStyle("""
                    -fx-background-radius: 10;
                    -fx-border-radius: 10;
                    -fx-border-color: -app-border;
                    -fx-border-width: 1.2;
                    -fx-font-size: 14px;
                    -fx-padding: 0 12 0 12;
                """);

        Button depositButton = new Button("Add Funds");
        depositButton.setPrefHeight(42);
        depositButton.setStyle("""
                    -fx-background-color: -app-primary-green;
                    -fx-text-fill: white;
                    -fx-font-size: 14px;
                    -fx-font-weight: bold;
                    -fx-background-radius: 10;
                    -fx-cursor: hand;
                    -fx-padding: 0 20 0 20;
                """);

        HBox depositRow = new HBox(10, amountField, depositButton);
        HBox.setHgrow(amountField, Priority.ALWAYS);

        Label messageLabel = new Label();
        messageLabel.setStyle("-fx-font-size: 12px;");

        Label historyTitle = new Label("Transaction History");
        historyTitle.setStyle(
                "-fx-font-size: 15px; -fx-font-weight: bold; "
                        + "-fx-text-fill: -app-text-secondary;"
        );

        DatePicker startDate = new DatePicker();
        startDate.setPromptText("Start date");
        startDate.setPrefWidth(145);

        DatePicker endDate = new DatePicker();
        endDate.setPromptText("End date");
        endDate.setPrefWidth(145);

        Button filterButton = new Button("Filter");
        filterButton.setStyle("""
                    -fx-background-color: -app-primary-blue;
                    -fx-text-fill: white;
                    -fx-font-weight: bold;
                    -fx-background-radius: 8;
                    -fx-cursor: hand;
                    -fx-padding: 9 16 9 16;
                """);

        Button showAllButton = new Button("Show All");
        showAllButton.setStyle("""
                    -fx-background-color: -app-secondary-button;
                    -fx-text-fill: -app-text;
                    -fx-font-weight: bold;
                    -fx-background-radius: 8;
                    -fx-cursor: hand;
                    -fx-padding: 9 16 9 16;
                """);

        HBox filterRow = new HBox(
                10, startDate, endDate, filterButton, showAllButton
        );

        ListView<String> historyList = new ListView<>();
        historyList.setPrefHeight(230);
        historyList.setStyle("""
                    -fx-background-radius: 12;
                    -fx-border-radius: 12;
                    -fx-border-color: -app-border;
                    -fx-background-color: -app-surface-alt;
                    -fx-padding: 6;
                """);

        depositButton.setOnAction(event -> {
            try {
                double amount = Double.parseDouble(
                        amountField.getText().trim()
                );
                if (amount <= 0 || !Double.isFinite(amount)) {
                    throw new NumberFormatException();
                }

                wallet.deposit(amount);
                balanceLabel.setText(formatBalance(wallet));
                amountField.clear();
                startDate.setValue(null);
                endDate.setValue(null);
                refreshHistory(wallet, historyList, null, null);
                messageLabel.setText("Funds added successfully.");
                messageLabel.setStyle(
                        "-fx-font-size: 12px; -fx-text-fill: -app-success-text;"
                );
            } catch (NumberFormatException exception) {
                messageLabel.setText("Please enter a positive number.");
                messageLabel.setStyle(
                        "-fx-font-size: 12px; -fx-text-fill: -app-error-text;"
                );
            }
        });
        amountField.setOnAction(event -> depositButton.fire());

        filterButton.setOnAction(event -> {
            LocalDate start = startDate.getValue();
            LocalDate end = endDate.getValue();
            if (start != null && end != null && start.isAfter(end)) {
                messageLabel.setText(
                        "Start date cannot be after end date."
                );
                messageLabel.setStyle(
                        "-fx-font-size: 12px; -fx-text-fill: -app-error-text;"
                );
                return;
            }
            refreshHistory(wallet, historyList, start, end);
            messageLabel.setText("");
        });

        showAllButton.setOnAction(event -> {
            startDate.setValue(null);
            endDate.setValue(null);
            refreshHistory(wallet, historyList, null, null);
            messageLabel.setText("");
        });

        Button backButton = new Button("\u2190 Back to Dashboard");
        backButton.setStyle("""
                    -fx-background-color: -app-secondary-button;
                    -fx-text-fill: -app-text;
                    -fx-font-size: 13px;
                    -fx-font-weight: bold;
                    -fx-background-radius: 10;
                    -fx-cursor: hand;
                    -fx-padding: 10 18 10 18;
                """);
        backButton.setOnAction(event -> {
            Scene scene = new Scene(
                    RegularUserDashboardController.getDashboardPane(
                            stage, regularUser
                    ),
                    stage.getScene().getWidth(),
                    stage.getScene().getHeight()
            );
            UIStyleHelper.switchScene(stage, scene);
        });

        card.getChildren().addAll(
                title,
                subtitle,
                balanceBox,
                depositRow,
                messageLabel,
                historyTitle,
                filterRow,
                historyList,
                backButton
        );
        root.getChildren().add(card);
        refreshHistory(wallet, historyList, null, null);
        return RegularUserPageLayout.wrap(stage, regularUser, root);
    }

    private static void refreshHistory(
            Wallet wallet,
            ListView<String> historyList,
            LocalDate start,
            LocalDate end
    ) {
        ArrayList<String> rows = new ArrayList<>();

        for (Transaction transaction : wallet.getTransactions()) {
            LocalDate transactionDate =
                    transaction.getTimeDate().toLocalDate();

            boolean isAfterStart =
                    start == null || !transactionDate.isBefore(start);
            boolean isBeforeEnd =
                    end == null || !transactionDate.isAfter(end);

            if (isAfterStart && isBeforeEnd) {
                String row = transaction.toShortString()
                        + " | " + transactionDate;
                rows.add(0, row);
            }
        }

        historyList.getItems().setAll(rows);
        historyList.setPlaceholder(
                new Label("No transactions found.")
        );
    }

    private static String formatBalance(Wallet wallet) {
        return String.format("%,.2f Tomans", wallet.getBalance());
    }
}
