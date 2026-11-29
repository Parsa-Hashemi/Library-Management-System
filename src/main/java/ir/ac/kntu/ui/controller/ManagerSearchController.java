package ir.ac.kntu.ui.controller;

import ir.ac.kntu.model.users.User;
import ir.ac.kntu.model.users.staff.Manager;
import ir.ac.kntu.service.system.UserService;
import ir.ac.kntu.ui.utils.UIStyleHelper;
import ir.ac.kntu.ui.utils.Validator;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

/**
 * Lets a manager search for users with the existing UserService.
 */
public final class ManagerSearchController {
    private static final String ANY_ROLE = "Any role";
    private static final String ANY_STATUS = "Any status";
    private static final String ACTIVE = "Active";
    private static final String INACTIVE = "Inactive";
    private static final String RESULT_SEPARATOR = "  |  ";
    private static final String ERROR_STYLE =
            "-fx-font-size: 12px; -fx-text-fill: -app-error-text;";
    private static final String INFO_STYLE =
            "-fx-font-size: 12px; -fx-text-fill: -app-muted-text;";
    private static final String SUCCESS_STYLE =
            "-fx-font-size: 12px; -fx-text-fill: -app-success-text;";

    private final Stage stage;
    private final Manager manager;
    private final TextField firstNameField =
            UIStyleHelper.createField("e.g. Parsa");
    private final TextField lastNameField =
            UIStyleHelper.createField("e.g. Hashemi");
    private final TextField idField =
            UIStyleHelper.createField("e.g. STU-123456");
    private final ComboBox<String> roleBox = new ComboBox<>();
    private final ComboBox<String> statusBox = new ComboBox<>();
    private final ListView<String> resultList = new ListView<>();
    private final Label resultLabel = new Label("Results");
    private final Label messageLabel = new Label(
            "Active users are shown by default."
    );
    private final Label detailsLabel = new Label(
            "Select a result to view user details."
    );
    private final Label permissionLabel = new Label();
    private final Button editButton = createActionButton(
            "Edit User", "-app-primary-blue"
    );
    private final Button statusButton = createActionButton(
            "Change Status", "-app-primary-orange"
    );
    private final List<User> results = new ArrayList<>();

    private ManagerSearchController(Stage stage, Manager manager) {
        this.stage = stage;
        this.manager = manager;
    }

    public static Parent getPane(Stage stage, Manager manager) {
        return new ManagerSearchController(stage, manager).buildPane();
    }

    private Parent buildPane() {
        StackPane root = createBackground();
        VBox card = createCard();

        configureChoiceBoxes();
        configureResultList();
        configureActionButtons();
        card.getChildren().addAll(
                createTitle(),
                createSubtitle(),
                createFilterForm(),
                messageLabel,
                resultLabel,
                resultList,
                createDetailsBox(),
                createBackButton()
        );

        root.getChildren().add(card);
        return root;
    }

    private VBox createFilterForm() {
        HBox namesRow = new HBox(
                12,
                createFieldBox("First name", firstNameField),
                createFieldBox("Last name", lastNameField)
        );
        HBox secondRow = new HBox(
                12,
                createFieldBox("User ID", idField),
                createFieldBox("Role", roleBox),
                createFieldBox("Status", statusBox)
        );
        Button searchButton = createSearchButton();

        firstNameField.setOnAction(event -> searchButton.fire());
        lastNameField.setOnAction(event -> searchButton.fire());
        idField.setOnAction(event -> searchButton.fire());

        VBox form = new VBox(10, namesRow, secondRow, searchButton);
        searchButton.setMaxWidth(Double.MAX_VALUE);
        return form;
    }

    private static VBox createFieldBox(String text, Control field) {
        field.setMaxWidth(Double.MAX_VALUE);
        VBox box = UIStyleHelper.createLabeledBox(text, field);
        HBox.setHgrow(box, Priority.ALWAYS);
        box.setMaxWidth(Double.MAX_VALUE);
        return box;
    }

    private void configureChoiceBoxes() {
        roleBox.setItems(FXCollections.observableArrayList(
                ANY_ROLE, "Student", "Faculty", "Guest",
                "Manager", "Supporter", "Seller"
        ));
        roleBox.setValue(ANY_ROLE);
        styleChoiceBox(roleBox);

        statusBox.setItems(FXCollections.observableArrayList(
                ANY_STATUS, ACTIVE, INACTIVE
        ));
        statusBox.setValue(ACTIVE);
        styleChoiceBox(statusBox);
    }

    private static void styleChoiceBox(ComboBox<String> box) {
        box.setPrefHeight(40);
        box.setStyle(
                "-fx-background-color: -app-surface;"
                        + "-fx-border-color: -app-border;"
                        + "-fx-border-radius: 10;"
                        + "-fx-background-radius: 10;"
                        + "-fx-font-size: 13px;"
        );
    }

