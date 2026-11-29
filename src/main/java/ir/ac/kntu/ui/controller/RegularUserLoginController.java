package ir.ac.kntu.ui.controller;

import ir.ac.kntu.exception.AuthenticationException;
import ir.ac.kntu.exception.InvalidInputException;
import ir.ac.kntu.model.users.regular.RegularUser;
import ir.ac.kntu.service.system.UserService;
import ir.ac.kntu.ui.utils.UIStyleHelper;
import ir.ac.kntu.ui.utils.Validator;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class RegularUserLoginController {

    public static Parent getLoginPane(Stage stage) {
        StackPane root = UIStyleHelper.createMainContainer();
        VBox contentBox = (VBox) root.getChildren().get(0);

        Label title = new Label("Regular User Portal");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: -app-text;");

        TextField idField = new TextField();
        UIStyleHelper.styleTextField(idField, "Email or Phone Number");

        PasswordField passwordField = new PasswordField();
        UIStyleHelper.styleTextField(passwordField, "Password");

        Button loginBtn = UIStyleHelper.createStyledButton("Login", "-app-primary-blue", "white");
        loginBtn.setOnAction(e -> handleLogin(idField.getText().trim(), passwordField.getText().trim(), stage));

        Button registerBtn = UIStyleHelper.createStyledButton("Register New Account", "-app-primary-green", "white");
        registerBtn.setOnAction(e -> {
            Scene scene = new Scene(
                    RegularUserRegisterController.getRegisterPane(stage),
                    stage.getScene().getWidth(),
                    stage.getScene().getHeight()
            );
            UIStyleHelper.switchScene(stage, scene);
        });

        Button backBtn = UIStyleHelper.createStyledButton("Back to Main Menu", "-app-neutral-button", "white");
        backBtn.setOnAction(e -> UIStyleHelper.switchScene(stage, LoginController.getMainPortalScene(stage)));

        contentBox.getChildren().addAll(title, idField, passwordField, loginBtn, registerBtn, backBtn);
        return root;
    }

    private static void handleLogin(String idInput, String password, Stage stage) {
        try {
            if (idInput.isBlank() || password.isBlank()) {
                throw new InvalidInputException("Fields cannot be blank!");
            }

            RegularUser user = null;
            if (Validator.isValidEmail(idInput)) {
                Object obj = UserService.loginRegularUserWithEmail(idInput, password);
                if (obj != null) {
                    user = (RegularUser) obj;
                }
            } else if (Validator.isValidPhone(idInput)) {
                Object obj = UserService.loginRegularUserWithPhone(idInput, password);
                if (obj != null) {
                    user = (RegularUser) obj;
                }
            } else {
                throw new InvalidInputException("Invalid Email or Phone format!");
            }

            if (user == null) {
                throw new AuthenticationException("Member not found or incorrect credentials!");
            }

            Scene dashboardScene = new Scene(
                    RegularUserDashboardController.getDashboardPane(stage, user),
                    Math.max(stage.getScene().getWidth(), 760),
                    Math.max(stage.getScene().getHeight(), 820)
            );
            UIStyleHelper.switchScene(stage, dashboardScene);

        } catch (InvalidInputException | AuthenticationException ex) {
            showAlert(Alert.AlertType.ERROR, "Login Error", ex.getMessage());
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
