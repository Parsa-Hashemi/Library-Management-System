package ir.ac.kntu.ui.controller;

import ir.ac.kntu.model.message.Message;
import ir.ac.kntu.model.message.MessageStatus;
import ir.ac.kntu.model.users.staff.Supporter;
import ir.ac.kntu.repository.MessageRepository;
import ir.ac.kntu.service.system.DayContainer;
import ir.ac.kntu.ui.utils.UIStyleHelper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Locale;

public final class SupporterDashboardController {
    private static final String GREEN = "-app-primary-green";
    private static final String WHITE = "white";

    private SupporterDashboardController() {
    }

    public static Parent getPane(Stage stage, Supporter supporter) {
        StackPane root = createBackground();
        VBox card = createCard();

        card.getChildren().addAll(
                createTitle(supporter),
                createSubtitle(supporter),
                createStatistics(supporter),
                createWeeklyChart(supporter),
                createMenuTitle(),
                createMenu(stage, supporter)
        );
        root.getChildren().add(card);
        return root;
    }

    private static Label createTitle(Supporter supporter) {
        Label title = new Label(
                "Welcome, " + supporter.getFirstName()
                        + " " + supporter.getLastName()
        );
        title.setStyle(
                "-fx-font-size: 24px; -fx-font-weight: bold; "
                        + "-fx-text-fill: -app-heading-text;"
        );
        return title;
    }

    private static Label createSubtitle(Supporter supporter) {
        Label subtitle = new Label(
                "Supporter ID: " + supporter.getId()
                        + "  |  Choose a support task"
        );
        subtitle.setStyle(
                "-fx-font-size: 13px; -fx-text-fill: -app-muted-text;"
        );
        return subtitle;
    }

    private static Label createMenuTitle() {
        Label menuTitle = new Label("Supporter Menu");
        menuTitle.setStyle(
                "-fx-font-size: 15px; -fx-font-weight: bold; "
                        + "-fx-text-fill: -app-text-secondary;"
        );
        return menuTitle;
    }

    private static VBox createMenu(Stage stage, Supporter supporter) {
        Button addItem = createButton("1. Add Library Item", GREEN);
        Button manageItems = createButton("2. Manage Library Items", GREEN);
        Button messages = createButton("3. Answer Support Requests", GREEN);
        Button penalties = createButton("4. View User Penalties", GREEN);
        Button loans = createButton("5. View Recent Loans", GREEN);
        Button seller = createButton("6. Add Seller", GREEN);
        Button logout = createButton("Logout", "-app-neutral-button");
        addItem.setOnAction(event -> openAddItem(stage, supporter));
        manageItems.setOnAction(event -> openManageItems(stage, supporter));
        messages.setOnAction(
                event -> openSupportRequests(stage, supporter)
        );
        penalties.setOnAction(
                event -> openUserPenalties(stage, supporter)
        );
        loans.setOnAction(
                event -> openRecentLoans(stage, supporter)
        );
        seller.setOnAction(
                event -> openAddSeller(stage, supporter)
        );
        logout.setOnAction(event -> openStaffLogin(stage));

        return new VBox(
                10,
                createButtonRow(addItem, manageItems),
                createButtonRow(messages, penalties),
                createButtonRow(loans, seller),
                logout
        );
    }

    private static HBox createStatistics(Supporter supporter) {
        int openRequests = countOpenRequests(supporter);
        int resolvedToday = countResolvedToday(supporter);

        VBox openCard = createStatCard(
                String.valueOf(openRequests), "Open requests"
        );
        VBox resolvedCard = createStatCard(
                String.valueOf(resolvedToday), "Resolved today"
        );

        HBox row = new HBox(12, openCard, resolvedCard);
        HBox.setHgrow(openCard, Priority.ALWAYS);
        HBox.setHgrow(resolvedCard, Priority.ALWAYS);
        return row;
    }

    private static VBox createStatCard(String number, String text) {
        Label value = new Label(number);
        value.setStyle(
                "-fx-font-size: 22px; -fx-font-weight: bold; "
                        + "-fx-text-fill: -app-success-text;"
        );

        Label description = new Label(text);
        description.setStyle(
                "-fx-font-size: 12px; -fx-text-fill: -app-muted-text;"
        );

        VBox statCard = new VBox(3, value, description);
        statCard.setMaxWidth(Double.MAX_VALUE);
        statCard.setPadding(new Insets(12));
        statCard.setStyle(
                "-fx-background-color: -app-surface-alt; "
                        + "-fx-background-radius: 10; "
                        + "-fx-border-color: -app-border; "
                        + "-fx-border-radius: 10;"
        );
        return statCard;
    }