    private Button createSearchButton() {
        Button button = new Button("Search Users");
        button.setPrefHeight(42);
        button.setStyle("""
                    -fx-background-color: -app-primary-green;
                    -fx-text-fill: white;
                    -fx-font-size: 14px;
                    -fx-font-weight: bold;
                    -fx-background-radius: 10;
                    -fx-cursor: hand;
                """);
        button.setOnAction(event -> search());
        return button;
    }

    private void search() {
        if (!hasValidFilters()) {
            return;
        }

        String role = ANY_ROLE.equals(roleBox.getValue())
                ? null : roleBox.getValue();
        List<User> foundUsers = UserService.findUsers(
                valueOf(firstNameField),
                valueOf(lastNameField),
                valueOf(idField),
                role
        );
        foundUsers = filterByStatus(foundUsers);

        results.clear();
        results.addAll(foundUsers);
        resultList.getItems().setAll(formatUsers(foundUsers));
        resultLabel.setText("Results (" + foundUsers.size() + ")");
        detailsLabel.setText("Select a result to view user details.");
        messageLabel.setStyle(INFO_STYLE);
        messageLabel.setText(foundUsers.isEmpty()
                ? "No users matched these filters."
                : "Click a user below to view their details.");
    }

    private boolean hasValidFilters() {
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String id = idField.getText().trim();

        if (!firstName.isEmpty() && !Validator.isValidName(firstName)) {
            showError("First name can only contain letters and spaces.");
            return false;
        }
        if (!lastName.isEmpty() && !Validator.isValidName(lastName)) {
            showError("Last name can only contain letters and spaces.");
            return false;
        }
        if (!id.isEmpty() && !isValidUserId(id)) {
            showError("Enter a valid member, manager or supporter ID.");
            return false;
        }
        return true;
    }

    private static boolean isValidUserId(String id) {
        return Validator.isValidMemberId(id)
                || Validator.isValidManagerId(id)
                || Validator.isValidSupporterId(id);
    }

    private void showError(String message) {
        messageLabel.setStyle(ERROR_STYLE);
        messageLabel.setText(message);
    }

    private static String valueOf(TextField field) {
        String value = field.getText().trim();
        return value.isEmpty() ? null : value;
    }

    private static List<String> formatUsers(List<User> users) {
        List<String> rows = new ArrayList<>();
        for (User user : users) {
            rows.add(user.getFirstName() + " " + user.getLastName()
                    + RESULT_SEPARATOR + user.getId()
                    + RESULT_SEPARATOR + user.getUserRole()
                    + RESULT_SEPARATOR
                    + (user.isActive() ? ACTIVE : INACTIVE));
        }
        return rows;
    }

    private List<User> filterByStatus(List<User> users) {
        if (ANY_STATUS.equals(statusBox.getValue())) {
            return users;
        }

        boolean showActive = ACTIVE.equals(statusBox.getValue());
        List<User> filteredUsers = new ArrayList<>();
        for (User user : users) {
            if (user.isActive() == showActive) {
                filteredUsers.add(user);
            }
        }
        return filteredUsers;
    }

    private void configureResultList() {
        resultList.setPrefHeight(145);
        resultList.setPlaceholder(
                new Label("No results yet. Start searching...")
        );
        resultList.setStyle("""
                    -fx-background-radius: 12;
                    -fx-border-radius: 12;
                    -fx-border-color: -app-border;
                    -fx-background-color: -app-surface-alt;
                    -fx-padding: 6;
                """);
        resultList.getSelectionModel().selectedIndexProperty()
                .addListener((observable, oldIndex, newIndex) ->
                        showUserDetails(newIndex.intValue()));
    }

    private void showUserDetails(int index) {
        if (index < 0 || index >= results.size()) {
            return;
        }
        User user = results.get(index);
        detailsLabel.setText(
                "Name: " + user.getFirstName() + " " + user.getLastName()
                        + "     ID: " + user.getId()
                        + "     Role: " + user.getUserRole()
                        + "     Status: "
                        + (user.isActive() ? ACTIVE : INACTIVE)
        );
        updateActionButtons(user);
    }

    private void configureActionButtons() {
        editButton.setDisable(true);
        statusButton.setDisable(true);
        permissionLabel.setStyle(INFO_STYLE);
        permissionLabel.setText("Select a user to manage.");
        editButton.setOnAction(event -> editSelectedUser());
        statusButton.setOnAction(event -> toggleSelectedUser());
    }

