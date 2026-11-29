package ir.ac.kntu.ui.controller;

import ir.ac.kntu.exception.DataNotFoundException;
import ir.ac.kntu.exception.InvalidInputException;
import ir.ac.kntu.model.users.regular.RegularUser;
import ir.ac.kntu.service.search.SearchCriteria;
import ir.ac.kntu.ui.utils.UIStyleHelper;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.Objects;

public final class AdvancedSearchController {
    private static final String EMPTY_RESULTS =
            "Change the search text or filters to see results.";
    private static final String ZERO_RESULTS = "0 items";

    private final Stage stage;
    private final RegularUser regularUser;
    private final AdvancedSearchFilterForm filterForm =
            new AdvancedSearchFilterForm();
    private final Label messageLabel = new Label();
    private final Label resultCountLabel = new Label(ZERO_RESULTS);
    private final ListView<String> results = new ListView<>();
    private final ProgressBar searchProgress = new ProgressBar();

    private Task<ArrayList<String>> currentSearchTask;
    private boolean clearingForm;

    private AdvancedSearchController(Stage stage, RegularUser regularUser) {
        this.stage = stage;
        this.regularUser = regularUser;
    }

    public static Parent getPane(Stage stage, RegularUser regularUser) {
        Parent content = new AdvancedSearchController(
                stage, regularUser
        ).buildPane();
        return RegularUserPageLayout.wrap(stage, regularUser, content);
    }

    private Parent buildPane() {
        VBox shell = new VBox(16, createHeader(), createWorkspace());
        shell.getStyleClass().add("advanced-search-shell");
        shell.setMaxWidth(1_050);
        shell.setMaxHeight(650);
        VBox.setVgrow(shell.getChildren().get(1), Priority.ALWAYS);

        StackPane root = new StackPane(shell);
        root.getStyleClass().add("advanced-search-root");
        root.setPadding(new Insets(20));
        root.getStylesheets().add(Objects.requireNonNull(
                AdvancedSearchController.class.getResource(
                        "/styles/advanced-search.css"
                )
        ).toExternalForm());

        filterForm.setOnChange(this::requestSearch);
        requestSearch();
        return root;
    }

    private HBox createHeader() {
        Label title = new Label("Advanced Search");
        title.getStyleClass().add("advanced-search-title");

        Label subtitle = new Label(
                "Results update while you type. Searching happens "
                        + "in a background thread."
        );
        subtitle.getStyleClass().add("advanced-search-subtitle");
        VBox heading = new VBox(4, title, subtitle);
        HBox.setHgrow(heading, Priority.ALWAYS);

        Button backButton = new Button("Back");
        backButton.getStyleClass().add("advanced-search-secondary-button");
        backButton.setOnAction(event -> goBack());

        HBox header = new HBox(16, heading, backButton);
        header.setAlignment(Pos.CENTER_LEFT);
        return header;
    }

    private HBox createWorkspace() {
        VBox filtersPanel = createFiltersPanel();
        VBox resultsPanel = createResultsPanel();
        filtersPanel.setPrefWidth(510);
        resultsPanel.setPrefWidth(450);
        filtersPanel.setMinWidth(0);
        resultsPanel.setMinWidth(0);
        HBox.setHgrow(filtersPanel, Priority.ALWAYS);
        HBox.setHgrow(resultsPanel, Priority.ALWAYS);

        HBox workspace = new HBox(16, filtersPanel, resultsPanel);
        VBox.setVgrow(workspace, Priority.ALWAYS);
        return workspace;
    }

    private VBox createFiltersPanel() {
        Label title = createSectionTitle("Search filters");
        Label hint = createHint(
                "Type a title or use the optional filters below."
        );
        GridPane fields = filterForm.createGrid();

        configureMessage();
        Button clearButton = new Button("Clear filters");
        clearButton.getStyleClass().add("advanced-search-secondary-button");
        clearButton.setOnAction(event -> clearSearch());

        VBox panel = new VBox(
                10,
                title,
                hint,
                filterForm.getModeHintLabel(),
                fields,
                messageLabel,
                clearButton
        );
        panel.getStyleClass().add("advanced-search-panel");
        VBox.setVgrow(fields, Priority.ALWAYS);
        return panel;
    }

