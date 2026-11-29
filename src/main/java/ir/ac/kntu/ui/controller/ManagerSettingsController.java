package ir.ac.kntu.ui.controller;

import ir.ac.kntu.model.users.staff.Manager;
import ir.ac.kntu.service.notification.NotificationService;
import ir.ac.kntu.service.system.DayContainer;
import ir.ac.kntu.service.system.SystemSettings;
import ir.ac.kntu.ui.utils.UIStyleHelper;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public final class ManagerSettingsController {
    private static final String DARK_TEXT_COLOR = "-app-text-secondary";
    private static final String TEXT_FILL_STYLE = "-fx-text-fill: ";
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
    private final Manager manager;
    private final SystemSettings settings;
    private final TextField loanDaysField = new TextField();
    private final TextField lateFeeField = new TextField();
    private final TextField validityDaysField = new TextField();
    private final TextField reservationLimitField = new TextField();
    private final Label loanDaysValue = new Label();
    private final Label lateFeeValue = new Label();
    private final Label validityDaysValue = new Label();
    private final Label reservationLimitValue = new Label();
    private final Label currentDayValue = new Label();
    private final Label messageLabel = new Label();

    private ManagerSettingsController(Stage stage, Manager manager) {
        this.stage = stage;
        this.manager = manager;
        settings = SystemSettings.getInstance();
    }

    public static Parent getPane(Stage stage, Manager manager) {
        return new ManagerSettingsController(stage, manager).buildPane();
    }

    private Parent buildPane() {
        StackPane root = UIStyleHelper.createMainContainer();
        VBox card = createCard();

        loadCurrentValues();
        configureMessageLabel();
        card.getChildren().addAll(
                createHeader(),
                createCurrentSettingsSection(),
                createLoanSettingsSection(),
                createReservationSettingsSection(),
                messageLabel,
                createBackButton()
        );

        root.getChildren().add(card);
        return root;
    }

    private static VBox createCard() {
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
        return card;
    }

    private static VBox createHeader() {
        Label title = new Label("System Settings");
        title.setStyle(
                "-fx-font-size: 24px; -fx-font-weight: bold; "
                        + "-fx-text-fill: -app-heading-text;"
        );

        Label subtitle = new Label(
                "View and update the library's system rules"
        );
        subtitle.setStyle(
                "-fx-font-size: 13px; -fx-text-fill: -app-muted-text;"
        );
        return new VBox(4, title, subtitle);
    }

    private VBox createCurrentSettingsSection() {
        Label title = createSectionTitle("Current system settings");

        GridPane grid = new GridPane();
        grid.setHgap(28);
        grid.setVgap(12);
        grid.add(createInfoItem(
                "MAXIMUM LOAN DAYS", loanDaysValue
        ), 0, 0);
        grid.add(createInfoItem(
                "LATE FEE PER DAY", lateFeeValue
        ), 1, 0);
        grid.add(createInfoItem(
                "RESERVATION VALIDITY", validityDaysValue
        ), 0, 1);
        grid.add(createInfoItem(
                "RESERVATION LIMIT", reservationLimitValue
        ), 1, 1);
        grid.add(createDayItem(), 0, 2);

        VBox section = new VBox(12, title, grid);
        section.setStyle(SECTION_STYLE);
        return section;
    }

    private VBox createDayItem() {
        Label title = new Label("CURRENT DAY");
        title.setStyle(
                "-fx-font-size: 10px; -fx-font-weight: bold; "
                        + "-fx-text-fill: -app-subtle-text;"
        );
        currentDayValue.setStyle(
                "-fx-font-size: 13px; -fx-font-weight: bold; "
                        + TEXT_FILL_STYLE + DARK_TEXT_COLOR + ";"
        );

        Button nextDayButton = new Button("Next day");
        nextDayButton.setStyle("""
                -fx-background-color: -app-primary-blue;
                -fx-text-fill: white;
                -fx-font-size: 12px;
                -fx-font-weight: bold;
                -fx-background-radius: 8;
                -fx-cursor: hand;
                -fx-padding: 6 12 6 12;
                """);
        nextDayButton.setOnAction(event -> moveToNextDay());

        HBox row = new HBox(12, currentDayValue, nextDayButton);
        row.setAlignment(Pos.CENTER_LEFT);
        VBox item = new VBox(4, title, row);
        item.setPrefWidth(270);
        return item;
    }

    private VBox createLoanSettingsSection() {
        Label title = createSectionTitle("Update loan and fee rules");
        VBox loanFieldBox = createFieldBox(
                "Maximum loan days", "1 to 30", loanDaysField
        );
        VBox feeFieldBox = createFieldBox(
                "Late fee per day", "0 to 50,000", lateFeeField
        );

        Button updateButton = createGreenButton("Update loan rules");
        updateButton.setOnAction(event -> updateLoanSettings());
        lateFeeField.setOnAction(event -> updateButton.fire());

        HBox form = new HBox(
                10, loanFieldBox, feeFieldBox, updateButton
        );
        form.setAlignment(Pos.BOTTOM_LEFT);
        HBox.setHgrow(loanFieldBox, Priority.ALWAYS);
        HBox.setHgrow(feeFieldBox, Priority.ALWAYS);

        VBox section = new VBox(9, title, form);
        section.setStyle(SECTION_STYLE);
        return section;
    }

    private VBox createReservationSettingsSection() {
        Label title = createSectionTitle("Update reservation rules");
        VBox validityFieldBox = createFieldBox(
                "Validity days", "1 to 14", validityDaysField
        );
        VBox limitFieldBox = createFieldBox(
                "Maximum reservations", "1 to 10", reservationLimitField
        );

        Button updateButton = createGreenButton("Update reservations");
        updateButton.setOnAction(event -> updateReservationSettings());
        reservationLimitField.setOnAction(event -> updateButton.fire());

        HBox form = new HBox(
                10, validityFieldBox, limitFieldBox, updateButton
        );
        form.setAlignment(Pos.BOTTOM_LEFT);
        HBox.setHgrow(validityFieldBox, Priority.ALWAYS);
        HBox.setHgrow(limitFieldBox, Priority.ALWAYS);

        VBox section = new VBox(9, title, form);
        section.setStyle(SECTION_STYLE);
        return section;
    }

    private static VBox createInfoItem(
            String titleText, Label valueLabel
    ) {
        Label title = new Label(titleText);
        title.setStyle(
                "-fx-font-size: 10px; -fx-font-weight: bold; "
                        + "-fx-text-fill: -app-subtle-text;"
        );
        valueLabel.setStyle(
                "-fx-font-size: 13px; -fx-font-weight: bold; "
                        + TEXT_FILL_STYLE + DARK_TEXT_COLOR + ";"
        );

        VBox item = new VBox(2, title, valueLabel);
        item.setPrefWidth(270);
        return item;
    }

    private static VBox createFieldBox(
            String labelText, String promptText, TextField field
    ) {
        Label label = new Label(labelText);
        label.setStyle(
                "-fx-font-size: 11px; -fx-font-weight: bold; "
                        + "-fx-text-fill: -app-muted-text;"
        );

        field.setPromptText(promptText);
        field.setPrefHeight(40);
        field.setMaxWidth(Double.MAX_VALUE);
        field.setStyle(INPUT_STYLE);
        return new VBox(4, label, field);
    }

    private static Label createSectionTitle(String text) {
        Label label = new Label(text);
        label.setStyle(
                "-fx-font-size: 15px; -fx-font-weight: bold; "
                        + TEXT_FILL_STYLE + DARK_TEXT_COLOR + ";"
        );
        return label;
    }

    private static Button createGreenButton(String text) {
        Button button = new Button(text);
        button.setPrefHeight(40);
        button.setMinWidth(165);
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

    private void loadCurrentValues() {
        loanDaysField.setText(
                String.valueOf(settings.getMaxLoanDays())
        );
        lateFeeField.setText(
                String.valueOf(settings.getLateFeePerDay())
        );
        validityDaysField.setText(
                String.valueOf(settings.getReservationValidityDays())
        );
        reservationLimitField.setText(
                String.valueOf(settings.getMaxConcurrentReservations())
        );
        updateValueLabels();
    }

    private void updateValueLabels() {
        loanDaysValue.setText(settings.getMaxLoanDays() + " days");
        lateFeeValue.setText(String.format(
                "%,.0f Tomans", settings.getLateFeePerDay()
        ));
        validityDaysValue.setText(
                settings.getReservationValidityDays() + " days"
        );
        reservationLimitValue.setText(
                settings.getMaxConcurrentReservations() + " reservations"
        );
        currentDayValue.setText(
                "Day: " + DayContainer.getCurrentDay()
        );
    }

    private void moveToNextDay() {
        DayContainer.nextDay();
        updateValueLabels();
        UIStyleHelper.showCurrentDay(stage.getScene().getRoot());
        showMessage(
                "The system is now on Day: "
                        + DayContainer.getCurrentDay()
                        + ". Checking notifications...",
                true
        );
        startNotificationCheck();
    }

    private void startNotificationCheck() {
        Task<Void> checkTask = new Task<>() {
            @Override
            protected Void call() {
                NotificationService.checkAllNotifications();
                return null;
            }
        };
        checkTask.setOnSucceeded(event -> showMessage(
                "Day changed and notifications were checked.", true
        ));

        Thread checkThread = new Thread(
                checkTask, "next-day-notification-check"
        );
        checkThread.setDaemon(true);
        checkThread.start();
    }

    private void updateLoanSettings() {
        try {
            int loanDays = readInt(
                    loanDaysField, "Maximum loan days", 1, 30
            );
            double lateFee = readDouble(
                    lateFeeField, "Late fee", 0, 50_000
            );
            settings.setMaxLoanDays(loanDays);
            settings.setLateFeePerDay(lateFee);
            updateValueLabels();
            showMessage("Loan and fee rules updated.", true);
        } catch (IllegalArgumentException exception) {
            showMessage(exception.getMessage(), false);
        }
    }

    private void updateReservationSettings() {
        try {
            int validityDays = readInt(
                    validityDaysField, "Reservation validity days", 1, 14
            );
            int reservationLimit = readInt(
                    reservationLimitField, "Reservation limit", 1, 10
            );
            settings.setReservationValidityDays(validityDays);
            settings.setMaxConcurrentReservations(reservationLimit);
            updateValueLabels();
            showMessage("Reservation rules updated.", true);
        } catch (IllegalArgumentException exception) {
            showMessage(exception.getMessage(), false);
        }
    }

    private static int readInt(
            TextField field, String name, int minimum, int maximum
    ) {
        try {
            int value = Integer.parseInt(field.getText().trim());
            if (value < minimum || value > maximum) {
                throw new NumberFormatException();
            }
            return value;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    name + " must be between "
                            + minimum + " and " + maximum + "."
            );
        }
    }

    private static double readDouble(
            TextField field, String name, double minimum, double maximum
    ) {
        try {
            double value = Double.parseDouble(field.getText().trim());
            if (!Double.isFinite(value)
                    || value < minimum || value > maximum) {
                throw new NumberFormatException();
            }
            return value;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    name + " must be between "
                            + (int) minimum + " and " + (int) maximum + "."
            );
        }
    }

    private void configureMessageLabel() {
        messageLabel.setWrapText(true);
        messageLabel.setManaged(false);
        messageLabel.setVisible(false);
    }

    private void showMessage(String message, boolean success) {
        String color = success ? "-app-success-text" : "-app-error-text";
        String background = success ? "-app-success-surface" : "-app-error-surface";
        String border = success ? "-app-success-border" : "-app-error-border";
        messageLabel.setText(message);
        messageLabel.setStyle(
                TEXT_FILL_STYLE + color + "; "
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
        UIStyleHelper.animateNotification(messageLabel);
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
        button.setOnAction(event -> openDashboard());
        return button;
    }

    private void openDashboard() {
        Scene scene = new Scene(
                ManagerDashboardController.getPane(stage, manager),
                stage.getScene().getWidth(),
                stage.getScene().getHeight()
        );
        UIStyleHelper.switchScene(stage, scene);
    }
}
