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
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.List;

public final class ManagerDashboardController {
    private static final String BLUE = "-app-primary-blue";
    private static final String GREEN = "-app-primary-green";
    private static final String GRAY = "-app-neutral-button";
    private static final String WHITE = "white";
    private static final String MUTED_TEXT = "-app-muted-text";
    private static final int REFRESH_DELAY_MILLIS = 600;

    private ManagerDashboardController() {
    }

    public static Parent getPane(Stage stage, Manager manager) {
        VBox card = createCard();
        card.getChildren().addAll(
                createTitle(),
                createSubtitle(manager),
                createSummaryCards(),
                createStatisticsArea(),
                createMenuTitle(),
                createMenu(stage, manager)
        );

        ScrollPane scrollPane = new ScrollPane(card);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent;");

        StackPane root = createBackground();
        root.getChildren().add(scrollPane);
        return root;
    }

    private static Label createTitle() {
        return createLabel(
                "Manager Dashboard", 24, "-app-heading-text", true
        );
    }

    private static Label createSubtitle(Manager manager) {
        return createLabel(
                "Welcome, " + manager.getFirstName() + " "
                        + manager.getLastName()
                        + "  |  Manager ID: " + manager.getId(),
                13, MUTED_TEXT, false
        );
    }

    private static HBox createSummaryCards() {
        HBox cards = new HBox(
                12,
                createSummaryCard(
                        "TOTAL USERS",
                        String.valueOf(
                                DashboardStatisticsService.getTotalUsers()
                        ),
                        "-app-info-text"
                ),
                createSummaryCard(
                        "LIBRARY ITEMS",
                        String.valueOf(
                                DashboardStatisticsService.getTotalItems()
                        ),
                        "-app-success-text"
                ),
                createSummaryCard(
                        "FINE REVENUE",
                        formatMoney(
                                DashboardStatisticsService.getFineRevenue()
                        ),
                        "-app-warning-text"
                )
        );
        cards.setAlignment(Pos.CENTER);
        return cards;
    }

    private static VBox createSummaryCard(
            String heading, String value, String color
    ) {
        Label headingLabel = createLabel(
                heading, 11, MUTED_TEXT, true
        );
        Label valueLabel = createLabel(value, 23, color, true);

        VBox box = new VBox(6, headingLabel, valueLabel);
        box.setPadding(new Insets(14));
        box.setMaxWidth(Double.MAX_VALUE);
        box.setStyle("""
                    -fx-background-color: -app-surface-alt;
                    -fx-background-radius: 12;
                    -fx-border-color: -app-border;
                    -fx-border-radius: 12;
                """);
        HBox.setHgrow(box, Priority.ALWAYS);
        return box;
    }

    private static HBox createStatisticsArea() {
        VBox popularItems = createPopularItemsBox();
        BarChart<String, Number> activityChart = createActivityChart();

        HBox area = new HBox(12, popularItems, activityChart);
        HBox.setHgrow(popularItems, Priority.ALWAYS);
        HBox.setHgrow(activityChart, Priority.ALWAYS);
        return area;
    }

    private static VBox createPopularItemsBox() {
        Label title = createLabel(
                "Most Borrowed Items", 15, "-app-text-secondary", true
        );
        ListView<String> list = new ListView<>();
        list.setPrefHeight(215);
        list.setPlaceholder(new Label("No library items found."));
        list.setStyle("""
                    -fx-background-radius: 10;
                    -fx-border-radius: 10;
                    -fx-border-color: -app-border;
                    -fx-background-color: -app-surface-alt;
                """);

        List<Item> items =
                DashboardStatisticsService.getMostBorrowedItems();
        List<String> rows = items.stream()
                .map(item -> item.getTitle() + "  -  "
                        + item.getTotalBorrows() + " borrows")
                .toList();
        list.getItems().setAll(rows);

        VBox box = new VBox(8, title, list);
        box.setPrefWidth(320);
        return box;
    }

