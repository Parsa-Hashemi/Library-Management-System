package ir.ac.kntu.ui.controller;

import ir.ac.kntu.exception.AccessDeniedException;
import ir.ac.kntu.exception.DataNotFoundException;
import ir.ac.kntu.exception.InvalidInputException;
import ir.ac.kntu.exception.OutstandingFineException;
import ir.ac.kntu.exception.ReservationLimitExceededException;
import ir.ac.kntu.model.items.Item;
import ir.ac.kntu.model.users.regular.RegularUser;
import ir.ac.kntu.repository.ItemRepository;
import ir.ac.kntu.repository.ReservationRepository;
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

import java.time.LocalDate;
import java.util.Map;

public final class LoanController {
    private static final String BLUE = "-app-primary-blue";
    private static final String GREEN = "-app-primary-green";
    private static final String RED = "-app-primary-red";
    private static final String WHITE = "white";
    private static final String SECTION_STYLE =
            "-fx-font-size: 15px; -fx-font-weight: bold; "
                    + "-fx-text-fill: -app-text-secondary;";

    private LoanController() {
    }

    public static Parent getPane(Stage stage, RegularUser user) {
        StackPane root = UIStyleHelper.createMainContainer();
        VBox card = (VBox) root.getChildren().get(0);
        card.setPrefSize(620, 650);
        card.setMaxSize(620, 650);
        card.setPadding(new Insets(25));
        card.setSpacing(14);
        card.setAlignment(Pos.TOP_LEFT);

        Label title = createTitle();
        Label subtitle = createSubtitle();
        Label availableTitle = createSectionTitle("Available Items");
        ListView<String> availableList = createAvailableList();
        Label status = createStatusLabel();
        ListView<String> borrowedList = createBorrowedList();

        HBox borrowBox = createBorrowBox(
                user, availableList, borrowedList, status
        );
        HBox actionBox = createActionBox(
                user, availableList, borrowedList, status
        );
        Button backButton = createBackButton(stage, user);

        card.getChildren().addAll(
                title, subtitle, availableTitle, availableList,
                borrowBox, status, borrowedList, actionBox, backButton
        );
        loadAvailableItems(availableList, user);
        loadBorrowedItems(user, borrowedList, status);
        return RegularUserPageLayout.wrap(stage, user, root);
    }

    private static Label createTitle() {
        Label title = new Label("Loan & Borrowed Items");
        title.setStyle(
                "-fx-font-size: 24px; -fx-font-weight: bold; "
                        + "-fx-text-fill: -app-heading-text;"
        );
        return title;
    }

    private static Label createSubtitle() {
        Label subtitle = new Label(
                "Select or double-click an available item to borrow it"
        );
        subtitle.setStyle(
                "-fx-font-size: 13px; -fx-text-fill: -app-muted-text;"
        );
        return subtitle;
    }

