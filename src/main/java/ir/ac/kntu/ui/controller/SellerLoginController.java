package ir.ac.kntu.ui.controller;

import ir.ac.kntu.exception.AuthenticationException;
import ir.ac.kntu.exception.InvalidInputException;
import ir.ac.kntu.model.users.seller.Seller;
import ir.ac.kntu.service.system.UserService;
import ir.ac.kntu.ui.utils.UIStyleHelper;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public final class SellerLoginController {
    private static final String ORANGE = "-app-primary-orange";
    private static final String WHITE = "white";

    private SellerLoginController() {
    }

    public static Parent getLoginPane(Stage stage) {
        StackPane root = UIStyleHelper.createMainContainer();
        VBox content = (VBox) root.getChildren().get(0);

        Label title = new Label("Seller Portal");
        title.setStyle(
                "-fx-font-size: 22px; -fx-font-weight: bold; "
                        + "-fx-text-fill: -app-heading-text;"
        );

        Label subtitle = new Label(
                "Sign in with the seller ID provided by library staff."
        );
        subtitle.setWrapText(true);
        subtitle.setStyle(
                "-fx-font-size: 13px; -fx-text-fill: -app-muted-text;"
        );

        TextField idField = new TextField();
        UIStyleHelper.styleTextField(idField, "Seller ID (for example SEL-Oracle)");

        PasswordField passwordField = new PasswordField();
        UIStyleHelper.styleTextField(passwordField, "Password");

        Button login = UIStyleHelper.createStyledButton(
                "Login", ORANGE, WHITE
        );
        Button back = UIStyleHelper.createStyledButton(
                "Back to Main Menu", "-app-neutral-button", WHITE
        );

        login.setDefaultButton(true);
        login.setOnAction(event -> handleLogin(
                stage, idField.getText().trim(), passwordField.getText()
        ));
        back.setOnAction(event -> UIStyleHelper.switchScene(
                stage, LoginController.getMainPortalScene(stage)
        ));

        content.getChildren().addAll(
                title, subtitle, idField, passwordField, login, back
        );
        return root;
    }

    private static void handleLogin(
            Stage stage, String id, String password
    ) {
        try {
            if (id.isBlank() || password.isBlank()) {
                throw new InvalidInputException("Fields cannot be blank!");
            }

            Seller seller = UserService.loginSellerWithId(id, password);
            if (seller == null) {
                throw new AuthenticationException(
                        "Seller not found or incorrect credentials!"
                );
            }

            Scene scene = new Scene(
                    SellerDashboardController.getPane(stage, seller),
                    Math.max(stage.getScene().getWidth(), 780),
                    Math.max(stage.getScene().getHeight(), 740)
            );
            UIStyleHelper.switchScene(stage, scene);
        } catch (InvalidInputException | AuthenticationException exception) {
            showError(exception.getMessage());
        }
    }

    private static void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Seller Login");
        alert.setHeaderText(null);
        alert.setContentText(message);
        UIStyleHelper.styleDialog(alert);
        alert.showAndWait();
    }
}