    private static BarChart<String, Number> createActivityChart() {
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Count");

        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setTitle("System Activity");
        chart.setLegendVisible(false);
        chart.setAnimated(true);
        chart.setPrefHeight(250);

        XYChart.Series<String, Number> activity = new XYChart.Series<>();
        activity.getData().add(new XYChart.Data<>(
                "Borrows", DashboardStatisticsService.getTotalBorrows()
        ));
        activity.getData().add(new XYChart.Data<>(
                "Active loans", DashboardStatisticsService.getActiveLoans()
        ));
        activity.getData().add(new XYChart.Data<>(
                "Fine payments",
                DashboardStatisticsService.getFinePaymentCount()
        ));
        chart.getData().add(activity);
        return chart;
    }

    private static Label createMenuTitle() {
        return createLabel(
                "Management Tools", 15, "-app-text-secondary", true
        );
    }

    private static VBox createMenu(Stage stage, Manager manager) {
        RefreshView refreshView = createRefreshView();
        refreshView.refreshButton().setOnAction(event ->
                startDashboardRefresh(refreshView, stage, manager)
        );
        return new VBox(
                10,
                createMenuGrid(stage, manager),
                refreshView.progressBox(),
                createMenuActions(stage, refreshView)
        );
    }

    private static GridPane createMenuGrid(
            Stage stage, Manager manager
    ) {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        Button staff = createButton("Staff Management", BLUE);
        staff.setOnAction(event -> openStaffManagement(stage, manager));
        Button report = createButton("Financial Report", BLUE);
        report.setOnAction(event -> openFinancialReport(stage, manager));
        Button items = createButton("View All Items", BLUE);
        items.setOnAction(event -> openAllItems(stage, manager));
        Button users = createButton("View All Users", BLUE);
        users.setOnAction(event -> openAllUsers(stage, manager));
        Button settings = createButton("System Settings", BLUE);
        settings.setOnAction(event -> openSystemSettings(stage, manager));
        Button search = createButton("Search Users", BLUE);
        search.setOnAction(event -> openUserSearch(stage, manager));
        Button charts = createButton("Library Charts", BLUE);
        charts.setOnAction(event -> openLibraryCharts(stage, manager));

        addMenuButton(grid, staff, 0, 0);
        addMenuButton(grid, report, 1, 0);
        addMenuButton(grid, items, 0, 1);
        addMenuButton(grid, users, 1, 1);
        addMenuButton(grid, settings, 0, 2);
        addMenuButton(grid, search, 1, 2);
        charts.setMaxWidth(Double.MAX_VALUE);
        grid.add(charts, 0, 3, 2, 1);
        GridPane.setHgrow(charts, Priority.ALWAYS);
        return grid;
    }

    private static HBox createMenuActions(
            Stage stage, RefreshView refreshView
    ) {
        Button logout = createButton("Logout", GRAY);
        logout.setOnAction(event -> openStaffLogin(stage));

        HBox actions = new HBox(
                10, refreshView.refreshButton(), logout
        );
        HBox.setHgrow(refreshView.refreshButton(), Priority.ALWAYS);
        HBox.setHgrow(logout, Priority.ALWAYS);
        return actions;
    }

    private static RefreshView createRefreshView() {
        ProgressBar progressBar = new ProgressBar(1);
        progressBar.setMaxWidth(Double.MAX_VALUE);
        Label progressLabel = createLabel(
                "Dashboard is ready.", 12, "-app-secondary-text-alt", false
        );
        Button refreshButton = createButton(
                "Refresh Dashboard", GREEN
        );
        VBox progressBox = createProgressBox(
                progressBar, progressLabel
        );
        return new RefreshView(
                progressBar, progressLabel,
                refreshButton, progressBox
        );
    }

    private static void startDashboardRefresh(
            RefreshView view, Stage stage, Manager manager
    ) {
        Task<Void> task = createDashboardTask();
        view.progressBar().progressProperty().bind(
                task.progressProperty()
        );
        view.progressLabel().textProperty().bind(
                task.messageProperty()
        );
        view.refreshButton().setDisable(true);

        task.setOnSucceeded(event -> {
            finishProgress(view, "Dashboard updated successfully.");
            openDashboard(stage, manager);
        });
        task.setOnFailed(event -> finishProgress(
                view, "The dashboard could not be updated."
        ));

        Thread thread = new Thread(task, "dashboard-refresh-loader");
        thread.setDaemon(true);
        thread.start();
    }