    private void updateActionButtons(User user) {
        boolean canManage = canManage(user);
        editButton.setDisable(!canManage);
        statusButton.setDisable(!canManage);
        statusButton.setText(user.isActive() ? "Deactivate" : "Activate");

        permissionLabel.setStyle(canManage ? INFO_STYLE : ERROR_STYLE);
        permissionLabel.setText(canManage
                ? "You can edit this user."
                : "You cannot edit yourself, a parent, or a higher manager.");
    }

    private boolean canManage(User user) {
        if (user instanceof Manager targetManager) {
            return isManagerUnderLoggedIn(targetManager);
        }
        return true;
    }

    private boolean isManagerUnderLoggedIn(Manager targetManager) {
        Manager parent = targetManager.getParent();
        if (parent == null) {
            return false;
        }
        if (parent.getId().equals(manager.getId())) {
            return true;
        }
        return isManagerUnderLoggedIn(parent);
    }

    private void editSelectedUser() {
        User user = getSelectedUser();
        if (user == null || !canManage(user)) {
            return;
        }
        if (ManagerUserEditDialog.show(stage, user)) {
            search();
            showSuccess("User information was updated.");
        }
    }

    private void toggleSelectedUser() {
        User user = getSelectedUser();
        if (user == null || !canManage(user)) {
            return;
        }
        UserService.toggleUserStatus(user);
        search();
        showSuccess("User status was changed successfully.");
    }

    private User getSelectedUser() {
        int index = resultList.getSelectionModel().getSelectedIndex();
        if (index < 0 || index >= results.size()) {
            return null;
        }
        return results.get(index);
    }

    private void showSuccess(String message) {
        messageLabel.setStyle(SUCCESS_STYLE);
        messageLabel.setText(message);
    }

    private VBox createDetailsBox() {
        Label title = new Label("Selected user");
        title.setStyle(
                "-fx-font-size: 13px; -fx-font-weight: bold; "
                        + "-fx-text-fill: -app-text-secondary;"
        );
        detailsLabel.setWrapText(true);
        detailsLabel.setStyle(
                "-fx-font-size: 13px; -fx-text-fill: -app-secondary-text-alt;"
        );
        HBox actions = new HBox(8, editButton, statusButton);
        actions.setAlignment(Pos.CENTER_RIGHT);
        HBox detailsRow = new HBox(12, detailsLabel, actions);
        detailsRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(detailsLabel, Priority.ALWAYS);

        VBox box = new VBox(5, title, detailsRow, permissionLabel);
        box.setPadding(new Insets(10, 12, 10, 12));
        box.setStyle("""
                    -fx-background-color: -app-info-surface;
                    -fx-background-radius: 10;
                    -fx-border-color: -app-info-border;
                    -fx-border-radius: 10;
                """);
        return box;
    }

    private static Button createActionButton(String text, String color) {
        Button button = new Button(text);
        button.setStyle(
                "-fx-background-color: " + color + ";"
                        + "-fx-text-fill: white;"
                        + "-fx-font-size: 12px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-background-radius: 8;"
                        + "-fx-cursor: hand;"
                        + "-fx-padding: 8 12 8 12;"
        );
        return button;
    }

    private Button createBackButton() {
        Button button = new Button("\u2190 Back to Manager Dashboard");
        button.setStyle("""
                    -fx-background-color: -app-secondary-button;
                    -fx-text-fill: -app-text;
                    -fx-font-size: 13px;
                    -fx-font-weight: bold;
                    -fx-background-radius: 10;
                    -fx-cursor: hand;
                    -fx-padding: 10 18 10 18;
                """);
        button.setOnAction(event -> goBack());
        return button;
    }

    private void goBack() {
        Scene scene = new Scene(
                ManagerDashboardController.getPane(stage, manager),
                stage.getScene().getWidth(),
                stage.getScene().getHeight()
        );
        UIStyleHelper.switchScene(stage, scene);
    }

    private static Label createTitle() {
        Label title = new Label("Search Library Users");
        title.setStyle(
                "-fx-font-size: 24px; -fx-font-weight: bold; "
                        + "-fx-text-fill: -app-heading-text;"
        );
        return title;
    }

    private static Label createSubtitle() {
        Label subtitle = new Label(
                "Use one or more filters, then select a user from the results"
        );
        subtitle.setStyle(
                "-fx-font-size: 13px; -fx-text-fill: -app-muted-text;"
        );
        return subtitle;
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
        card.setPadding(new Insets(22));
        card.setStyle("""
                    -fx-background-color: -app-surface;
                    -fx-background-radius: 18;
                    -fx-effect: dropshadow(
                        gaussian, rgba(0,0,0,0.12), 18, 0.2, 0, 4
                    );
                """);
        return card;
    }
}
