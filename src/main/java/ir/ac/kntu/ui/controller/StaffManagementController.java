package ir.ac.kntu.ui.controller;

import ir.ac.kntu.model.message.Department;
import ir.ac.kntu.model.users.User;
import ir.ac.kntu.model.users.staff.Manager;
import ir.ac.kntu.model.users.staff.Supporter;
import ir.ac.kntu.repository.UserRepository;
import ir.ac.kntu.ui.utils.UIStyleHelper;
import ir.ac.kntu.ui.utils.Validator;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

/**
 * The manager screen for creating and managing staff members.
 *
 * <p>The controller intentionally keeps every action in one class so the
 * screen flow is easy to follow during a presentation.</p>
 */
public final class StaffManagementController {
    private static final String BLUE = "-app-primary-blue";
    private static final String GREEN = "-app-primary-green";
    private static final String RED = "-app-primary-red";
    private static final String GRAY = "-app-neutral-button";
    private static final String WHITE = "white";
    private static final String SUCCESS_TEXT = "-app-success-text";
    private static final String ERROR_TEXT = "-app-error-text";
    private static final int STAFF_PER_PAGE = 6;

    private final Stage stage;
    private final Manager manager;
    private final TextField searchField = new TextField();
    private final ListView<String> staffList = new ListView<>();
    private final Label countLabel = new Label();
    private final Label pageLabel = new Label();
    private final Label messageLabel = new Label();
    private final ArrayList<User> visibleStaff = new ArrayList<>();
    private Button previousPageButton;
    private Button nextPageButton;
    private int currentPage;

    private StaffManagementController(Stage stage, Manager manager) {
        this.stage = stage;
        this.manager = manager;
    }

    public static Parent getPane(Stage stage, Manager manager) {
        return new StaffManagementController(stage, manager).buildPane();
    }

