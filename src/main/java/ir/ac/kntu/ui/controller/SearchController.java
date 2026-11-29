package ir.ac.kntu.ui.controller;

import ir.ac.kntu.model.users.regular.RegularUser;
import ir.ac.kntu.ui.utils.UIStyleHelper;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.ArrayList;

public class SearchController {
    private static final String WHITE = "white";
    private static final int SEARCH_STEP_DELAY_MILLIS = 400;

    public static Parent getSearchMenuPane(Stage stage, RegularUser regularUser) {
        StackPane root = UIStyleHelper.createMainContainer();
        VBox contentBox = (VBox) root.getChildren().get(0);
        contentBox.setSpacing(12);
        Label title = new Label("Search Items Menu");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; "
                + "-fx-text-fill: -app-text;");
        Button simpleSearchButton = UIStyleHelper.createStyledButton(
                "1. Simple Search", "-app-primary-blue", WHITE
        );
        Button advancedSearchButton = UIStyleHelper.createStyledButton(
                "2. Advanced Search", "-app-primary-blue", WHITE
        );
        Button backButton = UIStyleHelper.createStyledButton(
                "Back to Dashboard", "-app-neutral-button", WHITE
        );
        simpleSearchButton.setOnAction(event -> {
            Scene scene = new Scene(
                    getSimpleSearchPane(stage, regularUser),
                    stage.getScene().getWidth(),
                    stage.getScene().getHeight()
            );
            UIStyleHelper.switchScene(stage, scene);
        });
        advancedSearchButton.setOnAction(event -> {
            Scene scene = new Scene(
                    getAdvancedSearchPane(stage, regularUser),
                    stage.getScene().getWidth(),
                    stage.getScene().getHeight()
            );
            UIStyleHelper.switchScene(stage, scene);
        });
        backButton.setOnAction(event -> {
            Scene scene = new Scene(
                    RegularUserDashboardController.getDashboardPane(
                            stage, regularUser
                    ),
                    stage.getScene().getWidth(),
                    stage.getScene().getHeight()
            );
            UIStyleHelper.switchScene(stage, scene);
        });

