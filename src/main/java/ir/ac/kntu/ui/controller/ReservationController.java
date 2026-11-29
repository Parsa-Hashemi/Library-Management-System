package ir.ac.kntu.ui.controller;

import ir.ac.kntu.exception.AlreadyBorrowedException;
import ir.ac.kntu.exception.DataNotFoundException;
import ir.ac.kntu.exception.DuplicateDataException;
import ir.ac.kntu.model.items.Item;
import ir.ac.kntu.model.reservation.Reservation;
import ir.ac.kntu.model.users.regular.RegularUser;
import ir.ac.kntu.repository.ItemRepository;
import ir.ac.kntu.repository.ReservationRepository;
import ir.ac.kntu.service.items.ItemService;
import ir.ac.kntu.service.system.DayContainer;
import ir.ac.kntu.service.system.SystemSettings;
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

public final class ReservationController {
    private static final String SUCCESS_COLOR = "-app-success-text";
    private static final String ERROR_COLOR = "-app-error-text";
    private static final String SEPARATOR = "  |  ";

    private final Stage stage;
    private final RegularUser user;
    private final ListView<String> itemList = new ListView<>();
    private final ListView<String> reservationList = new ListView<>();
    private final Label reservationCount = new Label();
    private final Label messageLabel = new Label();

    private ArrayList<Item> reservableItems = new ArrayList<>();
    private ArrayList<Reservation> reservations = new ArrayList<>();

    private ReservationController(Stage stage, RegularUser user) {
        this.stage = stage;
        this.user = user;
    }

    public static Parent getPane(Stage stage, RegularUser user) {
        Parent content = new ReservationController(stage, user).buildPane();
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
                createAvailableItemsSection(),
                createReservationsSection(),
                messageLabel,
                createFooter()
        );

        StackPane root = new StackPane(card);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: -app-background;");