    private static VBox createWeeklyChart(Supporter supporter) {
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        yAxis.setMinorTickVisible(false);
        yAxis.setForceZeroInRange(true);

        LineChart<String, Number> chart = new LineChart<>(xAxis, yAxis);
        chart.setLegendVisible(false);
        chart.setAnimated(true);
        chart.setCreateSymbols(true);
        chart.setPrefHeight(190);
        chart.setMinHeight(190);
        chart.setVerticalGridLinesVisible(false);

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        LocalDate today = DayContainer.getCurrentDate();
        for (int daysAgo = 6; daysAgo >= 0; daysAgo--) {
            LocalDate day = today.minusDays(daysAgo);
            String dayName = day.getDayOfWeek().getDisplayName(
                    TextStyle.SHORT, Locale.ENGLISH
            );
            series.getData().add(new XYChart.Data<>(
                    dayName, countRequestsOnDate(supporter, day)
            ));
        }
        chart.getData().add(series);

        Label title = new Label("Support requests in the last 7 days");
        title.setStyle(
                "-fx-font-size: 15px; -fx-font-weight: bold; "
                        + "-fx-text-fill: -app-text-secondary;"
        );

        VBox chartBox = new VBox(5, title, chart);
        chartBox.setPadding(new Insets(10));
        chartBox.setStyle(
                "-fx-background-color: -app-surface-alt; "
                        + "-fx-background-radius: 10; "
                        + "-fx-border-color: -app-border; "
                        + "-fx-border-radius: 10;"
        );
        return chartBox;
    }

    private static int countOpenRequests(Supporter supporter) {
        int count = 0;
        for (Message message : getSupporterMessages(supporter)) {
            if (message.getStatus() == MessageStatus.PENDING) {
                count++;
            }
        }
        return count;
    }

    private static int countResolvedToday(Supporter supporter) {
        int count = 0;
        LocalDate today = DayContainer.getCurrentDate();
        for (Message message : getSupporterMessages(supporter)) {
            if (today.equals(message.getResolvedDate())) {
                count++;
            }
        }
        return count;
    }

    private static int countRequestsOnDate(
            Supporter supporter, LocalDate date
    ) {
        int count = 0;
        for (Message message : getSupporterMessages(supporter)) {
            if (date.equals(message.getDate())) {
                count++;
            }
        }
        return count;
    }

    private static ArrayList<Message> getSupporterMessages(
            Supporter supporter
    ) {
        ArrayList<Message> messages = new ArrayList<>();
        for (Message message
                : MessageRepository.getInstance().getValidMessages()) {
            if (supporter.canManage(message.getDepartment())) {
                messages.add(message);
            }
        }
        return messages;
    }

    private static HBox createButtonRow(Button first, Button second) {
        HBox row = new HBox(10, first, second);
        HBox.setHgrow(first, Priority.ALWAYS);
        HBox.setHgrow(second, Priority.ALWAYS);
        return row;
    }

    private static StackPane createBackground() {
        StackPane root = new StackPane();
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(15));
        root.setStyle("-fx-background-color: -app-background;");
        return root;
    }

    private static VBox createCard() {
        VBox card = new VBox(10);
        card.setMaxWidth(720);
        card.setPadding(new Insets(20));
        card.setStyle("""
                    -fx-background-color: -app-surface;
                    -fx-background-radius: 18;
                    -fx-effect: dropshadow(
                        gaussian, rgba(0,0,0,0.12), 18, 0.2, 0, 4
                    );
                """);
        return card;
    }

    private static Button createButton(String text, String color) {
        Button button = UIStyleHelper.createStyledButton(
                text, color, WHITE
        );
        button.setMaxWidth(Double.MAX_VALUE);
        return button;
    }

    private static void openStaffLogin(Stage stage) {
        Scene scene = new Scene(
                StaffLoginController.getStaffLoginPane(stage),
                stage.getScene().getWidth(),
                stage.getScene().getHeight()
        );
        UIStyleHelper.switchScene(stage, scene);
    }

    private static void openAddItem(
            Stage stage, Supporter supporter
    ) {
        Scene scene = new Scene(
                AddLibraryItemController.getPane(stage, supporter),
                stage.getScene().getWidth(),
                stage.getScene().getHeight()
        );
        UIStyleHelper.switchScene(stage, scene);
    }

    private static void openSupportRequests(
            Stage stage, Supporter supporter
    ) {
        Scene scene = new Scene(
                AnswerSupportRequestsController.getPane(stage, supporter),
                stage.getScene().getWidth(),
                stage.getScene().getHeight()
        );
        UIStyleHelper.switchScene(stage, scene);
    }

    private static void openManageItems(
            Stage stage, Supporter supporter
    ) {
        Scene scene = new Scene(
                SupporterItemsController.getPane(stage, supporter),
                stage.getScene().getWidth(),
                stage.getScene().getHeight()
        );
        UIStyleHelper.switchScene(stage, scene);
    }

    private static void openUserPenalties(
            Stage stage, Supporter supporter
    ) {
        Scene scene = new Scene(
                UserPenaltiesController.getPane(stage, supporter),
                stage.getScene().getWidth(),
                stage.getScene().getHeight()
        );
        UIStyleHelper.switchScene(stage, scene);
    }

    private static void openRecentLoans(
            Stage stage, Supporter supporter
    ) {
        Scene scene = new Scene(
                RecentLoansController.getPane(stage, supporter),
                stage.getScene().getWidth(),
                stage.getScene().getHeight()
        );
        UIStyleHelper.switchScene(stage, scene);
    }

    private static void openAddSeller(
            Stage stage, Supporter supporter
    ) {
        Scene scene = new Scene(
                AddSellerController.getPane(stage, supporter),
                stage.getScene().getWidth(),
                stage.getScene().getHeight()
        );
        UIStyleHelper.switchScene(stage, scene);
    }
}
