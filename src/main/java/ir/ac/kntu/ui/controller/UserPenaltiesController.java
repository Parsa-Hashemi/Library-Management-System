package ir.ac.kntu.ui.controller;

import ir.ac.kntu.model.users.regular.RegularUser;
import ir.ac.kntu.model.users.staff.Supporter;
import ir.ac.kntu.service.system.DayContainer;
import ir.ac.kntu.service.system.UserService;
import ir.ac.kntu.ui.utils.UIStyleHelper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.List;
import java.util.function.Function;

public final class UserPenaltiesController {
    private static final String HIGHEST_FIRST = "Highest debt first";
    private static final String LOWEST_FIRST = "Lowest debt first";

    private UserPenaltiesController() {
    }

    public static Parent getPane(Stage stage, Supporter supporter) {
        StackPane root = UIStyleHelper.createMainContainer();
        VBox card = (VBox) root.getChildren().get(0);
        card.setPrefSize(850, 600);
        card.setSpacing(16);

        VBox header = createHeader();
        FilterControls filters = new FilterControls();
        HBox filterBox = createFilters(filters);
        TableView<RegularUser> table = createTable(filters);
        Label resultLabel = createResultLabel();

        filters.applyButton.setOnAction(event ->
                refreshTable(table, filters, resultLabel)
        );
        filters.sortOrder.setOnAction(event ->
                filters.applyButton.fire()
        );

        Button backButton = createSmallButton(
                "\u2190 Back", "-app-secondary-button", "-app-text"
        );
        backButton.setOnAction(event ->
                openDashboard(stage, supporter)
        );

        card.getChildren().addAll(
                header, filterBox, table, resultLabel, backButton
        );
        refreshTable(table, filters, resultLabel);
        return root;
    }

    private static VBox createHeader() {
        Label title = new Label("User Penalties");
        title.setStyle(
                "-fx-font-size: 24px; -fx-font-weight: bold; "
                        + "-fx-text-fill: -app-heading-text;"
        );

        Label subtitle = new Label(
                "View outstanding debts and filter them by loan due date"
        );
        subtitle.setStyle(
                "-fx-font-size: 13px; -fx-text-fill: -app-muted-text;"
        );
        return new VBox(4, title, subtitle);
    }

    private static Label createResultLabel() {
        Label resultLabel = new Label();
        resultLabel.setStyle(
                "-fx-font-size: 12px; -fx-text-fill: -app-muted-text;"
        );
        return resultLabel;
    }

    private static HBox createFilters(FilterControls filters) {
        VBox startBox = UIStyleHelper.createLabeledBox(
                "From", filters.startDate
        );
        VBox endBox = UIStyleHelper.createLabeledBox(
                "To", filters.endDate
        );
        VBox sortBox = UIStyleHelper.createLabeledBox(
                "Debt order", filters.sortOrder
        );

        HBox filterBox = new HBox(
                10, startBox, endBox, sortBox, filters.applyButton
        );
        filterBox.setPadding(new Insets(12));
        filterBox.setAlignment(Pos.BOTTOM_LEFT);
        filterBox.setStyle(
                "-fx-background-color: -app-surface-alt; "
                        + "-fx-background-radius: 10;"
        );
        HBox.setHgrow(sortBox, Priority.ALWAYS);
        return filterBox;
    }


    private static TableView<RegularUser> createTable(
            FilterControls filters
    ) {
        TableView<RegularUser> table = new TableView<>();
        table.setPrefHeight(360);
        table.setPlaceholder(
                new Label("No outstanding fines in this time period.")
        );
        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );
        table.setStyle(
                "-fx-background-radius: 10; "
                        + "-fx-border-radius: 10; "
                        + "-fx-border-color: -app-border;"
        );

        table.getColumns().add(createColumn(
                "User ID", user -> user.getId()
        ));
        table.getColumns().add(createColumn(
                "Name", user -> user.getFirstName()
                        + " " + user.getLastName()
        ));
        table.getColumns().add(createColumn(
                "User Type", user -> user.getUserRole()
        ));
        table.getColumns().add(createColumn(
                "Oldest Due Date", user -> String.valueOf(
                        UserService.getOldestFineDate(
                                user,
                                filters.startDate.getValue(),
                                filters.endDate.getValue()
                        )
                )
        ));
        table.getColumns().add(createColumn(
                "Total Debt", user ->
                        formatMoney(user.calculateTotalFine())
        ));
        return table;
    }

    private static TableColumn<RegularUser, String> createColumn(
            String title,
            Function<RegularUser, String> value
    ) {
        TableColumn<RegularUser, String> column =
                new TableColumn<>(title);
        column.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(value.apply(data.getValue()))
        );
        column.setSortable(false);
        return column;
    }

    private static void refreshTable(
            TableView<RegularUser> table,
            FilterControls filters,
            Label resultLabel
    ) {
        LocalDate from = filters.startDate.getValue();
        LocalDate to = filters.endDate.getValue();

        if (from == null || to == null || from.isAfter(to)) {
            table.getItems().clear();
            resultLabel.setText(
                    "Please choose a valid start and end date."
            );
            resultLabel.setStyle(
                    "-fx-font-size: 12px; -fx-text-fill: -app-error-text;"
            );
            return;
        }

        boolean lowestFirst = LOWEST_FIRST.equals(
                filters.sortOrder.getValue()
        );
        List<RegularUser> users =
                UserService.getUsersWithOutstandingFines(
                        from, to, lowestFirst
                );

        table.getItems().setAll(users);
        resultLabel.setText(users.size() + " user(s) found");
        resultLabel.setStyle(
                "-fx-font-size: 12px; -fx-text-fill: -app-muted-text;"
        );
    }

    private static void styleFilter(javafx.scene.control.Control control) {
        control.setPrefHeight(38);
        control.setMaxWidth(Double.MAX_VALUE);
        control.setStyle(
                "-fx-background-radius: 8; "
                        + "-fx-border-radius: 8; "
                        + "-fx-border-color: -app-border;"
        );
    }

    private static Button createSmallButton(
            String text, String background, String color
    ) {
        Button button = new Button(text);
        button.setPrefHeight(38);
        button.setStyle(
                "-fx-background-color: " + background + "; "
                        + "-fx-text-fill: " + color + "; "
                        + "-fx-font-weight: bold; "
                        + "-fx-background-radius: 8; "
                        + "-fx-padding: 8 16 8 16; "
                        + "-fx-cursor: hand;"
        );
        return button;
    }

    private static void openDashboard(
            Stage stage, Supporter supporter
    ) {
        Scene scene = new Scene(
                SupporterDashboardController.getPane(stage, supporter),
                stage.getScene().getWidth(),
                stage.getScene().getHeight()
        );
        UIStyleHelper.switchScene(stage, scene);
    }

    private static String formatMoney(double amount) {
        return String.format("%,.2f Tomans", amount);
    }

    private static final class FilterControls {
        private final DatePicker startDate;
        private final DatePicker endDate;
        private final ComboBox<String> sortOrder;
        private final Button applyButton;

        private FilterControls() {
            startDate = new DatePicker(
                    DayContainer.getCurrentDate().minusYears(1)
            );
            endDate = new DatePicker(DayContainer.getCurrentDate());
            sortOrder = new ComboBox<>();
            sortOrder.getItems().addAll(
                    HIGHEST_FIRST, LOWEST_FIRST
            );
            sortOrder.setValue(HIGHEST_FIRST);
            applyButton = createSmallButton(
                    "Apply", "-app-primary-green", "white"
            );

            styleFilter(startDate);
            styleFilter(endDate);
            styleFilter(sortOrder);
        }
    }
}