        contentBox.getChildren().addAll(
                title, simpleSearchButton, advancedSearchButton, backButton
        );
        return RegularUserPageLayout.wrap(stage, regularUser, root);
    }

    private static Parent getSimpleSearchPane(
            Stage stage, RegularUser regularUser
    ) {
        StackPane root = UIStyleHelper.createMainContainer();

        VBox card = new VBox(16);
        card.setMaxWidth(700);
        card.setPadding(new Insets(25));
        card.setStyle("""
                    -fx-background-color: -app-surface;
                    -fx-background-radius: 18;
                    -fx-effect: dropshadow(
                        gaussian, rgba(0,0,0,0.12), 18, 0.2, 0, 4
                    );
                """);

        Label title = new Label("Search Library Items");
        title.setStyle(
                "-fx-font-size: 24px; -fx-font-weight: bold; "
                        + "-fx-text-fill: -app-heading-text;"
        );

        Label subtitle = new Label(
                "Find books, magazines, ebooks and audiobooks"
        );
        subtitle.setStyle(
                "-fx-font-size: 13px; -fx-text-fill: -app-muted-text;"
        );

        TextField keywordField = new TextField();
        keywordField.setPromptText("Search by title, keyword, author...");
        keywordField.setPrefHeight(42);
        keywordField.setStyle("""
                    -fx-background-radius: 10;
                    -fx-border-radius: 10;
                    -fx-border-color: -app-border;
                    -fx-border-width: 1.2;
                    -fx-font-size: 14px;
                    -fx-padding: 0 12 0 12;
                """);

        Button searchButton = new Button("Search");
        searchButton.setPrefHeight(42);
        searchButton.setPrefWidth(120);
        searchButton.setStyle("""
                    -fx-background-color: -app-primary-green;
                    -fx-text-fill: white;
                    -fx-font-size: 14px;
                    -fx-font-weight: bold;
                    -fx-background-radius: 10;
                    -fx-cursor: hand;
                """);

        HBox searchBar = new HBox(10, keywordField, searchButton);
        HBox.setHgrow(keywordField, Priority.ALWAYS);

        ProgressBar searchProgress = new ProgressBar(0);
        searchProgress.setMaxWidth(Double.MAX_VALUE);
        searchProgress.setManaged(false);
        searchProgress.setVisible(false);

        Label resultsLabel = new Label("Results");
        resultsLabel.setStyle(
                "-fx-font-size: 15px; -fx-font-weight: bold; "
                        + "-fx-text-fill: -app-text-secondary;"
        );

        ListView<String> resultList = new ListView<>();
        resultList.setPrefHeight(280);
        resultList.setPlaceholder(
                new Label("No results yet. Start searching...")
        );
        resultList.setStyle("""
                    -fx-background-radius: 12;
                    -fx-border-radius: 12;
                    -fx-border-color: -app-border;
                    -fx-background-color: -app-surface-alt;
                    -fx-padding: 6;
                """);

        searchButton.setOnAction(event -> {
            String keyword = keywordField.getText().trim().toLowerCase();
            Task<ArrayList<String>> searchTask = new Task<>() {
                @Override
                protected ArrayList<String> call()
                        throws InterruptedException {
                    updateProgress(0, 2);
                    Thread.sleep(SEARCH_STEP_DELAY_MILLIS);
                    ArrayList<String> foundItems =
                            regularUser.simpleSearch(keyword);
                    updateProgress(1, 2);
                    Thread.sleep(SEARCH_STEP_DELAY_MILLIS);
                    updateProgress(2, 2);
                    return foundItems;
                }
            };
            searchProgress.progressProperty().bind(
                    searchTask.progressProperty()
            );
            setSearchRunning(searchProgress, searchButton, true);

            searchTask.setOnSucceeded(done -> {
                ArrayList<String> foundItems = searchTask.getValue();
                resultList.getItems().setAll(foundItems);
                setSearchRunning(searchProgress, searchButton, false);
            });
            searchTask.setOnFailed(failed -> {
                resultList.getItems().clear();
                resultList.setPlaceholder(
                        new Label(
                                "Error: "
                                        + searchTask.getException().getMessage()
                        )
                );
                setSearchRunning(searchProgress, searchButton, false);
            });

            Thread searchThread = new Thread(
                    searchTask, "simple-search-thread"
            );
            searchThread.setDaemon(true);
            searchThread.start();
        });

        keywordField.setOnAction(event -> searchButton.fire());

        Button backButton = new Button("\u2190 Back");
        backButton.setStyle("""
                    -fx-background-color: -app-secondary-button;
                    -fx-text-fill: -app-text;
                    -fx-font-size: 13px;
                    -fx-font-weight: bold;
                    -fx-background-radius: 10;
                    -fx-cursor: hand;
                    -fx-padding: 10 18 10 18;
                """);

        backButton.setOnAction(event -> {
            Scene scene = new Scene(
                    getSearchMenuPane(stage, regularUser),
                    stage.getScene().getWidth(),
                    stage.getScene().getHeight()
            );
            UIStyleHelper.switchScene(stage, scene);
        });

        HBox footer = new HBox(backButton);
        card.getChildren().addAll(
                title,
                subtitle,
                searchBar,
                searchProgress,
                resultsLabel,
                resultList,
                footer
        );

        root.getChildren().add(card);
        return RegularUserPageLayout.wrap(stage, regularUser, root);
    }

    private static void setSearchRunning(
            ProgressBar progressBar, Button button, boolean running
    ) {
        if (!running) {
            progressBar.progressProperty().unbind();
            //100%
            progressBar.setProgress(1);
        }
        progressBar.setManaged(running);
        progressBar.setVisible(running);
        button.setDisable(running);
    }

    private static Parent getAdvancedSearchPane(Stage stage, RegularUser regularUser) {
        return AdvancedSearchController.getPane(stage, regularUser);
    }
}
