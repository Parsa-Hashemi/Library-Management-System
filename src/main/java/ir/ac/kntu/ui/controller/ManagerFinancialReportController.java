package ir.ac.kntu.ui.controller;

import ir.ac.kntu.model.users.staff.Manager;
import ir.ac.kntu.repository.UserRepository;
import ir.ac.kntu.service.system.DashboardStatisticsService;
import ir.ac.kntu.service.system.ReportService;
import ir.ac.kntu.ui.utils.UIStyleHelper;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public final class ManagerFinancialReportController {
    private static final String GREEN = "-app-primary-green";
    private static final String GRAY = "-app-neutral-button";
    private static final String MUTED_TEXT = "-app-muted-text";
    private static final int REPORT_DELAY_MILLIS = 350;

    private ManagerFinancialReportController() {
    }

    public static Parent getPane(Stage stage, Manager manager) {
        VBox card = createCard();
        card.getChildren().addAll(
                createLabel(
                        "Financial HTML Report",
                        24, "-app-heading-text", true
                ),
                createLabel(
                        "Simple financial tables and charts for the manager",
                        13, MUTED_TEXT, false
                ),
                createSummaryCards(manager),
                createLabel(
                        "The report contains a financial table, "
                                + "popular items, and monthly revenue.",
                        13, "-app-secondary-text-alt", false
                ),
                createReportArea(stage, manager)
        );

        StackPane root = createBackground();
        root.getChildren().add(card);
        return root;
    }

    private static HBox createSummaryCards(Manager manager) {
        String activeUsers = String.valueOf(
                UserRepository.getInstance()
                        .getValidRegularUsers().size()
        );
        String paidFees = money(
                DashboardStatisticsService.getFineRevenue()
        );
        String unpaidFees = money(
                manager.calculateTotalUnpaidPenalties()
        );

        return new HBox(
                10,
                createSummaryCard(
                        "ACTIVE USERS", activeUsers, "-app-info-text"
                ),
                createSummaryCard(
                        "FINE REVENUE", paidFees, "-app-success-text"
                ),
                createSummaryCard(
                        "UNPAID FEES", unpaidFees, "-app-error-text"
                )
        );
    }

    private static VBox createReportArea(
            Stage stage, Manager manager
    ) {
        ProgressBar progressBar = new ProgressBar(0);
        progressBar.setMaxWidth(Double.MAX_VALUE);

        Label progressLabel = createLabel(
                "Waiting to generate the report.",
                12, "-app-secondary-text-alt", false
        );

        Button generateButton = createButton(
                "Generate HTML Report", GREEN
        );
        Button backButton = createButton(
                "\u2190 Back to Dashboard", GRAY
        );

        generateButton.setOnAction(event -> startReport(
                manager, progressBar, progressLabel, generateButton
        ));
        backButton.setOnAction(event ->
                openDashboard(stage, manager)
        );

        HBox buttons = new HBox(10, generateButton, backButton);
        HBox.setHgrow(generateButton, Priority.ALWAYS);
        HBox.setHgrow(backButton, Priority.ALWAYS);

        startReport(
                manager, progressBar, progressLabel, generateButton
        );
        return new VBox(
                10, createProgressBox(progressBar, progressLabel),
                buttons
        );
    }

    private static void startReport(
            Manager manager, ProgressBar progressBar,
            Label progressLabel, Button generateButton
    ) {
        Task<String> task = createReportTask(manager);

        progressBar.progressProperty().bind(
                task.progressProperty()
        );
        progressLabel.textProperty().bind(
                task.messageProperty()
        );
        generateButton.setDisable(true);

        task.setOnSucceeded(event -> finishReport(
                progressBar, progressLabel, generateButton,
                "Saved as: " + task.getValue()
        ));
        task.setOnFailed(event -> finishReport(
                progressBar, progressLabel, generateButton,
                "The report could not be created."
        ));

        Thread thread = new Thread(
                task, "manager-report-thread"
        );
        thread.setDaemon(true);
        thread.start();
    }

    private static Task<String> createReportTask(Manager manager) {
        return new Task<>() {
            @Override
            protected String call() throws Exception {
                updateMessage("Collecting financial information...");
                updateProgress(0, 3);
                Thread.sleep(REPORT_DELAY_MILLIS);

                updateMessage("Writing HTML tables...");
                updateProgress(1, 3);
                String fileName =
                        ReportService.generateManagerReport(manager);
                Thread.sleep(REPORT_DELAY_MILLIS);

                updateMessage("Finishing the charts...");
                updateProgress(2, 3);
                Thread.sleep(REPORT_DELAY_MILLIS);
                updateProgress(3, 3);
                return fileName;
            }
        };
    }

    private static void finishReport(
            ProgressBar progressBar, Label progressLabel,
            Button generateButton, String message
    ) {
        progressBar.progressProperty().unbind();
        progressLabel.textProperty().unbind();
        progressBar.setProgress(1);
        progressLabel.setText(message);
        generateButton.setDisable(false);
    }

    private static VBox createProgressBox(
            ProgressBar progressBar, Label progressLabel
    ) {
        VBox box = new VBox(
                7,
                createLabel(
                        "REPORT PROGRESS", 11, MUTED_TEXT, true
                ),
                progressBar,
                progressLabel
        );
        box.setPadding(new Insets(14));
        box.setStyle(
                "-fx-background-color: -app-background; "
                        + "-fx-background-radius: 8;"
        );
        return box;
    }

    private static VBox createSummaryCard(
            String heading, String value, String color
    ) {
        VBox box = new VBox(
                6,
                createLabel(heading, 11, MUTED_TEXT, true),
                createLabel(value, 22, color, true)
        );
        box.setPadding(new Insets(14));
        box.setMaxWidth(Double.MAX_VALUE);
        box.setStyle(
                "-fx-background-color: -app-surface-alt; "
                        + "-fx-border-color: -app-border; "
                        + "-fx-background-radius: 8; "
                        + "-fx-border-radius: 8;"
        );
        HBox.setHgrow(box, Priority.ALWAYS);
        return box;
    }

    private static Label createLabel(
            String text, int size, String color, boolean bold
    ) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.setStyle(
                "-fx-font-size: " + size + "px; "
                        + "-fx-text-fill: " + color + "; "
                        + (bold ? "-fx-font-weight: bold;" : "")
        );
        return label;
    }

    private static Button createButton(String text, String color) {
        Button button = UIStyleHelper.createStyledButton(
                text, color, "white"
        );
        button.setMaxWidth(Double.MAX_VALUE);
        return button;
    }

    private static StackPane createBackground() {
        StackPane root = new StackPane();
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));
        root.setStyle("-fx-background-color: -app-background;");
        return root;
    }

    private static VBox createCard() {
        VBox card = new VBox(16);
        card.setMaxWidth(700);
        card.setPadding(new Insets(25));
        card.setStyle(
                "-fx-background-color: -app-surface; "
                        + "-fx-border-color: -app-border; "
                        + "-fx-background-radius: 10; "
                        + "-fx-border-radius: 10;"
        );
        return card;
    }

    private static void openDashboard(
            Stage stage, Manager manager
    ) {
        Scene scene = new Scene(
                ManagerDashboardController.getPane(stage, manager),
                stage.getScene().getWidth(),
                stage.getScene().getHeight()
        );
        UIStyleHelper.switchScene(stage, scene);
    }

    private static String money(double amount) {
        return String.format("%,.2f T", amount);
    }
}