    private static HBox createBorrowBox(
            RegularUser user,
            ListView<String> availableList,
            ListView<String> list,
            Label status
    ) {
        Button borrowButton = UIStyleHelper.createStyledButton(
                "Borrow Selected Item", GREEN, WHITE
        );
        borrowButton.setMinWidth(190);
        borrowButton.setMaxWidth(190);

        borrowButton.setOnAction(event -> {
            borrowSelectedItem(user, availableList, list, status);
            loadAvailableItems(availableList, user);
        });
        availableList.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2
                    && availableList.getSelectionModel()
                    .getSelectedItem() != null) {
                borrowButton.fire();
            }
        });

        HBox box = new HBox(borrowButton);
        box.setAlignment(Pos.CENTER_RIGHT);
        return box;
    }

    private static ListView<String> createBorrowedList() {
        ListView<String> list = new ListView<>();
        list.setMinHeight(100);
        list.setPrefHeight(140);
        list.setPlaceholder(new Label("You have no borrowed items."));
        list.setStyle("""
                    -fx-background-radius: 12;
                    -fx-border-radius: 12;
                    -fx-border-color: -app-border;
                    -fx-background-color: -app-surface-alt;
                    -fx-padding: 6;
                """);
        VBox.setVgrow(list, Priority.ALWAYS);
        return list;
    }

    private static Label createSectionTitle(String text) {
        Label title = new Label(text);
        title.setStyle(SECTION_STYLE);
        return title;
    }

    private static ListView<String> createAvailableList() {
        ListView<String> list = new ListView<>();
        list.setMinHeight(130);
        list.setPrefHeight(130);
        list.setMaxHeight(130);
        list.setPlaceholder(new Label("No items are currently available."));
        list.setStyle("""
                    -fx-background-radius: 12;
                    -fx-border-radius: 12;
                    -fx-border-color: -app-border;
                    -fx-background-color: -app-surface-alt;
                    -fx-padding: 6;
                """);
        return list;
    }

    private static HBox createActionBox(
            RegularUser user,
            ListView<String> availableList,
            ListView<String> list,
            Label status
    ) {
        Button returnButton = createSmallButton("Return Selected", RED);
        Button renewButton = createSmallButton("Renew Selected", BLUE);

        returnButton.setOnAction(event -> {
            manageSelectedItem(user, list, status, false);
            loadAvailableItems(availableList, user);
        });
        renewButton.setOnAction(event ->
                manageSelectedItem(user, list, status, true)
        );
        return new HBox(10, returnButton, renewButton);
    }

    private static Button createSmallButton(String text, String color) {
        Button button = UIStyleHelper.createStyledButton(text, color, WHITE);
        button.setMinWidth(150);
        button.setMaxWidth(150);
        return button;
    }

    private static Label createStatusLabel() {
        Label status = new Label();
        status.setStyle(SECTION_STYLE);
        return status;
    }

    private static Button createBackButton(
            Stage stage, RegularUser user
    ) {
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
        backButton.setOnAction(event -> openDashboard(stage, user));
        return backButton;
    }

    private static void borrowSelectedItem(
            RegularUser user,
            ListView<String> availableList,
            ListView<String> borrowedList,
            Label status
    ) {
        String selectedRow = availableList.getSelectionModel()
                .getSelectedItem();
        if (selectedRow == null) {
            showMessage(status, "Please select an item first.", false);
            return;
        }

        try {
            String itemId = selectedRow.split("\\|")[0].trim();
            checkOutstandingFine(user);
            user.loanItem(itemId);
            loadBorrowedItems(user, borrowedList, status);
            showMessage(
                    status, "Item borrowed successfully. " + getUsage(user),
                    true
            );
        } catch (AccessDeniedException
                 | DataNotFoundException
                 | InvalidInputException
                 | OutstandingFineException
                 | ReservationLimitExceededException exception) {
            showMessage(status, exception.getMessage(), false);
        }
    }

    private static void checkOutstandingFine(RegularUser user) {
        if (user.calculateTotalFine() > 0) {
            throw new OutstandingFineException(user.calculateTotalFine());
        }
    }

    private static void manageSelectedItem(
            RegularUser user,
            ListView<String> list,
            Label status,
            boolean renew
    ) {
        String selectedRow = list.getSelectionModel().getSelectedItem();
        if (selectedRow == null) {
            showMessage(status, "Please select an item first.", false);
            return;
        }

        try {
            String itemId = selectedRow.split("\\|")[0].trim();
            if (renew) {
                user.renewItemExpiry(itemId);
            } else {
                user.returnItem(itemId);
            }
            loadBorrowedItems(user, list, status);
            String success = renew
                    ? "Item renewed successfully."
                    : "Item returned successfully.";
            showMessage(status, success + " " + getUsage(user), true);
        } catch (DataNotFoundException
                 | OutstandingFineException exception) {
            showMessage(status, exception.getMessage(), false);
        }
    }

    private static void loadBorrowedItems(
            RegularUser user,
            ListView<String> list,
            Label status
    ) {
        Map<String, LocalDate> borrowedItems = user.getBorrowedItems();
        list.getItems().clear();

        for (Map.Entry<String, LocalDate> entry : borrowedItems.entrySet()) {
            String itemId = entry.getKey();
            Item item = ItemService.findItemById(itemId);
            String title = item == null ? "Unknown item" : item.getTitle();
            list.getItems().add(
                    itemId + "   |   " + title
                            + "   |   Due: " + entry.getValue()
            );
        }

        status.setText("My Borrowed Items   \u2022   " + getUsage(user));
        status.setStyle(SECTION_STYLE);
    }

    private static void loadAvailableItems(
            ListView<String> list, RegularUser user
    ) {
        list.getItems().clear();
        for (Item item : ItemRepository.getInstance().getAllItems()) {
            boolean canBorrow = ReservationRepository.getInstance()
                    .canUserBorrow(item.getId(), user.getId());
            if (item.isAvailable() && canBorrow) {
                list.getItems().add(
                        item.getId() + "   |   " + item.getTitle()
                                + "   |   Copies: "
                                + item.getCopiesAvailable()
                );
            }
        }
    }

    private static String getUsage(RegularUser user) {
        return user.getBorrowedCount() + " of "
                + user.getMaxBorrowLimit() + " used";
    }

    private static void showMessage(
            Label message, String text, boolean success
    ) {
        message.setText(text);
        String color = success ? "-app-success-text" : "-app-error-text";
        message.setStyle(
                "-fx-font-size: 12px; -fx-font-weight: bold; "
                        + "-fx-text-fill: " + color + ";"
        );
    }

    private static void openDashboard(
            Stage stage, RegularUser user
    ) {
        Scene scene = new Scene(
                RegularUserDashboardController.getDashboardPane(stage, user),
                stage.getScene().getWidth(),
                stage.getScene().getHeight()
        );
        UIStyleHelper.switchScene(stage, scene);
    }
}
