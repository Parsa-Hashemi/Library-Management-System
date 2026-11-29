package ir.ac.kntu.ui.controller;

import ir.ac.kntu.model.items.Item;
import ir.ac.kntu.model.users.staff.Manager;
import ir.ac.kntu.service.system.DashboardStatisticsService;
import ir.ac.kntu.ui.utils.UIStyleHelper;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Map;

public final class ManagerChartsController {
    private static final String GREEN = "-app-primary-green";
    private static final String GRAY = "-app-neutral-button";
    private static final String MUTED_TEXT = "-app-muted-text";
    private static final int REFRESH_DELAY_MILLIS = 600;

    private ManagerChartsController() {
    }

    public static Parent getPane(Stage stage, Manager manager) {
        VBox card = createCard();
        card.getChildren().addAll(
                createLabel("Library Charts", 24, "-app-heading-text", true),
                createLabel(
                        "Borrowing popularity and fine revenue at a glance",
                        13, MUTED_TEXT, false
                ),
                createPopularityChart(),
                createRevenueChart(),
                createRefreshArea(stage, manager)
        );

        ScrollPane scrollPane = new ScrollPane(card);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent;");

        StackPane root = createBackground();
        root.getChildren().add(scrollPane);
        return root;
    }

    private static BarChart<String, Number> createPopularityChart() {
        CategoryAxis itemAxis = new CategoryAxis();
        NumberAxis borrowAxis = new NumberAxis();
        itemAxis.setLabel("Library item");
        borrowAxis.setLabel("Number of borrows");

        BarChart<String, Number> chart =
                new BarChart<>(itemAxis, borrowAxis);
        chart.setTitle("10 Most Borrowed Items");
        chart.setLegendVisible(false);
        chart.setAnimated(true);
        chart.setPrefHeight(350);

        XYChart.Series<String, Number> data = new XYChart.Series<>();
        for (Item item :
                DashboardStatisticsService.getMostBorrowedItems()) {
            data.getData().add(new XYChart.Data<>(
                    item.getTitle(), item.getTotalBorrows()
            ));
        }
        chart.getData().add(data);
        return chart;
    }

    private static LineChart<String, Number> createRevenueChart() {
        CategoryAxis monthAxis = new CategoryAxis();
        NumberAxis revenueAxis = new NumberAxis();
        monthAxis.setLabel("Month");
        revenueAxis.setLabel("Fine revenue (T)");

        LineChart<String, Number> chart =
                new LineChart<>(monthAxis, revenueAxis);
        chart.setTitle("Monthly Fine Revenue");
        chart.setLegendVisible(false);
        chart.setAnimated(true);
        chart.setCreateSymbols(true);
        chart.setPrefHeight(320);

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("MMM yyyy");
        XYChart.Series<String, Number> data = new XYChart.Series<>();
        for (Map.Entry<YearMonth, Double> month :
                DashboardStatisticsService
                        .getMonthlyFineRevenue().entrySet()) {
            data.getData().add(new XYChart.Data<>(
                    month.getKey().format(formatter),
                    month.getValue()
            ));
        }
        chart.getData().add(data);
        return chart;
    }

    private static VBox createRefreshArea(
            Stage stage, Manager manager
    ) {
        ProgressBar progressBar = new ProgressBar(1);
        progressBar.setMaxWidth(Double.MAX_VALUE);
        Label progressLabel = createLabel(
                "Charts are ready.", 12, "-app-secondary-text-alt", false
        );
        Button refresh = createButton("Refresh Charts", GREEN);
        Button back = createButton("\u2190 Back to Dashboard", GRAY);
        back.setOnAction(event -> openDashboard(stage, manager));

        RefreshView view = new RefreshView(
                progressBar, progressLabel, refresh
        );
        refresh.setOnAction(event ->
                startChartsRefresh(view, stage, manager)
        );

        HBox actions = new HBox(10, refresh, back);
        HBox.setHgrow(refresh, Priority.ALWAYS);
        HBox.setHgrow(back, Priority.ALWAYS);
        return new VBox(
                10, createProgressBox(progressBar, progressLabel), actions
        );
    }

    private static void startChartsRefresh(
            RefreshView view, Stage stage, Manager manager
    ) {
        Task<Void> task = createChartsTask();
        view.progressBar().progressProperty().bind(
                task.progressProperty()
        );
        view.progressLabel().textProperty().bind(
                task.messageProperty()
        );
        view.refreshButton().setDisable(true);

        task.setOnSucceeded(event -> {
            finishProgress(view, "Charts updated successfully.");
            openCharts(stage, manager);
        });
        task.setOnFailed(event -> finishProgress(
                view, "The charts could not be updated."
        ));

        Thread thread = new Thread(task, "charts-refresh-loader");
        thread.setDaemon(true);
        thread.start();
    }

    private static Task<Void> createChartsTask() {
        return new Task<>() {
            @Override
            protected Void call() throws InterruptedException {
                updateMessage("Loading borrowing information...");
                updateProgress(0, 2);
                DashboardStatisticsService.getMostBorrowedItems();
                Thread.sleep(REFRESH_DELAY_MILLIS);

                updateMessage("Loading revenue information...");
                updateProgress(1, 2);
                DashboardStatisticsService.getMonthlyFineRevenue();
                Thread.sleep(REFRESH_DELAY_MILLIS);
                updateProgress(2, 2);
                return null;
            }
        };
    }

    private static void finishProgress(
            RefreshView view, String message
    ) {
        view.progressBar().progressProperty().unbind();
        view.progressLabel().textProperty().unbind();
        view.progressBar().setProgress(1);
        view.progressLabel().setText(message);
        view.refreshButton().setDisable(false);
    }

    private static VBox createProgressBox(
            ProgressBar progressBar, Label progressLabel
    ) {
        Label heading = createLabel(
                "PROCESSING STATUS", 11, MUTED_TEXT, true
        );
        VBox box = new VBox(7, heading, progressBar, progressLabel);
        box.setPadding(new Insets(14));
        box.setStyle(
                "-fx-background-color: -app-surface-alt; "
                        + "-fx-background-radius: 10;"
        );
        return box;
    }

    private static Button createButton(String text, String color) {
        Button button = UIStyleHelper.createStyledButton(
                text, color, "white"
        );
        button.setMaxWidth(Double.MAX_VALUE);
        return button;
    }

    private static Label createLabel(
            String text, int fontSize, String color, boolean bold
    ) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.setStyle(
                "-fx-font-size: " + fontSize + "px; "
                        + "-fx-text-fill: " + color + "; "
                        + (bold ? "-fx-font-weight: bold;" : "")
        );
        return label;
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
        card.setMaxWidth(900);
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

    private static void openCharts(Stage stage, Manager manager) {
        switchPane(stage, getPane(stage, manager));
    }

    private static void openDashboard(Stage stage, Manager manager) {
        switchPane(
                stage,
                ManagerDashboardController.getPane(stage, manager)
        );
    }

    private static void switchPane(Stage stage, Parent pane) {
        Scene scene = new Scene(
                pane,
                stage.getScene().getWidth(),
                stage.getScene().getHeight()
        );
        UIStyleHelper.switchScene(stage, scene);
    }

    private record RefreshView(
            ProgressBar progressBar, Label progressLabel,
            Button refreshButton
    ) {
    }
}
