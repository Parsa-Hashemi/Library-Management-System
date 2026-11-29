package ir.ac.kntu.ui.controller;

import ir.ac.kntu.exception.InvalidInputException;
import ir.ac.kntu.model.items.Item;
import ir.ac.kntu.model.users.staff.Supporter;
import ir.ac.kntu.repository.ItemRepository;
import ir.ac.kntu.ui.utils.UIStyleHelper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.ArrayList;

public final class SupporterItemsController {
    private static final String GREEN = "-app-primary-green";
    private static final String BLUE = "-app-primary-blue";
    private static final String RED = "-app-primary-red";
    private static final String WHITE = "white";

    private final Stage stage;
    private final Supporter supporter;
    private final TextField searchField =
            UIStyleHelper.createField("Search by title or item ID");
    private final ListView<String> resultList = new ListView<>();
    private final TextField titleField =
            UIStyleHelper.createField("Item title");
    private final TextField yearField =
            UIStyleHelper.createField("Publication year");
    private final TextField copiesField =
            UIStyleHelper.createField("Add up to 100 copies");
    private final Label messageLabel = new Label();
    private final ArrayList<Item> shownItems = new ArrayList<>();
    private Item selectedItem;

    private SupporterItemsController(Stage stage, Supporter supporter) {
        this.stage = stage;
        this.supporter = supporter;
    }

    public static Parent getPane(Stage stage, Supporter supporter) {
        return new SupporterItemsController(stage, supporter).buildPane();
    }

    private Parent buildPane() {
        StackPane root = createBackground();
        VBox card = createCard();

        card.getChildren().addAll(
                createTitle(),
                createSubtitle(),
                createSearchBar(),
                createResultsTitle(),
                createResultList(),
                createEditTitle(),
                createEditFields(),
                createActionBar(),
                messageLabel,
                createBackButton()
        );
        root.getChildren().add(card);
        showItems();
        return root;
    }

    private Label createTitle() {
        Label title = new Label("Manage Library Items");
        title.setStyle(
                "-fx-font-size: 24px; -fx-font-weight: bold; "
                        + "-fx-text-fill: -app-heading-text;"
        );
        return title;
    }

    private Label createSubtitle() {
        Label subtitle = new Label(
                "Search for an item, then edit it or deactivate it"
        );
        subtitle.setStyle(
                "-fx-font-size: 13px; -fx-text-fill: -app-muted-text;"
        );
        return subtitle;
    }

    private HBox createSearchBar() {
        Button searchButton = createButton("Search", GREEN);
        searchButton.setPrefWidth(120);
        searchButton.setMinWidth(120);
        searchField.setPrefHeight(42);
        searchButton.setOnAction(event -> showItems());
        searchField.setOnAction(event -> searchButton.fire());

        HBox searchBar = new HBox(10, searchField, searchButton);
        HBox.setHgrow(searchField, Priority.ALWAYS);
        return searchBar;
    }

    private Label createResultsTitle() {
        Label title = new Label("Results");
        title.setStyle(sectionTitleStyle());
        return title;
    }

    private ListView<String> createResultList() {
        resultList.setPrefHeight(210);
        resultList.setPlaceholder(new Label("No matching items found."));
        resultList.setStyle("""
                    -fx-background-radius: 12;
                    -fx-border-radius: 12;
                    -fx-border-color: -app-border;
                    -fx-background-color: -app-surface-alt;
                    -fx-padding: 6;
                """);
        resultList.getSelectionModel().selectedIndexProperty()
                .addListener((value, oldIndex, newIndex) ->
                        selectItem(newIndex.intValue()));
        return resultList;
    }

    private Label createEditTitle() {
        Label title = new Label("Edit selected item");
        title.setStyle(sectionTitleStyle());
        return title;
    }

    private HBox createEditFields() {
        VBox titleBox = UIStyleHelper.createLabeledBox(
                "Title", titleField
        );
        VBox yearBox = UIStyleHelper.createLabeledBox(
                "Publication year", yearField
        );
        VBox copiesBox = UIStyleHelper.createLabeledBox(
                "Copies to add", copiesField
        );
        titleBox.setMaxWidth(Double.MAX_VALUE);
        yearBox.setMaxWidth(Double.MAX_VALUE);
        copiesBox.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(titleBox, Priority.ALWAYS);
        HBox.setHgrow(yearBox, Priority.ALWAYS);
        HBox.setHgrow(copiesBox, Priority.ALWAYS);
        return new HBox(10, titleBox, yearBox, copiesBox);
    }

    private HBox createActionBar() {
        Button saveButton = createButton("Save Changes", GREEN);
        Button activateButton = createButton("Activate", BLUE);
        Button deactivateButton = createButton("Deactivate", RED);
        saveButton.setOnAction(event -> saveChanges());
        activateButton.setOnAction(event -> activateItem());
        deactivateButton.setOnAction(event -> deactivateItem());
        return new HBox(
                10, saveButton, activateButton, deactivateButton
        );
    }

