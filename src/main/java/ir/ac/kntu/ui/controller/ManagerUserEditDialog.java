package ir.ac.kntu.ui.controller;

import ir.ac.kntu.model.users.User;
import ir.ac.kntu.model.users.regular.RegularUser;
import ir.ac.kntu.model.users.staff.Manager;
import ir.ac.kntu.model.users.staff.Supporter;
import ir.ac.kntu.service.system.UserService;
import ir.ac.kntu.ui.utils.UIStyleHelper;
import ir.ac.kntu.ui.utils.Validator;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

import java.util.Optional;

/**
 * A small form for the user properties a manager is allowed to change.
 */
public final class ManagerUserEditDialog {
    private final User user;
    private final TextField firstNameField = new TextField();
    private final TextField lastNameField = new TextField();
    private final TextField idField = new TextField();
    private final PasswordField passwordField = new PasswordField();
    private final TextField emailField = new TextField();
    private final TextField phoneField = new TextField();

    private ManagerUserEditDialog(User user) {
        this.user = user;
        fillCurrentValues();
    }

    public static boolean show(Stage stage, User user) {
        ManagerUserEditDialog editor = new ManagerUserEditDialog(user);
        return editor.open(stage);
    }

    private boolean open(Stage stage) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.initOwner(stage);
        dialog.setTitle("Edit User");
        dialog.setHeaderText(
                "Edit " + user.getFirstName() + " " + user.getLastName()
        );
        dialog.getDialogPane().getButtonTypes().addAll(
                ButtonType.OK, ButtonType.CANCEL
        );
        dialog.getDialogPane().setContent(createForm());
        UIStyleHelper.styleDialog(dialog);

        Optional<ButtonType> choice = dialog.showAndWait();
        if (choice.isEmpty() || !ButtonType.OK.equals(choice.get())) {
            return false;
        }
        return validateAndSave();
    }

    private GridPane createForm() {
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(10));

        addRow(form, 0, "First name", firstNameField);
        addRow(form, 1, "Last name", lastNameField);
        addRow(form, 2, "User ID", idField);
        addRow(form, 3, "New password", passwordField);
        passwordField.setPromptText("Leave empty to keep current password");

        if (user instanceof RegularUser) {
            addRow(form, 4, "Email", emailField);
            addRow(form, 5, "Phone", phoneField);
        }
        return form;
    }

    private static void addRow(
            GridPane form, int row, String text, TextField field
    ) {
        Label label = new Label(text);
        label.setStyle("-fx-font-weight: bold; -fx-text-fill: -app-text;");
        field.setPrefWidth(260);
        form.addRow(row, label, field);
    }

    private void fillCurrentValues() {
        firstNameField.setText(user.getFirstName());
        lastNameField.setText(user.getLastName());
        idField.setText(user.getId());

        if (user instanceof RegularUser regularUser) {
            emailField.setText(regularUser.getEmail());
            phoneField.setText(regularUser.getPhoneNumber());
        }
    }

    private boolean validateAndSave() {
        String error = findValidationError();
        if (error != null) {
            showError(error);
            return false;
        }

        user.setFirstName(firstNameField.getText().trim());
        user.setLastName(lastNameField.getText().trim());
        savePassword();
        saveContactInformation();
        saveUserId();
        return true;
    }

    private String findValidationError() {
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String newId = idField.getText().trim();
        String password = passwordField.getText();

        if (!Validator.isValidName(firstName)) {
            return "Enter a valid first name.";
        }
        if (!Validator.isValidName(lastName)) {
            return "Enter a valid last name.";
        }
        String idError = findIdError(newId);
        if (idError != null) {
            return idError;
        }
        if (!password.isEmpty() && !Validator.isValidPassword(password)) {
            return "The new password does not match the password rules.";
        }
        return findContactError();
    }

    private String findIdError(String newId) {
        if (newId.isEmpty()) {
            return "User ID cannot be empty.";
        }
        String formatError = findIdFormatError(newId);
        if (formatError != null) {
            return formatError;
        }
        if (!newId.equalsIgnoreCase(user.getId())
                && UserService.existsById(newId)) {
            return "This user ID is already in use.";
        }
        return null;
    }

    private String findIdFormatError(String id) {
        if (user instanceof Manager && !Validator.isValidManagerId(id)) {
            return "Manager ID must use uppercase MGR and four digits, "
                    + "for example MGR-1234.";
        }
        if (user instanceof Supporter && !Validator.isValidSupporterId(id)) {
            return "Supporter ID must use uppercase SUP and four digits, "
                    + "for example SUP-1234.";
        }
        if (user instanceof RegularUser && !Validator.isValidMemberId(id)) {
            return "Regular user ID must use uppercase STU, FAC or GST "
                    + "and six digits, for example STU-123456.";
        }
        return null;
    }

    private String findContactError() {
        if (!(user instanceof RegularUser regularUser)) {
            return null;
        }
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();

        if (!Validator.isValidEmail(email)) {
            return "Enter a valid email address.";
        }
        if (UserService.isEmailUsedByAnotherUser(email, regularUser)) {
            return "This email address is already used by another user.";
        }
        if (!Validator.isValidPhone(phone)) {
            return "Enter a valid phone number.";
        }
        if (UserService.isPhoneUsedByAnotherUser(phone, regularUser)) {
            return "This phone number is already used by another user.";
        }
        return null;
    }

    private void savePassword() {
        String password = passwordField.getText();
        if (!password.isEmpty()) {
            user.setPassword(password);
        }
    }

    private void saveContactInformation() {
        if (user instanceof RegularUser regularUser) {
            regularUser.setEmail(emailField.getText().trim());
            regularUser.setPhoneNumber(phoneField.getText().trim());
        }
    }

    private void saveUserId() {
        String newId = idField.getText().trim();
        if (user instanceof RegularUser regularUser) {
            UserService.changeRegularUserId(regularUser, newId);
        } else {
            user.setId(newId);
        }
    }

    private static void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Cannot Save User");
        alert.setHeaderText("Please check the entered information");
        alert.setContentText(message);
        UIStyleHelper.styleDialog(alert);
        alert.showAndWait();
    }
}
