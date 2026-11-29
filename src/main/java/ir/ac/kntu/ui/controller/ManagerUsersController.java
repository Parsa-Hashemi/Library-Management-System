package ir.ac.kntu.ui.controller;

import ir.ac.kntu.model.users.User;
import ir.ac.kntu.model.users.regular.RegularUser;
import ir.ac.kntu.model.users.staff.Manager;
import ir.ac.kntu.repository.UserRepository;
import ir.ac.kntu.ui.utils.UIStyleHelper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.ArrayList;

/**
 * Shows all users to a manager, five users at a time.
 */
public final class ManagerUsersController {
    private static final int USERS_PER_PAGE = 5;
    private static final String BLUE = "-app-primary-blue";
    private static final String GRAY = "-app-neutral-button";

    private final Stage stage;
    private final Manager manager;
    private final ArrayList<User> users;
    private final ListView<String> userList = new ListView<>();
    private final Label countLabel = new Label();
    private final Label pageLabel = new Label();
    private final Button previousButton = new Button("\u2190 Previous");
    private final Button nextButton = new Button("Next \u2192");
    private int currentPage;

    private ManagerUsersController(Stage stage, Manager manager) {
        this.stage = stage;
        this.manager = manager;
        users = UserRepository.getInstance().getAllUsers();
    }

    public static Parent getPane(Stage stage, Manager manager) {
        return new ManagerUsersController(stage, manager).buildPane();
    }

    private Parent buildPane() {
        StackPane root = createBackground();
        VBox card = createCard();

        configureUserList();
        card.getChildren().addAll(
                createTitle(),
                createSubtitle(),
                createListHeader(),
                userList,
                createPaginationBar(),
                createBackButton()
        );

        root.getChildren().add(card);
        showCurrentPage();
        return root;
    }

    private Label createTitle() {
        Label title = new Label("All Library Users");
        title.setStyle(
                "-fx-font-size: 24px; -fx-font-weight: bold; "
                        + "-fx-text-fill: -app-heading-text;"
        );
        return title;
    }

    private Label createSubtitle() {
        Label subtitle = new Label(
                "Five users are shown per page to keep the list easy to read"
        );
        subtitle.setStyle(
                "-fx-font-size: 13px; -fx-text-fill: -app-muted-text;"
        );
        return subtitle;
    }

    private HBox createListHeader() {
        Label listTitle = new Label("Registered users");
        listTitle.setStyle(
                "-fx-font-size: 15px; -fx-font-weight: bold; "
                        + "-fx-text-fill: -app-text-secondary;"
        );
        countLabel.setStyle(
                "-fx-font-size: 12px; -fx-text-fill: -app-muted-text;"
        );

        HBox listHeader = new HBox(8, listTitle, countLabel);
        listHeader.setAlignment(Pos.CENTER_LEFT);
        return listHeader;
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
        card.setMaxWidth(820);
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

    private void configureUserList() {
        userList.setPrefHeight(280);
        userList.setPlaceholder(new Label("No users found."));
        userList.setStyle("""
                    -fx-background-radius: 12;
                    -fx-border-radius: 12;
                    -fx-border-color: -app-border;
                    -fx-background-color: -app-surface-alt;
                    -fx-padding: 6;
                """);
    }

    private HBox createPaginationBar() {
        stylePageButton(previousButton, GRAY);
        stylePageButton(nextButton, BLUE);
        previousButton.setOnAction(event -> changePage(-1));
        nextButton.setOnAction(event -> changePage(1));

        pageLabel.setMinWidth(100);
        pageLabel.setAlignment(Pos.CENTER);
        pageLabel.setStyle(
                "-fx-font-size: 13px; -fx-text-fill: -app-text-secondary;"
        );

        HBox paginationBar = new HBox(
                12, previousButton, pageLabel, nextButton
        );
        paginationBar.setAlignment(Pos.CENTER);
        return paginationBar;
    }

    private void stylePageButton(Button button, String color) {
        button.setPrefSize(110, 36);
        button.setStyle(
                "-fx-background-color: " + color + ";"
                        + "-fx-text-fill: white;"
                        + "-fx-font-size: 13px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-background-radius: 10;"
                        + "-fx-cursor: hand;"
        );
    }

    private void changePage(int amount) {
        currentPage += amount;
        showCurrentPage();
    }

    private void showCurrentPage() {
        int pageCount = getPageCount();
        currentPage = Math.max(0, Math.min(currentPage, pageCount - 1));

        // Each page starts after five users from the previous page.
        int start = currentPage * USERS_PER_PAGE;
        int end = Math.min(start + USERS_PER_PAGE, users.size());
        ArrayList<String> rows = new ArrayList<>();

        for (int index = start; index < end; index++) {
            rows.add(formatUser(users.get(index)));
        }

        userList.getItems().setAll(rows);
        countLabel.setText("(" + users.size() + " users)");
        pageLabel.setText("Page " + (currentPage + 1) + " of " + pageCount);
        previousButton.setDisable(currentPage == 0);
        nextButton.setDisable(currentPage == pageCount - 1);
    }

    private int getPageCount() {
        return Math.max(
                1,
                (users.size() + USERS_PER_PAGE - 1) / USERS_PER_PAGE
        );
    }

    private String formatUser(User user) {
        String row = user.getId()
                + " | Name: " + user.getFirstName() + " " + user.getLastName()
                + " | Role: " + user.getUserRole()
                + " | Status: " + (user.isActive() ? "Active" : "Inactive");

        if (user instanceof RegularUser regularUser) {
            row += " | Active Loans: "
                    + regularUser.getBorrowedItems().size();
        }
        return row;
    }

    private Button createBackButton() {
        Button backButton = new Button("\u2190 Back to Manager Dashboard");
        backButton.setStyle("""
                    -fx-background-color: -app-secondary-button;
                    -fx-text-fill: -app-text;
                    -fx-font-size: 13px;
                    -fx-font-weight: bold;
                    -fx-background-radius: 10;
                    -fx-cursor: hand;
                    -fx-padding: 10 18 10 18;
                """);
        backButton.setOnAction(event -> goBack());
        return backButton;
    }

    private void goBack() {
        Scene scene = new Scene(
                ManagerDashboardController.getPane(stage, manager),
                stage.getScene().getWidth(),
                stage.getScene().getHeight()
        );
        UIStyleHelper.switchScene(stage, scene);
    }
}