    private Button createButton(String text, String color) {
        Button button = UIStyleHelper.createStyledButton(
                text, color, WHITE
        );
        button.setMinWidth(140);
        button.setMaxWidth(180);
        return button;
    }

    private void showItems() {
        String keyword = searchField.getText().trim().toLowerCase();
        shownItems.clear();

        for (Item item : ItemRepository.getInstance().getAllItems()) {
            boolean titleMatches =
                    item.getTitle().toLowerCase().contains(keyword);
            boolean idMatches =
                    item.getId().toLowerCase().contains(keyword);
            if (titleMatches || idMatches) {
                shownItems.add(item);
            }
        }

        ArrayList<String> rows = new ArrayList<>();
        for (Item item : shownItems) {
            rows.add(formatItem(item));
        }
        resultList.getItems().setAll(rows);
        selectedItem = null;
        clearFields();
    }

    private String formatItem(Item item) {
        String status = item.isActive() ? "Active" : "Inactive";
        return "[" + status + "] " + item.getId()
                + " | " + item.getTitle()
                + " | Year: " + item.getPublicationYear()
                + " | Available: " + item.getCopiesAvailable()
                + " | Total: " + item.getTotalCopies();
    }

    private void selectItem(int index) {
        if (index < 0 || index >= shownItems.size()) {
            return;
        }
        selectedItem = shownItems.get(index);
        titleField.setText(selectedItem.getTitle());
        yearField.setText(String.valueOf(
                selectedItem.getPublicationYear()
        ));
        copiesField.setText("0");
        messageLabel.setText("");
    }

    private void saveChanges() {
        if (selectedItem == null) {
            showMessage("Please select an item first.", false);
            return;
        }

        try {
            String title = AddLibraryItemInput.readRequired(
                    titleField, "Title"
            );
            int year = AddLibraryItemInput.readYear(yearField);
            int copiesToAdd = readCopiesToAdd();

            selectedItem.setTitle(title);
            selectedItem.setPublicationYear(year);
            selectedItem.increaseCopies(copiesToAdd);
            showItems();
            showMessage("Item updated successfully.", true);
        } catch (InvalidInputException exception) {
            showMessage(exception.getMessage(), false);
        }
    }

    private int readCopiesToAdd() {
        try {
            int copiesToAdd = Integer.parseInt(
                    copiesField.getText().trim()
            );
            if (copiesToAdd < 0 || copiesToAdd > 100) {
                throw new NumberFormatException();
            }
            return copiesToAdd;
        } catch (NumberFormatException exception) {
            throw new InvalidInputException(
                    "Copies to add must be a whole number from 0 to 100."
            );
        }
    }

    private void deactivateItem() {
        if (selectedItem == null) {
            showMessage("Please select an item first.", false);
            return;
        }
        if (!selectedItem.isActive()) {
            showMessage("This item is already inactive.", false);
            return;
        }

        selectedItem.setActive(false);
        showItems();
        showMessage("Item deactivated successfully.", true);
    }

    private void activateItem() {
        if (selectedItem == null) {
            showMessage("Please select an item first.", false);
            return;
        }
        if (selectedItem.isActive()) {
            showMessage("This item is already active.", false);
            return;
        }

        selectedItem.setActive(true);
        showItems();
        showMessage("Item activated successfully.", true);
    }

    private void clearFields() {
        titleField.clear();
        yearField.clear();
        copiesField.clear();
    }

    private void showMessage(String text, boolean success) {
        String color = success ? "-app-success-text" : "-app-error-text";
        messageLabel.setText(text);
        messageLabel.setStyle(
                "-fx-font-size: 12px; -fx-font-weight: bold; "
                        + "-fx-text-fill: " + color + ";"
        );
    }

    private Button createBackButton() {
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
        backButton.setOnAction(event -> goBack());
        return backButton;
    }

    private void goBack() {
        Scene scene = new Scene(
                SupporterDashboardController.getPane(stage, supporter),
                stage.getScene().getWidth(),
                stage.getScene().getHeight()
        );
        UIStyleHelper.switchScene(stage, scene);
    }

    private static StackPane createBackground() {
        StackPane root = new StackPane();
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));
        root.setStyle("-fx-background-color: -app-background;");
        return root;
    }

    private static VBox createCard() {
        VBox card = new VBox(12);
        card.setMaxWidth(760);
        card.setPadding(new Insets(25));
        card.setStyle("""
                    -fx-background-color: -app-surface;
                    -fx-background-radius: 18;
                    -fx-effect: dropshadow(
                        gaussian, rgba(0,0,0,0.12), 18, 0.2, 0, 4
                    );
                """);
        return card;
    }

    private static String sectionTitleStyle() {
        return "-fx-font-size: 15px; -fx-font-weight: bold; "
                + "-fx-text-fill: -app-text-secondary;";
    }
}
