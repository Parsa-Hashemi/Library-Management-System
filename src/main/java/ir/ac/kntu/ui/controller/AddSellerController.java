package ir.ac.kntu.ui.controller;

import ir.ac.kntu.model.users.seller.Seller;
import ir.ac.kntu.model.users.staff.Supporter;
import ir.ac.kntu.repository.UserRepository;
import ir.ac.kntu.service.system.UserService;
import ir.ac.kntu.ui.utils.UIStyleHelper;
import ir.ac.kntu.ui.utils.Validator;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public final class AddSellerController {
    private static final String SELLER_PREFIX = "SEL-";
    private final Stage stage;
    private final Supporter supporter;
    private final TextField companyField =
            UIStyleHelper.createField("Enter company name");
    private final TextField usernameField =
            UIStyleHelper.createField("Created automatically");
    private final PasswordField passwordField = new PasswordField();
    private final Label messageLabel = new Label();

    private AddSellerController(Stage stage, Supporter supporter) {
        this.stage = stage;
        this.supporter = supporter;
        configureFields();
    }

    public static Parent getPane(Stage stage, Supporter supporter) {
        return new AddSellerController(stage, supporter).buildPane();
    }

    private Parent buildPane() {
        StackPane root = UIStyleHelper.createMainContainer();
        VBox card = (VBox) root.getChildren().get(0);
        card.setPrefSize(540, 500);
        card.setSpacing(14);

        card.getChildren().addAll(
                createHeader(),
                UIStyleHelper.createLabeledBox(
                        "COMPANY NAME", companyField
                ),
                UIStyleHelper.createLabeledBox(
                        "SELLER USERNAME", usernameField
                ),
                UIStyleHelper.createLabeledBox(
                        "PASSWORD", passwordField
                ),
                messageLabel,
                createActions()
        );
        return root;
    }

    private VBox createHeader() {
        Label title = new Label("Add New Seller");
        title.setStyle(
                "-fx-font-size: 24px; -fx-font-weight: bold; "
                        + "-fx-text-fill: -app-heading-text;"
        );
        Label subtitle = new Label(
                "Register a new seller company in the system."
        );
        subtitle.setStyle(
                "-fx-font-size: 13px; -fx-text-fill: -app-muted-text;"
        );
        return new VBox(4, title, subtitle);
    }

    private HBox createActions() {
        Button backButton = UIStyleHelper.createStyledButton(
                "\u2190 Back", "-app-secondary-button", "-app-text"
        );
        Button addButton = UIStyleHelper.createStyledButton(
                "Add seller", "-app-primary-green", "white"
        );

        backButton.setMinWidth(110);
        backButton.setMaxWidth(110);
        addButton.setMinWidth(0);
        addButton.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(addButton, Priority.ALWAYS);

        backButton.setOnAction(event -> goBack());
        addButton.setOnAction(event -> registerSeller());

        HBox actions = new HBox(10, backButton, addButton);
        actions.setAlignment(Pos.CENTER_LEFT);
        return actions;
    }

    private void configureFields() {
        usernameField.setEditable(false);
        passwordField.setPromptText("Enter seller password");
        passwordField.setPrefHeight(40);
        passwordField.setMaxWidth(Double.MAX_VALUE);
        passwordField.setStyle(companyField.getStyle());

        messageLabel.setWrapText(true);
        hideMessage();

        companyField.textProperty().addListener(
                (observable, oldValue, newValue) ->
                        updateUsername(newValue)
        );
        passwordField.setOnAction(event -> registerSeller());
    }

    private void updateUsername(String companyName) {
        String trimmedName = companyName.trim();
        if (trimmedName.isEmpty()) {
            usernameField.clear();
        } else {
            usernameField.setText(SELLER_PREFIX + trimmedName);
        }
    }

    private void registerSeller() {
        String companyName = companyField.getText().trim();
        String password = passwordField.getText();

        if (companyName.isBlank()) {
            showError("Please enter a company name.");
            return;
        }
        if (UserService.findSellerByName(companyName) != null) {
            showError("This seller company already exists.");
            return;
        }
        if (!Validator.isValidPassword(password)) {
            showError("Password needs 8 characters, uppercase, lowercase, "
                    + "a number and a special character.");
            return;
        }

        String username = SELLER_PREFIX + companyName;
        Seller seller = new Seller(username, password, companyName);
        UserRepository.getInstance().addSeller(seller);

        showSuccess("Seller added successfully. Username: " + username);
        companyField.clear();
        passwordField.clear();
    }

    private void goBack() {
        Scene scene = new Scene(
                SupporterDashboardController.getPane(stage, supporter),
                stage.getScene().getWidth(),
                stage.getScene().getHeight()
        );
        UIStyleHelper.switchScene(stage, scene);
    }

    private void showError(String message) {
        showMessage(message, "-app-error-text");
    }

    private void showSuccess(String message) {
        showMessage(message, "-app-success-text");
    }

    private void showMessage(String message, String color) {
        messageLabel.setText(message);
        messageLabel.setStyle(
                "-fx-font-size: 13px; -fx-text-fill: " + color + ";"
        );
        messageLabel.setManaged(true);
        messageLabel.setVisible(true);
    }

    private void hideMessage() {
        messageLabel.setManaged(false);
        messageLabel.setVisible(false);
    }
}
