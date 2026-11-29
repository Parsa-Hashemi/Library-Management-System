package ir.ac.kntu.ui.controller;

import ir.ac.kntu.exception.AuthenticationException;
import ir.ac.kntu.exception.InvalidInputException;
import ir.ac.kntu.exception.UserNotFoundException;
import ir.ac.kntu.model.users.staff.Manager;
import ir.ac.kntu.model.users.staff.Supporter;
import ir.ac.kntu.service.system.UserService;
import ir.ac.kntu.ui.utils.UIStyleHelper;
import ir.ac.kntu.ui.utils.Validator;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class StaffLoginController {

    public static Parent getStaffLoginPane(Stage stage) {
        StackPane root = UIStyleHelper.createMainContainer();
        VBox contentBox = (VBox) root.getChildren().get(0);

        Label title = new Label("Staff Portal");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: -app-text;");

        TextField idField = new TextField();
        UIStyleHelper.styleTextField(idField, "Staff ID (SUP-XXXX or MGR-XXXX)");

        PasswordField passField = new PasswordField();
        UIStyleHelper.styleTextField(passField, "Password");

        Button loginBtn = UIStyleHelper.createStyledButton("Login", "-app-primary-green", "white");
        loginBtn.setOnAction(e -> handleLogin(
                stage,
                idField.getText().trim(),
                passField.getText().trim()
        ));

        Button backBtn = UIStyleHelper.createStyledButton("Back to Main Menu", "-app-neutral-button", "white");
        backBtn.setOnAction(e -> UIStyleHelper.switchScene(stage, LoginController.getMainPortalScene(stage)));

        contentBox.getChildren().addAll(title, idField, passField, loginBtn, backBtn);
        return root;
    }

    private static void handleLogin(
            Stage stage, String id, String password
    ) {
        try {
            validateLoginInput(id, password);

            Manager manager = UserService.loginManager(id, password);
            if (manager != null) {
                openDashboard(
                        stage,
                        ManagerDashboardController.getPane(stage, manager)
                );
                return;
            }

            Supporter supporter = UserService.loginSupporterWithId(id, password);
            if (supporter != null) {
                openDashboard(
                        stage,
                        SupporterDashboardController.getPane(stage, supporter)
                );
                return;
            }

            throw new UserNotFoundException("Member not found or incorrect credentials!");

        } catch (InvalidInputException | UserNotFoundException | AuthenticationException ex) {
            showAlert(Alert.AlertType.ERROR, "Login Error", ex.getMessage());
        }
    }

    private static void validateLoginInput(String id, String password) {
        if (id.isBlank() || password.isBlank()) {
            throw new InvalidInputException("Fields cannot be blank!");
        }
        if (!Validator.isValidSupporterId(id)
                && !Validator.isValidManagerId(id)) {
            throw new InvalidInputException(
                    "The Id is not valid. "
                            + "(Expected SUP-XXXX | MGR-XXXX)"
            );
        }
    }

    private static void openDashboard(Stage stage, Parent dashboard) {
        Scene scene = new Scene(
                dashboard,
                stage.getScene().getWidth(),
                stage.getScene().getHeight()
        );
        UIStyleHelper.switchScene(stage, scene);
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