    private VBox createResultsPanel() {
        Label title = createSectionTitle("Search results");
        resultCountLabel.getStyleClass().add("advanced-search-count");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(10, title, spacer, resultCountLabel);
        header.setAlignment(Pos.CENTER_LEFT);

        results.getStyleClass().add("advanced-search-results");
        results.setPlaceholder(createPlaceholder(EMPTY_RESULTS));
        VBox.setVgrow(results, Priority.ALWAYS);

        searchProgress.setProgress(ProgressBar.INDETERMINATE_PROGRESS);
        searchProgress.setMaxWidth(Double.MAX_VALUE);
        setSearchRunning(false);

        VBox panel = new VBox(10, header, searchProgress, results);
        panel.getStyleClass().add("advanced-search-panel");
        return panel;
    }

    private void requestSearch() {
        if (clearingForm) {
            return;
        }
        cancelCurrentSearch();
        try {
            hideMessage();
            startSearch(filterForm.readCriteria());
        } catch (InvalidInputException exception) {
            showInvalidInput(exception.getMessage());
        }
    }

    private void startSearch(SearchCriteria criteria) {
        // Task runs the repository search without blocking JavaFX controls.
        Task<ArrayList<String>> searchTask = new Task<>() {
            @Override
            protected ArrayList<String> call() {
                try {
                    return regularUser.advancedSearch(criteria);
                } catch (DataNotFoundException exception) {
                    return new ArrayList<>();
                }
            }
        };
        currentSearchTask = searchTask;
        setSearchRunning(true);

        searchTask.setOnSucceeded(event -> showResults(searchTask));
        searchTask.setOnFailed(event -> showSearchError(searchTask));
        searchTask.setOnCancelled(event -> finishSearch(searchTask));

        Thread thread = new Thread(searchTask, "advanced-search-thread");
        thread.setDaemon(true);
        thread.start();
    }

    private void showResults(Task<ArrayList<String>> searchTask) {
        // A slower, cancelled search must not replace newer results.
        if (!searchTask.equals(currentSearchTask)) {
            return;
        }
        ArrayList<String> foundItems = searchTask.getValue();
        results.getItems().setAll(foundItems);
        resultCountLabel.setText(createResultCount(foundItems.size()));
        results.setPlaceholder(createPlaceholder(
                foundItems.isEmpty() ? "No items match your search."
                        : EMPTY_RESULTS
        ));
        finishSearch(searchTask);
    }

    private void showSearchError(Task<ArrayList<String>> searchTask) {
        if (!searchTask.equals(currentSearchTask)) {
            return;
        }
        Throwable exception = searchTask.getException();
        String message = exception == null
                ? "Search failed."
                : exception.getMessage();
        showInvalidInput(message);
        finishSearch(searchTask);
    }

    private void finishSearch(Task<ArrayList<String>> searchTask) {
        if (searchTask.equals(currentSearchTask)) {
            currentSearchTask = null;
            setSearchRunning(false);
        }
    }

    private void cancelCurrentSearch() {
        if (currentSearchTask != null) {
            currentSearchTask.cancel();
            currentSearchTask = null;
        }
        setSearchRunning(false);
    }

    private void showInvalidInput(String message) {
        results.getItems().clear();
        resultCountLabel.setText(ZERO_RESULTS);
        results.setPlaceholder(createPlaceholder(EMPTY_RESULTS));
        showMessage(message);
    }

    private void clearSearch() {
        cancelCurrentSearch();
        clearingForm = true;
        filterForm.clear();
        clearingForm = false;
        hideMessage();
        requestSearch();
    }

    private void setSearchRunning(boolean running) {
        searchProgress.setManaged(running);
        searchProgress.setVisible(running);
    }

    private void configureMessage() {
        messageLabel.getStyleClass().add("advanced-search-message");
        messageLabel.setWrapText(true);
        hideMessage();
    }

    private void goBack() {
        cancelCurrentSearch();
        Scene scene = new Scene(
                SearchController.getSearchMenuPane(stage, regularUser),
                stage.getScene().getWidth(),
                stage.getScene().getHeight()
        );
        UIStyleHelper.switchScene(stage, scene);
    }

    private void showMessage(String message) {
        messageLabel.setText(message);
        messageLabel.setManaged(true);
        messageLabel.setVisible(true);
    }

    private void hideMessage() {
        messageLabel.setText("");
        messageLabel.setManaged(false);
        messageLabel.setVisible(false);
    }

    private static Label createSectionTitle(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("advanced-search-section-title");
        return label;
    }

    private static Label createHint(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("advanced-search-subtitle");
        label.setWrapText(true);
        return label;
    }

    private static Label createPlaceholder(String message) {
        Label placeholder = new Label(message);
        placeholder.getStyleClass().add("advanced-search-placeholder");
        placeholder.setWrapText(true);
        return placeholder;
    }

    private static String createResultCount(int count) {
        return count + (count == 1 ? " item" : " items");
    }
}
