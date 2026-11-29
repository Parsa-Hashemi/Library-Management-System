package ir.ac.kntu.ui.controller;

import ir.ac.kntu.exception.InvalidInputException;
import ir.ac.kntu.model.users.regular.RegularUser;
import ir.ac.kntu.repository.UserRepository;
import ir.ac.kntu.service.system.UserService;
import ir.ac.kntu.service.auth.UserRegistrationData;
import ir.ac.kntu.ui.utils.UIStyleHelper;
import ir.ac.kntu.ui.utils.Validator;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class RegularUserRegisterController {

    public static Parent getRegisterPane(Stage stage) {
        StackPane root = UIStyleHelper.createMainContainer();

        root.setFocusTraversable(true);
        root.setOnMouseClicked(e -> root.requestFocus());

        VBox contentBox = (VBox) root.getChildren().get(0);

        Label title = new Label("Regular User Sign Up");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: -app-text;");

        TextField firstNameField = new TextField();
        UIStyleHelper.styleTextField(firstNameField, "First Name");

        TextField lastNameField = new TextField();
        UIStyleHelper.styleTextField(lastNameField, "Last Name");

        TextField emailField = new TextField();
        UIStyleHelper.styleTextField(emailField, "Email");

        TextField phoneField = new TextField();
        UIStyleHelper.styleTextField(phoneField, "Phone Number");

        PasswordField passwordField = new PasswordField();
        UIStyleHelper.styleTextField(passwordField, "Password");

        ComboBox<String> accountTypeCombo = new ComboBox<>();
        accountTypeCombo.getItems().addAll(
                "1. Student",
                "2. Faculty",
                "3. Guest"
        );

        accountTypeCombo.setPromptText("Account Type");
        accountTypeCombo.setMaxWidth(280);

        // Modern Combo Box
        String baseStyle =
                "-fx-background-color: -app-surface; " +
                        "-fx-border-radius: 6px; " +
                        "-fx-background-radius: 6px; " +
                        "-fx-font-size: 14px; " +
                        "-fx-padding: 3px; ";

        // First Style of combo box with light black
        accountTypeCombo.setStyle(baseStyle + "-fx-border-color: -app-border;");

        // Border goes Blue when focused and when it is not focused it goes to the simple version
        accountTypeCombo.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) {
                accountTypeCombo.setStyle(
                        baseStyle + "-fx-border-color: -app-primary-blue;"
                );
            } else {
                accountTypeCombo.setStyle(baseStyle + "-fx-border-color: -app-border;");
            }
        });

        accountTypeCombo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setText("Account Type");
                    setStyle("-fx-text-fill: -app-muted-text; -fx-background-color: transparent;");
                } else {
                    setText(item);
                    setStyle("-fx-text-fill: -app-text; -fx-font-weight: bold; -fx-background-color: transparent;");
                }
            }
        });

        accountTypeCombo.setCellFactory(listView -> new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    setStyle("-fx-text-fill: -app-text;");
                }
            }
        });

        Button registerBtn = UIStyleHelper.createStyledButton("Complete Registration", "-app-primary-green", "white");
        registerBtn.setOnAction(e -> handleSignUp(
                firstNameField.getText().trim(),
                lastNameField.getText().trim(),
                emailField.getText().trim(),
                phoneField.getText().trim(),
                passwordField.getText().trim(),
                accountTypeCombo.getSelectionModel().getSelectedIndex() + 1,
                stage
        ));

        Button backBtn = UIStyleHelper.createStyledButton("Back to Login", "-app-neutral-button", "white");
        backBtn.setOnAction(e -> UIStyleHelper.switchScene(stage, new Scene(
                RegularUserLoginController.getLoginPane(stage),
                stage.getScene().getWidth(),
                stage.getScene().getHeight()
        )));

        contentBox.getChildren().addAll(title, firstNameField, lastNameField, emailField, phoneField, passwordField, accountTypeCombo, registerBtn, backBtn);

        // Not focusing on the first item of the combo box
        javafx.application.Platform.runLater(
                () -> root.requestFocus()
        );

        return root;
    }

    private static void handleSignUp(String fName, String lName, String email, String phone, String password, int choice, Stage stage) {
        try {
            if (choice <= 0) {
                throw new InvalidInputException("Please select an Account Type!");
            }
            if (fName.isBlank() || lName.isBlank() || email.isBlank() || phone.isBlank() || password.isBlank()) {
                throw new InvalidInputException("All fields must be filled!");
            }
            if (!Validator.isValidName(fName)) {
                throw new InvalidInputException("Invalid First Name format!");
            }
            if (!Validator.isValidName(lName)) {
                throw new InvalidInputException("Invalid Last Name format!");
            }
            if (!Validator.isValidEmail(email)) {
                throw new InvalidInputException("Invalid Email format!");
            }
            if (!Validator.isValidPhone(phone)) {
                throw new InvalidInputException("Invalid Phone Number format!");
            }
            if (!Validator.isValidPassword(password)) {
                throw new InvalidInputException("Password is weak!");
            }

            UserRegistrationData data = new UserRegistrationData(0, null, "", fName, lName, password, email, phone, null);
            RegularUser newUser = UserService.signUpRegularUser(data, choice);

            if (newUser == null) {
                throw new InvalidInputException("User with this info already exists!");
            }

            UserRepository.getInstance().addRegularUser(newUser);
            showAlert(Alert.AlertType.INFORMATION, "Success", "Account created successfully!\nYour ID is: " + newUser.getId());

            UIStyleHelper.switchScene(stage, new javafx.scene.Scene(
                    RegularUserLoginController.getLoginPane(stage),
                    stage.getScene().getWidth(),
                    stage.getScene().getHeight()
            ));

        } catch (InvalidInputException ex) {
            showAlert(Alert.AlertType.ERROR, "Registration Error", ex.getMessage());
        }
    }

    private static void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        UIStyleHelper.styleDialog(alert);
        alert.showAndWait();
    }
}