    private Parent buildPane() {
        StackPane root = new StackPane();
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));
        root.setStyle("-fx-background-color: -app-background;");

        VBox card = new VBox(16);
        card.setMaxWidth(820);
        card.setPadding(new Insets(25));
        card.setStyle("""
                    -fx-background-color: -app-surface;
                    -fx-background-radius: 18;
                    -fx-effect: dropshadow(
                        gaussian, rgba(0,0,0,0.12), 18, 0.2, 0, 4
                    );
                """);

        Label title = new Label("Manage Staff");
        title.setStyle(
                "-fx-font-size: 24px; -fx-font-weight: bold; "
                        + "-fx-text-fill: -app-text;"
        );

        Label subtitle = new Label(
                "Search, add or update managers and supporters"
        );
        subtitle.setStyle("-fx-font-size: 13px; -fx-text-fill: -app-muted-text;");

        HBox searchBar = createSearchBar();
        HBox listHeader = createListHeader();
        configureStaffList();
        configureMessageLabel();

        HBox firstActions = new HBox(
                10,
                createActionButton("Add Supporter", BLUE,
                        () -> showAddSupporterDialog()),
                createActionButton("Add Manager", BLUE,
                        () -> showAddManagerDialog()),
                createActionButton("Edit Departments", GREEN,
                        () -> showDepartmentDialog())
        );

        HBox secondActions = new HBox(
                10,
                createActionButton(
                        "Deactivate", RED, () -> deactivateStaff()
                ),
                createActionButton(
                        "Reactivate", GRAY, () -> reactivateStaff()
                ),
                createActionButton(
                        "\u2190 Back", GRAY, () -> goBack()
                )
        );

        card.getChildren().addAll(
                title,
                subtitle,
                searchBar,
                listHeader,
                staffList,
                createPaginationBar(),
                messageLabel,
                firstActions,
                secondActions
        );
        root.getChildren().add(card);
        refreshList();
        return root;
    }

    private HBox createSearchBar() {
        searchField.setPromptText("Search by name, ID or role...");
        searchField.setPrefHeight(42);
        searchField.setStyle("""
                    -fx-background-radius: 10;
                    -fx-border-radius: 10;
                    -fx-border-color: -app-border;
                    -fx-border-width: 1.2;
                    -fx-font-size: 14px;
                    -fx-padding: 0 12 0 12;
                """);

        Button searchButton = createButton("Search", GREEN);
        searchButton.setPrefWidth(120);
        searchButton.setOnAction(event -> {
            currentPage = 0;
            refreshList();
        });
        searchField.setOnAction(event -> searchButton.fire());

        HBox searchBar = new HBox(10, searchField, searchButton);
        HBox.setHgrow(searchField, Priority.ALWAYS);
        return searchBar;
    }

    private HBox createListHeader() {
        Label listTitle = new Label("Staff members");
        listTitle.setStyle(
                "-fx-font-size: 15px; -fx-font-weight: bold; "
                        + "-fx-text-fill: -app-text;"
        );
        countLabel.setStyle(
                "-fx-font-size: 12px; -fx-text-fill: -app-muted-text;"
        );
        HBox header = new HBox(10, listTitle, countLabel);
        header.setAlignment(Pos.CENTER_LEFT);
        return header;
    }

    private void configureStaffList() {
        staffList.setPrefHeight(220);
        staffList.setPlaceholder(new Label("No staff members found."));
        staffList.setStyle("""
                    -fx-background-radius: 12;
                    -fx-border-radius: 12;
                    -fx-border-color: -app-border;
                    -fx-background-color: -app-surface-alt;
                    -fx-padding: 6;
                """);
    }

    private HBox createPaginationBar() {
        previousPageButton = createButton("\u2190 Previous", GRAY);
        nextPageButton = createButton("Next \u2192", BLUE);
        previousPageButton.setPrefSize(110, 36);
        nextPageButton.setPrefSize(110, 36);

        previousPageButton.setOnAction(event -> changePage(-1));
        nextPageButton.setOnAction(event -> changePage(1));

        pageLabel.setMinWidth(100);
        pageLabel.setAlignment(Pos.CENTER);
        pageLabel.setStyle(
                "-fx-font-size: 13px; -fx-text-fill: -app-text;"
        );

        HBox paginationBar = new HBox(
                12, previousPageButton, pageLabel, nextPageButton
        );
        paginationBar.setAlignment(Pos.CENTER);
        return paginationBar;
    }

    private void configureMessageLabel() {
        messageLabel.setWrapText(true);
        messageLabel.setManaged(false);
        messageLabel.setVisible(false);
    }

    private Button createActionButton(
            String text, String color, Runnable action
    ) {
        Button button = createButton(text, color);
        button.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(button, Priority.ALWAYS);
        button.setOnAction(event -> action.run());
        return button;
    }

    private Button createButton(String text, String color) {
        Button button = new Button(text);
        button.setPrefHeight(42);
        button.setStyle(
                "-fx-background-color: " + color + ";"
                        + "-fx-text-fill: " + WHITE + ";"
                        + "-fx-font-size: 13px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-background-radius: 10;"
                        + "-fx-cursor: hand;"
        );
        return button;
    }

    private void refreshList() {
        visibleStaff.clear();
        String searchText = searchField.getText().trim().toLowerCase();

        for (Supporter supporter
                : UserRepository.getInstance().getValidSupporters()) {
            addIfMatches(supporter, searchText);
        }

        for (Manager otherManager
                : UserRepository.getInstance().getValidManagers()) {
            if (isManagerUnder(manager, otherManager)) {
                addIfMatches(otherManager, searchText);
            }
        }

        showCurrentPage();
    }

    private void changePage(int amount) {
        currentPage += amount;
        showCurrentPage();
    }

    private void showCurrentPage() {
        int pageCount = getPageCount();
        currentPage = Math.max(0, Math.min(currentPage, pageCount - 1));

        int start = currentPage * STAFF_PER_PAGE;
        int end = Math.min(start + STAFF_PER_PAGE, visibleStaff.size());
        ArrayList<String> rows = new ArrayList<>();

        for (int index = start; index < end; index++) {
            rows.add(formatStaff(visibleStaff.get(index)));
        }

        staffList.getItems().setAll(rows);
        countLabel.setText("(" + visibleStaff.size() + ")");
        pageLabel.setText("Page " + (currentPage + 1) + " of " + pageCount);
        previousPageButton.setDisable(currentPage == 0);
        nextPageButton.setDisable(currentPage == pageCount - 1);
    }

    private int getPageCount() {
        return Math.max(
                1,
                (visibleStaff.size() + STAFF_PER_PAGE - 1) / STAFF_PER_PAGE
        );
    }

    private void addIfMatches(User user, String searchText) {
        String searchableText = (
                user.getId() + " "
                        + user.getFirstName() + " "
                        + user.getLastName() + " "
                        + user.getUserRole()
        ).toLowerCase();

        if (searchText.isEmpty() || searchableText.contains(searchText)) {
            visibleStaff.add(user);
        }
    }

    private String formatStaff(User user) {
        String row = user.getId() + "   |   "
                + user.getFirstName() + " " + user.getLastName()
                + "   |   " + user.getUserRole();

        if (user instanceof Supporter supporter) {
            row += "   |   " + supporter.getManagedDepartments();
        }
        return row;
    }

    private void showAddSupporterDialog() {
        showCreateDialog(false);
    }

    private void showAddManagerDialog() {
        showCreateDialog(true);
    }

    private void showCreateDialog(boolean isManager) {
        TextField idField = new TextField();
        TextField firstNameField = new TextField();
        TextField lastNameField = new TextField();
        PasswordField passwordField = new PasswordField();
        VBox departmentsBox = createDepartmentBoxes(new HashSet<>());

        GridPane form = createStaffForm(
                isManager,
                idField,
                firstNameField,
                lastNameField,
                passwordField,
                departmentsBox
        );

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(isManager ? "Add Manager" : "Add Supporter");
        dialog.setHeaderText("Enter the new staff member's information");
        dialog.getDialogPane().setContent(form);
        dialog.getDialogPane().getButtonTypes().addAll(
                ButtonType.OK, ButtonType.CANCEL
        );
        UIStyleHelper.styleDialog(dialog);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            createStaff(
                    isManager,
                    idField.getText().trim(),
                    firstNameField.getText().trim(),
                    lastNameField.getText().trim(),
                    passwordField.getText(),
                    readDepartments(departmentsBox)
            );
        }
    }

    private GridPane createStaffForm(
            boolean isManager,
            TextField idField,
            TextField firstNameField,
            TextField lastNameField,
            PasswordField passwordField,
            VBox departmentsBox
    ) {
        idField.setPromptText(isManager ? "MGR-0000" : "SUP-0000");
        firstNameField.setPromptText("First name");
        lastNameField.setPromptText("Last name");
        passwordField.setPromptText("Strong password");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(12);
        form.addRow(0, new Label("ID"), idField);
        form.addRow(1, new Label("First name"), firstNameField);
        form.addRow(2, new Label("Last name"), lastNameField);
        form.addRow(3, new Label("Password"), passwordField);
        if (!isManager) {
            form.addRow(4, new Label("Departments"), departmentsBox);
        }
        return form;
    }

    private void createStaff(
            boolean isManager,
            String id,
            String firstName,
            String lastName,
            String password,
            Set<Department> departments
    ) {
        String error = validateStaff(
                isManager, id, firstName, lastName, password, departments
        );
        if (error != null) {
            showError(error);
            return;
        }

        if (isManager) {
            Manager newManager = new Manager(
                    id, firstName, lastName, password, manager, true
            );
            UserRepository.getInstance().addManager(newManager);
        } else {
            Manager.SupporterInfo supporterInfo = new Manager.SupporterInfo(
                    id, firstName, lastName, password, departments
            );
            manager.createAndAddSupporter(supporterInfo);
        }

        showMessage(firstName + " was added successfully.", SUCCESS_TEXT);
        refreshList();
    }

    private String validateStaff(
            boolean isManager,
            String id,
            String firstName,
            String lastName,
            String password,
            Set<Department> departments
    ) {
        boolean validId = isManager
                ? Validator.isValidManagerId(id)
                : Validator.isValidSupporterId(id);

        if (!validId) {
            return isManager
                    ? "Use the manager ID format MGR-0000."
                    : "Use the supporter ID format SUP-0000.";
        }
        if (UserRepository.getInstance().isIdBlacklisted(id)) {
            return "This ID is already used or was used before.";
        }
        if (!Validator.isValidName(firstName)
                || !Validator.isValidName(lastName)) {
            return "Names may only contain letters and spaces.";
        }
        if (!Validator.isValidPassword(password)) {
            return "Password needs 8 characters, uppercase, lowercase, "
                    + "a number and a special character.";
        }
        if (!isManager && departments.isEmpty()) {
            return "Choose at least one department.";
        }
        return null;
    }

    private void showDepartmentDialog() {
        User selected = getSelectedStaff();
        if (!(selected instanceof Supporter supporter)) {
            showError("Select a supporter to edit departments.");
            return;
        }

        VBox departmentBoxes = createDepartmentBoxes(
                supporter.getManagedDepartments()
        );
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Edit Departments");
        dialog.setHeaderText(
                supporter.getFirstName() + " " + supporter.getLastName()
        );
        dialog.getDialogPane().setContent(departmentBoxes);
        dialog.getDialogPane().getButtonTypes().addAll(
                ButtonType.OK, ButtonType.CANCEL
        );
        UIStyleHelper.styleDialog(dialog);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            Set<Department> departments = readDepartments(departmentBoxes);
            if (departments.isEmpty()) {
                showError("Choose at least one department.");
                return;
            }
            manager.assignDepartmentToSupporter(supporter, departments);
            showMessage("Departments were updated.", SUCCESS_TEXT);
            refreshList();
        }
    }

    private VBox createDepartmentBoxes(Set<Department> selectedDepartments) {
        VBox box = new VBox(7);
        for (Department department : Department.values()) {
            CheckBox checkBox = new CheckBox(
                    department.name().replace('_', ' ')
            );
            checkBox.setUserData(department);
            checkBox.setSelected(selectedDepartments.contains(department));
            box.getChildren().add(checkBox);
        }
        return box;
    }

    private Set<Department> readDepartments(VBox box) {
        Set<Department> departments = new HashSet<>();
        for (javafx.scene.Node node : box.getChildren()) {
            CheckBox checkBox = (CheckBox) node;
            if (checkBox.isSelected()) {
                departments.add((Department) checkBox.getUserData());
            }
        }
        return departments;
    }

    private void deactivateStaff() {
        User selected = getSelectedStaff();
        if (selected == null) {
            showError("Select a staff member first.");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Deactivate Staff");
        confirmation.setHeaderText("Deactivate " + selected.getId() + "?");
        confirmation.setContentText(
                "The account can be reactivated later."
        );
        UIStyleHelper.styleDialog(confirmation);

        Optional<ButtonType> result = confirmation.showAndWait();
        if (result.isEmpty() || result.get() != ButtonType.OK) {
            return;
        }

        if (selected instanceof Manager selectedManager) {
            UserRepository.getInstance().removeManager(selectedManager);
        } else {
            UserRepository.getInstance().removeSupporter(
                    (Supporter) selected
            );
        }
        UserRepository.getInstance().addToBlacklist(selected);
        showMessage(selected.getId() + " was deactivated.", ERROR_TEXT);
        refreshList();
    }

    private void reactivateStaff() {
        ArrayList<User> inactiveStaff = new ArrayList<>();
        for (User user : UserRepository.getInstance().getBlacklistedUsers()) {
            if (user instanceof Supporter
                    || user instanceof Manager inactiveManager
                    && isManagerUnder(manager, inactiveManager)) {
                inactiveStaff.add(user);
            }
        }

        if (inactiveStaff.isEmpty()) {
            showError("There are no inactive staff members to reactivate.");
            return;
        }

        ArrayList<String> choices = new ArrayList<>();
        for (User user : inactiveStaff) {
            choices.add(formatStaff(user));
        }

        javafx.scene.control.ChoiceDialog<String> dialog =
                new javafx.scene.control.ChoiceDialog<>(
                        choices.get(0), choices
                );
        dialog.setTitle("Reactivate Staff");
        dialog.setHeaderText("Choose an inactive staff member");
        UIStyleHelper.styleDialog(dialog);

        Optional<String> result = dialog.showAndWait();
        if (result.isPresent()) {
            int selectedIndex = choices.indexOf(result.get());
            User selected = inactiveStaff.get(selectedIndex);
            selected.setActive(true);
            UserRepository.getInstance().removeFromBlacklist(selected);
            showMessage(
                    selected.getId() + " was reactivated.", SUCCESS_TEXT
            );
            refreshList();
        }
    }

    private User getSelectedStaff() {
        int selectedIndex = staffList.getSelectionModel().getSelectedIndex();
        int staffIndex = currentPage * STAFF_PER_PAGE + selectedIndex;
        if (selectedIndex < 0 || staffIndex >= visibleStaff.size()) {
            return null;
        }
        return visibleStaff.get(staffIndex);
    }

    private boolean isManagerUnder(Manager parent, Manager target) {
        Manager currentParent = target.getParent();
        while (currentParent != null) {
            if (currentParent.getId().equals(parent.getId())) {
                return true;
            }
            currentParent = currentParent.getParent();
        }
        return false;
    }

    private void showError(String message) {
        showMessage(message, ERROR_TEXT);
    }

    private void showMessage(String message, String color) {
        messageLabel.setText(message);
        messageLabel.setStyle(
                "-fx-text-fill: " + color + "; -fx-font-weight: bold;"
        );
        messageLabel.setManaged(true);
        messageLabel.setVisible(true);
    }

    private void goBack() {
        Scene scene = new Scene(
                ManagerDashboardController.getPane(stage, manager),
                stage.getScene().getWidth(),
                stage.getScene().getHeight()
        );
        UIStyleHelper.switchScene(stage, scene);
    }
}
