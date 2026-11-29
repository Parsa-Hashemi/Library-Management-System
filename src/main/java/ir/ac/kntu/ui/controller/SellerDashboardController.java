package ir.ac.kntu.ui.controller;

import ir.ac.kntu.model.finance.Transaction;
import ir.ac.kntu.model.items.Item;
import ir.ac.kntu.model.users.seller.Seller;
import ir.ac.kntu.service.items.ItemService;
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
import java.util.Collections;
import java.util.List;

public final class SellerDashboardController {
    private static final String ORANGE = "-app-primary-orange";
    private static final String WHITE = "white";
    private static final String SEPARATOR = "  |  ";

    private SellerDashboardController() {
    }

    public static Parent getPane(Stage stage, Seller seller) {
        VBox card = createCard();
        Label reportMessage = createReportMessage();

        card.getChildren().addAll(
                createHeader(seller),
                createSummary(seller),
                createSectionTitle("Your Items"),
                createItemsList(seller),
                createSectionTitle("Recent Wallet Activity"),
                createTransactionList(seller),
                reportMessage,
                createActions(stage, seller, reportMessage)
        );

        StackPane root = new StackPane(card);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: -app-background;");
        return root;
    }

    private static VBox createCard() {
        VBox card = new VBox(12);
        card.setPrefWidth(720);
        card.setMaxWidth(720);
        card.setPadding(new Insets(24));
        card.setStyle("""
                    -fx-background-color: -app-surface;
                    -fx-background-radius: 18;
                    -fx-effect: dropshadow(
                        gaussian, rgba(0,0,0,0.12), 18, 0.2, 0, 4
                    );
                """);
        return card;
    }

    private static VBox createHeader(Seller seller) {
        Label title = new Label(seller.getCompanyName());
        title.setStyle(
                "-fx-font-size: 25px; -fx-font-weight: bold; "
                        + "-fx-text-fill: -app-heading-text;"
        );

        Label subtitle = new Label(
                "Seller dashboard  |  ID: " + seller.getId()
        );
        subtitle.setStyle(
                "-fx-font-size: 13px; -fx-text-fill: -app-muted-text;"
        );
        return new VBox(4, title, subtitle);
    }

    private static HBox createSummary(Seller seller) {
        List<Item> items = getSellerItems(seller);
        int totalBorrows = items.stream()
                .mapToInt(Item::getTotalBorrows)
                .sum();

        VBox balance = createStatCard(
                "Wallet Balance", formatMoney(seller.getWalletBalance()),
                "-app-warning-surface", "-app-warning-text"
        );
        VBox itemCount = createStatCard(
                "Library Items", String.valueOf(items.size()),
                "-app-info-surface", "-app-info-text"
        );
        VBox borrows = createStatCard(
                "Total Borrows", String.valueOf(totalBorrows),
                "-app-success-surface", "-app-success-text"
        );

        HBox row = new HBox(12, balance, itemCount, borrows);
        HBox.setHgrow(balance, Priority.ALWAYS);
        HBox.setHgrow(itemCount, Priority.ALWAYS);
        HBox.setHgrow(borrows, Priority.ALWAYS);
        return row;
    }

    private static VBox createStatCard(
            String heading, String value, String background, String color
    ) {
        Label title = new Label(heading);
        title.setStyle(
                "-fx-font-size: 12px; -fx-text-fill: -app-secondary-text;"
        );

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

    private static ListView<String> createItemsList(Seller seller) {
        ListView<String> list = createList("No items are assigned to this seller.");
        list.setPrefHeight(150);
        list.setMinHeight(120);
        list.getItems().setAll(
                getSellerItems(seller).stream()
                        .map(SellerDashboardController::formatItem)
                        .toList()
        );
        return list;
    }

    private static String formatItem(Item item) {
        return item.getTitle() + SEPARATOR + item.getItemType()
                + SEPARATOR + item.getId()
                + SEPARATOR + item.getCopiesAvailable() + "/"
                + item.getTotalCopies() + " available"
                + SEPARATOR + item.getTotalBorrows() + " borrows";
    }

    private static ListView<String> createTransactionList(Seller seller) {
        ListView<String> list = createList("No wallet activity yet.");
        list.setPrefHeight(112);
        list.setMinHeight(90);

        ArrayList<Transaction> transactions =
                seller.getWallet().getTransactions();
        Collections.reverse(transactions);
        list.getItems().setAll(
                transactions.stream()
                        .limit(4)
                        .map(SellerDashboardController::formatTransaction)
                        .toList()
        );
        return list;
    }

    private static String formatTransaction(Transaction transaction) {
        return transaction.toShortString() + " Tomans  |  "
                + transaction.getTimeDate().toLocalDate();
    }

    private static ListView<String> createList(String emptyMessage) {
        ListView<String> list = new ListView<>();
        list.setFixedCellSize(36);
        list.setPlaceholder(new Label(emptyMessage));
        list.setStyle("""
                    -fx-background-radius: 12;
                    -fx-border-radius: 12;
                    -fx-border-color: -app-border;
                    -fx-background-color: -app-surface-alt;
                    -fx-font-size: 13px;
                    -fx-padding: 5;
                """);
        VBox.setVgrow(list, Priority.ALWAYS);
        return list;
    }

    private static Label createReportMessage() {
        Label message = new Label();
        message.setManaged(false);
        message.setVisible(false);
        return message;
    }

    private static HBox createActions(
            Stage stage, Seller seller, Label reportMessage
    ) {
        Button report = UIStyleHelper.createStyledButton(
                "Generate Financial Report", ORANGE, WHITE
        );
        Button logout = UIStyleHelper.createStyledButton(
                "Logout", "-app-neutral-button", WHITE
        );

        report.setMinWidth(0);
        report.setMaxWidth(Double.MAX_VALUE);
        logout.setMinWidth(120);
        logout.setMaxWidth(120);
        HBox.setHgrow(report, Priority.ALWAYS);

        report.setOnAction(event -> generateReport(seller, reportMessage));
        logout.setOnAction(event -> openLogin(stage));

        HBox actions = new HBox(10, report, logout);
        actions.setAlignment(Pos.CENTER_LEFT);
        return actions;
    }

    private static void generateReport(Seller seller, Label message) {
        seller.requestForReport();
        message.setText(
                "Report created: report_" + seller.getCompanyName() + ".html"
        );
        message.setStyle(
                "-fx-font-size: 12px; -fx-font-weight: bold; "
                        + "-fx-text-fill: -app-success-text;"
        );
        message.setManaged(true);
        message.setVisible(true);
        UIStyleHelper.animateNotification(message);
    }

    private static void openLogin(Stage stage) {
        Scene scene = new Scene(
                SellerLoginController.getLoginPane(stage),
                stage.getScene().getWidth(),
                stage.getScene().getHeight()
        );
        UIStyleHelper.switchScene(stage, scene);
    }

    private static List<Item> getSellerItems(Seller seller) {
        ArrayList<Item> items = new ArrayList<>();
        for (String itemId : seller.getMyItemIds()) {
            Item item = ItemService.findItemById(itemId);
            if (item != null) {
                items.add(item);
            }
        }
        return items;
    }

    private static String formatMoney(double amount) {
        return String.format("%,.2f Tomans", amount);
    }
}
