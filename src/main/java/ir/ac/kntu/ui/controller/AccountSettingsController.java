package ir.ac.kntu.ui.controller;

import ir.ac.kntu.exception.InvalidPhoneNumberException;
import ir.ac.kntu.exception.WeakPasswordException;
import ir.ac.kntu.exception.WrongPasswordException;
import ir.ac.kntu.model.users.regular.RegularUser;
import ir.ac.kntu.repository.UserRepository;
import ir.ac.kntu.ui.utils.UIStyleHelper;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputControl;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public final class AccountSettingsController {
    private static final String SECTION_STYLE = """
            -fx-background-color: -app-surface-alt;
            -fx-background-radius: 12;
            -fx-border-radius: 12;
            -fx-border-color: -app-border;
            -fx-padding: 14;
            """;
    private static final String INPUT_STYLE = """
            -fx-background-radius: 10;
            -fx-border-radius: 10;
            -fx-border-color: -app-border;
            -fx-border-width: 1.2;
            -fx-font-size: 13px;
            -fx-padding: 0 12 0 12;
            """;

    private final Stage stage;
    private final RegularUser regularUser;
    private final Label phoneValueLabel = new Label();
    private final Label messageLabel = new Label();
    private final TextField phoneField = new TextField();
    private final PasswordField currentPasswordField = new PasswordField();
    private final PasswordField newPasswordField = new PasswordField();

    private AccountSettingsController(
            Stage stage, RegularUser regularUser
    ) {
        this.stage = stage;
        this.regularUser = regularUser;
    }

    public static Parent getPane(Stage stage, RegularUser regularUser) {
        Parent content = new AccountSettingsController(
                stage, regularUser
        ).buildPane();
        return RegularUserPageLayout.wrap(stage, regularUser, content);
    }

    private Parent buildPane() {
        StackPane root = UIStyleHelper.createMainContainer();

        VBox card = new VBox(14);
        card.setMaxWidth(700);
        card.setPadding(new Insets(25));
        card.setStyle("""
                -fx-background-color: -app-surface;
                -fx-background-radius: 18;
                -fx-effect: dropshadow(
                    gaussian, rgba(0,0,0,0.12), 18, 0.2, 0, 4
                );
                """);

        configureMessageLabel();
        card.getChildren().addAll(
                createHeader(),
                createProfileSection(),
                createPhoneSection(),
                createPasswordSection(),
                messageLabel,
                createBackButton()
        );

        root.getChildren().add(card);
        return root;
    }

    private VBox createHeader() {
        Label title = new Label("Account Settings");
        title.setStyle(
                "-fx-font-size: 24px; -fx-font-weight: bold; "
                        + "-fx-text-fill: -app-heading-text;"
        );

        Label subtitle = new Label(
                "View your profile and keep your account information updated"
        );
        subtitle.setStyle(
                "-fx-font-size: 13px; -fx-text-fill: -app-muted-text;"
        );
        return new VBox(4, title, subtitle);
    }

    private VBox createProfileSection() {
        Label title = createSectionTitle("Profile information");
        phoneValueLabel.setText(regularUser.getPhoneNumber());

        GridPane grid = new GridPane();
        grid.setHgap(28);
        grid.setVgap(10);
        grid.add(createInfoItem(
                "FULL NAME",
                regularUser.getFirstName() + " " + regularUser.getLastName()
        ), 0, 0);
        grid.add(createInfoItem("MEMBER ID", regularUser.getId()), 1, 0);
        grid.add(createInfoItem("EMAIL", regularUser.getEmail()), 0, 1);
        grid.add(createInfoItem("PHONE NUMBER", phoneValueLabel), 1, 1);
        grid.add(createInfoItem(
                "ACCOUNT TYPE", regularUser.getUserRole()
        ), 0, 2);
        grid.add(createInfoItem(
                "BORROW LIMIT",
                regularUser.getMaxBorrowLimit() + " items"
        ), 1, 2);
        grid.add(createInfoItem(
                "WALLET BALANCE",
                String.format(
                        "%.0f Tomans",
                        regularUser.getWallet().getBalance()
                )
        ), 0, 3);

        VBox section = new VBox(10, title, grid);
        section.setStyle(SECTION_STYLE);
        return section;
    }

    private VBox createPhoneSection() {
        Label title = createSectionTitle("Update phone number");
        styleInput(phoneField, "New phone number");

        Button updateButton = createGreenButton("Update phone");
        updateButton.setOnAction(event -> updatePhone());
        phoneField.setOnAction(event -> updateButton.fire());

        HBox form = new HBox(10, phoneField, updateButton);
        HBox.setHgrow(phoneField, Priority.ALWAYS);

        VBox section = new VBox(9, title, form);
        section.setStyle(SECTION_STYLE);
        return section;
    }

    private VBox createPasswordSection() {
        Label title = createSectionTitle("Change password");
        styleInput(currentPasswordField, "Current password");
        styleInput(newPasswordField, "New password");

        Button changeButton = createGreenButton("Change password");
        changeButton.setOnAction(event -> changePassword());
        newPasswordField.setOnAction(event -> changeButton.fire());

        HBox form = new HBox(
                10,
                currentPasswordField,
                newPasswordField,
                changeButton
        );
        HBox.setHgrow(currentPasswordField, Priority.ALWAYS);
        HBox.setHgrow(newPasswordField, Priority.ALWAYS);

        VBox section = new VBox(9, title, form);
        section.setStyle(SECTION_STYLE);
        return section;
    }

    private VBox createInfoItem(String titleText, String valueText) {
        return createInfoItem(titleText, new Label(valueText));
    }

    private VBox createInfoItem(String titleText, Label valueLabel) {
        Label title = new Label(titleText);
        title.setStyle(
                "-fx-font-size: 10px; -fx-font-weight: bold; "
                        + "-fx-text-fill: -app-subtle-text;"
        );
        valueLabel.setStyle(
                "-fx-font-size: 13px; -fx-font-weight: bold; "
                        + "-fx-text-fill: -app-text-secondary;"
        );

        VBox item = new VBox(2, title, valueLabel);
        item.setPrefWidth(270);
        return item;
    }

    private static Label createSectionTitle(String text) {
        Label label = new Label(text);
        label.setStyle(
                "-fx-font-size: 15px; -fx-font-weight: bold; "
                        + "-fx-text-fill: -app-text-secondary;"
        );
        return label;
    }

    private static void styleInput(
            TextInputControl field, String promptText
    ) {
        field.setPromptText(promptText);
        field.setPrefHeight(40);
        field.setStyle(INPUT_STYLE);
    }

    private static Button createGreenButton(String text) {
        Button button = new Button(text);
        button.setPrefHeight(40);
        button.setMinWidth(135);
        button.setStyle("""
                -fx-background-color: -app-primary-green;
                -fx-text-fill: white;
                -fx-font-size: 13px;
                -fx-font-weight: bold;
                -fx-background-radius: 10;
                -fx-cursor: hand;
                """);
        return button;
    }

    private void configureMessageLabel() {
        messageLabel.setWrapText(true);
        messageLabel.setManaged(false);
        messageLabel.setVisible(false);
    }

    private void updatePhone() {
        String newPhone = phoneField.getText().trim();
        if (isPhoneUsedByAnotherUser(newPhone)) {
            showMessage(
                    "This phone number is already used by another account.",
                    false
            );
            return;
        }

        try {
            regularUser.updatePhoneNumber(newPhone);
            phoneValueLabel.setText(regularUser.getPhoneNumber());
            phoneField.clear();
            showMessage("Phone number updated successfully.", true);
        } catch (InvalidPhoneNumberException exception) {
            showMessage(exception.getMessage(), false);
        }
    }

    private boolean isPhoneUsedByAnotherUser(String phone) {
        for (RegularUser user :
                UserRepository.getInstance().getRegularUsers()) {
            boolean isAnotherUser =
                    !user.getId().equals(regularUser.getId());
            if (isAnotherUser && phone.equals(user.getPhoneNumber())) {
                return true;
            }
        }
        return false;
    }

    private void changePassword() {
        try {
            regularUser.changePassword(
                    currentPasswordField.getText(),
                    newPasswordField.getText()
            );
            currentPasswordField.clear();
            newPasswordField.clear();
            showMessage("Password changed successfully.", true);
        } catch (WrongPasswordException | WeakPasswordException exception) {
            showMessage(exception.getMessage(), false);
        }
    }

    private void showMessage(String message, boolean success) {
        String color = success ? "-app-success-text" : "-app-error-text";
        String background = success ? "-app-success-surface" : "-app-error-surface";
        String border = success ? "-app-success-border" : "-app-error-border";
        messageLabel.setText(message);
        messageLabel.setStyle(
                "-fx-text-fill: " + color + "; "
                        + "-fx-background-color: " + background + "; "
                        + "-fx-border-color: " + border + "; "
                        + "-fx-background-radius: 9; "
                        + "-fx-border-radius: 9; "
                        + "-fx-font-size: 12px; "
                        + "-fx-font-weight: bold; "
                        + "-fx-padding: 9 11 9 11;"
        );
        messageLabel.setManaged(true);
        messageLabel.setVisible(true);
    }

    private Button createBackButton() {
        Button button = new Button("\u2190 Back to dashboard");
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
                RegularUserDashboardController.getDashboardPane(
                        stage, regularUser
                ),
                stage.getScene().getWidth(),
                stage.getScene().getHeight()
        );
        UIStyleHelper.switchScene(stage, scene);
    }
}