        refreshData();
        return root;
    }

    private VBox createHeader() {
        Label title = new Label("Manage Reservations");
        title.setStyle(
                "-fx-font-size: 24px; -fx-font-weight: bold; "
                        + "-fx-text-fill: -app-heading-text;"
        );

        int limit = SystemSettings.getInstance()
                .getMaxConcurrentReservations();
        Label subtitle = new Label(
                "Select or double-click an item to reserve it. "
                        + "Your limit is " + limit + " reservations."
        );
        subtitle.setStyle("-fx-font-size: 13px; -fx-text-fill: -app-muted-text;");
        subtitle.setWrapText(true);

        return new VBox(4, title, subtitle);
    }

    private VBox createAvailableItemsSection() {
        Label title = createSectionTitle("Items available for reservation");

        configureList(
                itemList,
                "No items can be reserved right now.",
                150
        );

        Button reserveButton = createButton(
                "Reserve Selected Item", "-app-primary-green"
        );
        reserveButton.setOnAction(event -> reserveSelectedItem());
        itemList.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2
                    && itemList.getSelectionModel()
                    .getSelectedItem() != null) {
                reserveSelectedItem();
            }
        });

        HBox actionRow = new HBox(reserveButton);
        actionRow.setAlignment(Pos.CENTER_RIGHT);

        return new VBox(8, title, itemList, actionRow);
    }

    private VBox createReservationsSection() {
        Label title = createSectionTitle("Your reservations");
        reservationCount.setStyle(
                "-fx-font-size: 12px; -fx-text-fill: -app-muted-text;"
        );

        HBox heading = new HBox(10, title, reservationCount);
        heading.setAlignment(Pos.CENTER_LEFT);

        configureList(
                reservationList,
                "You do not have any active reservations.",
                170
        );

        Button cancelButton = createButton(
                "Cancel Selected Reservation", "-app-primary-red"
        );
        cancelButton.setOnAction(event -> cancelSelectedReservation());

        HBox actionRow = new HBox(cancelButton);
        actionRow.setAlignment(Pos.CENTER_RIGHT);

        return new VBox(8, heading, reservationList, actionRow);
    }

    private HBox createFooter() {
        Button backButton = createButton("\u2190 Back to Dashboard", "-app-neutral-button");
        backButton.setOnAction(event -> goBack());
        return new HBox(backButton);
    }

    private Label createSectionTitle(String text) {
        Label label = new Label(text);
        label.setStyle(
                "-fx-font-size: 15px; -fx-font-weight: bold; "
                        + "-fx-text-fill: -app-text-secondary;"
        );
        return label;
    }

    private void configureList(
            ListView<String> list, String emptyMessage, double height
    ) {
        Label placeholder = new Label(emptyMessage);
        placeholder.setStyle("-fx-text-fill: -app-subtle-text;");
        placeholder.setWrapText(true);

        list.setPrefHeight(height);
        list.setPlaceholder(placeholder);
        list.setStyle("""
                    -fx-background-radius: 12;
                    -fx-border-radius: 12;
                    -fx-border-color: -app-border;
                    -fx-background-color: -app-surface-alt;
                    -fx-padding: 6;
                """);
        VBox.setVgrow(list, Priority.ALWAYS);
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

    private void refreshData() {
        refreshAvailableItems();
        refreshReservations();
    }

    private void refreshAvailableItems() {
        reservableItems.clear();
        itemList.getItems().clear();

        for (Item item : ItemRepository.getInstance().getAllItems()) {
            boolean canReserve = ReservationRepository.getInstance()
                    .canUserReserve(item.getId(), user.getId());
            if (canReserve) {
                reservableItems.add(item);
                itemList.getItems().add(
                        item.getTitle() + SEPARATOR + item.getItemType()
                                + SEPARATOR + "ID: " + item.getId()
                );
            }
        }
    }

    private void refreshReservations() {
        reservations = ReservationRepository.getInstance()
                .getReservationsByUserId(user.getId());
        reservationList.getItems().clear();

        for (Reservation reservation : reservations) {
            Item item = ItemService.findItemById(reservation.getItemId());
            String title = item == null
                    ? "Unknown item"
                    : item.getTitle();
            String status = item == null
                    ? "Item not found"
                    : reservation.getStatus();
            reservationList.getItems().add(
                    title + SEPARATOR + reservation.getReservationDate()
                            + SEPARATOR + status
            );
        }

        reservationCount.setText(reservations.size() + " reservations");
    }

    private void reserveSelectedItem() {
        int selectedIndex = itemList.getSelectionModel()
                .getSelectedIndex();
        if (selectedIndex < 0) {
            showMessage("Please select an item first.", false);
            return;
        }

        try {
            Item selectedItem = reservableItems.get(selectedIndex);
            checkBorrowedItem(selectedItem);

            Reservation reservation = new Reservation(
                    selectedItem.getId(),
                    user.getId(),
                    DayContainer.getCurrentDate(),
                    true,
                    null
            );
            ReservationRepository.getInstance()
                    .addReservation(reservation);

            refreshData();
            showMessage("Reservation created successfully.", true);
        } catch (AlreadyBorrowedException exception) {
            showMessage(exception.getMessage(), false);
        } catch (DuplicateDataException exception) {
            showMessage(
                    "This item is already reserved or your limit is reached.",
                    false
            );
        }
    }

    private void checkBorrowedItem(Item item) {
        if (user.getBorrowedItems().containsKey(item.getId())) {
            throw new AlreadyBorrowedException(
                    "You already have this item on loan."
            );
        }
    }

    private void cancelSelectedReservation() {
        int selectedIndex = reservationList.getSelectionModel()
                .getSelectedIndex();
        if (selectedIndex < 0) {
            showMessage("Please select a reservation first.", false);
            return;
        }

        try {
            Reservation selectedReservation =
                    reservations.get(selectedIndex);
            ReservationRepository.getInstance()
                    .removeReservation(selectedReservation);
            refreshData();
            showMessage("Reservation cancelled successfully.", true);
        } catch (DataNotFoundException exception) {
            showMessage(exception.getMessage(), false);
        }
    }

    private void showMessage(String message, boolean success) {
        String color = success ? SUCCESS_COLOR : ERROR_COLOR;
        messageLabel.setText(message);
        messageLabel.setStyle(
                "-fx-font-size: 12px; -fx-font-weight: bold; "
                        + "-fx-text-fill: " + color + ";"
        );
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
