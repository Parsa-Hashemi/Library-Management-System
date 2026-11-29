package ir.ac.kntu.ui.controller;

import ir.ac.kntu.exception.InsufficientBalanceException;
import ir.ac.kntu.model.users.regular.RegularUser;
import ir.ac.kntu.ui.utils.UIStyleHelper;
import javafx.geometry.Insets;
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
import java.util.Map;

public final class FineController {
    private static final String WHITE = "white";

    private FineController() {
    }

    public static Parent getPane(Stage stage, RegularUser regularUser) {
        StackPane root = UIStyleHelper.createMainContainer();
        VBox contentBox = (VBox) root.getChildren().get(0);
        contentBox.setPrefSize(650, 600);
        contentBox.setSpacing(16);

        VBox header = createHeader();
        Label totalFineLabel = new Label();
        Label balanceLabel = new Label();
        HBox summary = createSummary(totalFineLabel, balanceLabel);
        Label listTitle = createListTitle();
        ListView<String> fineList = createFineList();
        ArrayList<String> fineIds = new ArrayList<>();
        Label messageLabel = new Label();
        Button payButton = UIStyleHelper.createStyledButton(
                "Pay Selected Fine", "-app-primary-green", WHITE
        );
        Button backButton = UIStyleHelper.createStyledButton(
                "\u2190 Back to Dashboard", "-app-neutral-button", WHITE
        );

        payButton.setOnAction(event -> {
            boolean paid = paySelectedFine(
                    regularUser, fineList, fineIds, messageLabel
            );
            if (paid) {
                refreshFines(regularUser, fineList, fineIds);
                refreshSummary(
                        regularUser, totalFineLabel, balanceLabel
                );
            }
        });
        backButton.setOnAction(event ->
                openDashboard(stage, regularUser)
        );

        HBox buttons = new HBox(10, payButton, backButton);
        contentBox.getChildren().addAll(
                header, summary, listTitle, fineList, messageLabel, buttons
        );
        refreshFines(regularUser, fineList, fineIds);
        refreshSummary(regularUser, totalFineLabel, balanceLabel);
        return RegularUserPageLayout.wrap(stage, regularUser, root);
    }

    private static VBox createHeader() {
        Label title = new Label("Outstanding Fines & Debts");
        title.setStyle(
                "-fx-font-size: 24px; -fx-font-weight: bold; "
                        + "-fx-text-fill: -app-heading-text;"
        );
        Label subtitle = new Label(
                "Select an overdue item and pay its fine from your wallet"
        );
        subtitle.setStyle(
                "-fx-font-size: 13px; -fx-text-fill: -app-muted-text;"
        );
        return new VBox(4, title, subtitle);
    }

    private static HBox createSummary(
            Label totalFineLabel, Label balanceLabel
    ) {
        VBox totalBox = createInfoBox(
                "Total Fine", totalFineLabel,
                "-app-warning-surface", "-app-warning-text"
        );
        VBox balanceBox = createInfoBox(
                "Wallet Balance", balanceLabel, "-app-info-surface", "-app-info-text"
        );
        HBox summary = new HBox(12, totalBox, balanceBox);
        HBox.setHgrow(totalBox, Priority.ALWAYS);
        HBox.setHgrow(balanceBox, Priority.ALWAYS);
        return summary;
    }

    private static VBox createInfoBox(
            String title, Label amount, String background, String color
    ) {
        Label heading = new Label(title);
        heading.setStyle("-fx-font-size: 13px; -fx-text-fill: -app-secondary-text;");
        amount.setStyle(
                "-fx-font-size: 22px; -fx-font-weight: bold; "
                        + "-fx-text-fill: " + color + ";"
        );
        VBox box = new VBox(4, heading, amount);
        box.setPadding(new Insets(14));
        box.setMaxWidth(Double.MAX_VALUE);
        box.setStyle(
                "-fx-background-color: " + background + "; "
                        + "-fx-background-radius: 12;"
        );
        return box;
    }

    private static Label createListTitle() {
        Label listTitle = new Label("Overdue Items");
        listTitle.setStyle(
                "-fx-font-size: 15px; -fx-font-weight: bold; "
                        + "-fx-text-fill: -app-text-secondary;"
        );
        return listTitle;
    }

    private static ListView<String> createFineList() {
        ListView<String> fineList = new ListView<>();
        fineList.setPrefHeight(260);
        fineList.setStyle("""
                    -fx-background-radius: 12;
                    -fx-border-radius: 12;
                    -fx-border-color: -app-border;
                    -fx-background-color: -app-surface-alt;
                    -fx-padding: 6;
                """);
        return fineList;
    }

    private static boolean paySelectedFine(
            RegularUser regularUser,
            ListView<String> fineList,
            ArrayList<String> fineIds,
            Label messageLabel
    ) {
        int index = fineList.getSelectionModel().getSelectedIndex();
        if (index < 0) {
            showMessage(
                    messageLabel, "Please select an item first.",
                    "-app-error-text"
            );
            return false;
        }

        String itemId = fineIds.get(index);
        double amount = regularUser.calculateFineForItem(itemId);
        try {
            regularUser.paySingleItemFine(itemId, amount);
            showMessage(
                    messageLabel,
                    "Fine for item " + itemId + " was paid.",
                    "-app-success-text"
            );
            return true;
        } catch (InsufficientBalanceException exception) {
            showMessage(
                    messageLabel, exception.getMessage(), "-app-error-text"
            );
            return false;
        }
    }

    private static void refreshFines(
            RegularUser regularUser,
            ListView<String> fineList,
            ArrayList<String> fineIds
    ) {
        Map<String, Double> fines = regularUser.getFinesMap();
        ArrayList<String> rows = new ArrayList<>();
        fineIds.clear();

        for (Map.Entry<String, Double> fine : fines.entrySet()) {
            fineIds.add(fine.getKey());
            rows.add(
                    "Item ID: " + fine.getKey()
                            + "   |   Fine: "
                            + formatMoney(fine.getValue())
            );
        }

        fineList.getItems().setAll(rows);
        fineList.setPlaceholder(
                new Label("You have no outstanding fines. Great job!")
        );
    }

    private static void refreshSummary(
            RegularUser regularUser,
            Label totalFineLabel,
            Label balanceLabel
    ) {
        totalFineLabel.setText(
                formatMoney(regularUser.calculateTotalFine())
        );
        balanceLabel.setText(
                formatMoney(regularUser.getWallet().getBalance())
        );
    }

    private static void showMessage(
            Label label, String message, String color
    ) {
        label.setText(message);
        label.setStyle(
                "-fx-font-size: 12px; -fx-text-fill: " + color + ";"
        );
    }

    private static void openDashboard(
            Stage stage, RegularUser regularUser
    ) {
        Scene scene = new Scene(
                RegularUserDashboardController.getDashboardPane(
                        stage, regularUser
                ),
                stage.getScene().getWidth(),
                stage.getScene().getHeight()
        );
        UIStyleHelper.switchScene(stage, scene);
    }

    private static String formatMoney(double amount) {
        return String.format("%,.2f Tomans", amount);
    }
}