    private static Task<Void> createDashboardTask() {
        return new Task<>() {
            @Override
            protected Void call() throws InterruptedException {
                updateMessage("Reading dashboard data...");
                updateProgress(0, 2);
                DashboardStatisticsService.getTotalUsers();
                DashboardStatisticsService.getTotalItems();
                DashboardStatisticsService.getFineRevenue();
                Thread.sleep(REFRESH_DELAY_MILLIS);

                updateMessage("Updating dashboard...");
                updateProgress(1, 2);
                DashboardStatisticsService.getMostBorrowedItems();
                DashboardStatisticsService.getTotalBorrows();
                DashboardStatisticsService.getActiveLoans();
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

    private static void addMenuButton(
            GridPane grid, Button button, int column, int row
    ) {
        button.setMaxWidth(Double.MAX_VALUE);
        grid.add(button, column, row);
        GridPane.setHgrow(button, Priority.ALWAYS);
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

    private static Button createButton(String text, String color) {
        Button button = UIStyleHelper.createStyledButton(
                text, color, WHITE
        );
        button.setMinWidth(0);
        button.setMaxWidth(Double.MAX_VALUE);
        return button;
    }

    private static String formatMoney(double amount) {
        return String.format("%,.2f T", amount);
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

    private static void openDashboard(Stage stage, Manager manager) {
        Scene scene = new Scene(
                getPane(stage, manager),
                stage.getScene().getWidth(),
                stage.getScene().getHeight()
        );
        UIStyleHelper.switchScene(stage, scene);
    }

    private static void openStaffLogin(Stage stage) {
        Scene scene = new Scene(
                StaffLoginController.getStaffLoginPane(stage),
                stage.getScene().getWidth(),
                stage.getScene().getHeight()
        );
        UIStyleHelper.switchScene(stage, scene);
    }

    private static void openStaffManagement(
            Stage stage, Manager manager
    ) {
        Scene scene = new Scene(
                StaffManagementController.getPane(stage, manager),
                stage.getScene().getWidth(),
                stage.getScene().getHeight()
        );
        UIStyleHelper.switchScene(stage, scene);
    }

    private static void openFinancialReport(
            Stage stage, Manager manager
    ) {
        Scene scene = new Scene(
                ManagerFinancialReportController.getPane(stage, manager),
                stage.getScene().getWidth(),
                stage.getScene().getHeight()
        );
        UIStyleHelper.switchScene(stage, scene);
    }

    private static void openAllItems(Stage stage, Manager manager) {
        Scene scene = new Scene(
                ManagerItemsController.getPane(stage, manager),
                stage.getScene().getWidth(),
                stage.getScene().getHeight()
        );
        UIStyleHelper.switchScene(stage, scene);
    }

    private static void openAllUsers(Stage stage, Manager manager) {
        Scene scene = new Scene(
                ManagerUsersController.getPane(stage, manager),
                stage.getScene().getWidth(),
                stage.getScene().getHeight()
        );
        UIStyleHelper.switchScene(stage, scene);
    }

    private static void openSystemSettings(
            Stage stage, Manager manager
    ) {
        Scene scene = new Scene(
                ManagerSettingsController.getPane(stage, manager),
                stage.getScene().getWidth(),
                stage.getScene().getHeight()
        );
        UIStyleHelper.switchScene(stage, scene);
    }

    private static void openUserSearch(Stage stage, Manager manager) {
        Scene scene = new Scene(
                ManagerSearchController.getPane(stage, manager),
                stage.getScene().getWidth(),
                stage.getScene().getHeight()
        );
        UIStyleHelper.switchScene(stage, scene);
    }

    private static void openLibraryCharts(Stage stage, Manager manager) {
        Scene scene = new Scene(
                ManagerChartsController.getPane(stage, manager),
                stage.getScene().getWidth(),
                stage.getScene().getHeight()
        );
        UIStyleHelper.switchScene(stage, scene);
    }

    private record RefreshView(
            ProgressBar progressBar, Label progressLabel,
            Button refreshButton, VBox progressBox
    ) {
    }
}
