package ir.ac.kntu.ui.controller;

import ir.ac.kntu.model.users.staff.Supporter;
import ir.ac.kntu.ui.utils.UIStyleHelper;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.ArrayList;

public final class RecentLoansController {
    private static final String MUTED_TEXT = "-app-muted-text";
    private static final int REFRESH_DELAY_MILLIS = 600;

    private RecentLoansController() {
    }

    public static Parent getPane(Stage stage, Supporter supporter) {
        StackPane root = UIStyleHelper.createMainContainer();
        VBox card = (VBox) root.getChildren().get(0);
        card.setPrefSize(700, 520);
        card.setMaxSize(700, 520);
        card.setSpacing(16);
        card.setPadding(new Insets(25));

        VBox header = createHeader();
        Label listTitle = createListTitle();
        ListView<String> loanList = createLoanList();
        Label resultLabel = createResultLabel();

        RefreshView refreshView = createRefreshView(
                supporter, loanList, resultLabel
        );
        Button backButton = createButton(
                "\u2190 Back", "-app-secondary-button", "-app-text"
        );

        backButton.setOnAction(event ->
                openDashboard(stage, supporter)
        );

        HBox footer = new HBox(
                10, refreshView.refreshButton(), backButton
        );
        card.getChildren().addAll(
                header, listTitle,
                loanList, resultLabel,
                refreshView.progressBox(), footer
        );

        return root;
    }

    private static VBox createHeader() {
        Label title = new Label("Recent Library Loans");
        title.setStyle(
                "-fx-font-size: 24px; -fx-font-weight: bold; "
                        + "-fx-text-fill: -app-heading-text;"
        );

        Label subtitle = new Label(
                "The ten most recent loans, ordered by due date"
        );
        subtitle.setStyle(
                "-fx-font-size: 13px; -fx-text-fill: "
                        + MUTED_TEXT + ";"
        );
        return new VBox(4, title, subtitle);
    }

    private static Label createListTitle() {
        Label listTitle = new Label("Loan History");
        listTitle.setStyle(
                "-fx-font-size: 15px; -fx-font-weight: bold; "
                        + "-fx-text-fill: -app-text-secondary;"
        );
        return listTitle;
    }

    private static ListView<String> createLoanList() {
        ListView<String> loanList = new ListView<>();
        loanList.setPlaceholder(new Label("No recent loans found."));
        loanList.setStyle("""
                    -fx-background-radius: 12;
                    -fx-border-radius: 12;
                    -fx-border-color: -app-border;
                    -fx-background-color: -app-surface-alt;
                    -fx-padding: 6;
                """);
        VBox.setVgrow(loanList, Priority.ALWAYS);
        return loanList;
    }

    private static Label createResultLabel() {
        Label resultLabel = new Label();
        resultLabel.setStyle(
                "-fx-font-size: 12px; -fx-text-fill: "
                        + MUTED_TEXT + ";"
        );
        return resultLabel;
    }

    private static RefreshView createRefreshView(
            Supporter supporter, ListView<String> loanList,
            Label resultLabel
    ) {
        ProgressBar progressBar = new ProgressBar(0);
        progressBar.setMaxWidth(Double.MAX_VALUE);
        Label progressLabel = new Label("Preparing loan history...");
        progressLabel.setStyle(
                "-fx-font-size: 12px; -fx-text-fill: -app-secondary-text-alt;"
        );
        Button refreshButton = createButton(
                "Refresh", "-app-primary-green", "white"
        );
        VBox progressBox = createProgressBox(
                progressBar, progressLabel
        );

        RefreshView view = new RefreshView(
                loanList, resultLabel, progressBar,
                progressLabel, refreshButton, progressBox
        );
        refreshButton.setOnAction(event ->
                startLoanRefresh(view, supporter)
        );
        startLoanRefresh(view, supporter);
        return view;
    }

    private static void startLoanRefresh(
            RefreshView view, Supporter supporter
    ) {
        Task<ArrayList<String>> task = createLoansTask(supporter);
        view.progressBar().progressProperty().bind(
                task.progressProperty()
        );
        view.progressLabel().textProperty().bind(
                task.messageProperty()
        );
        view.refreshButton().setDisable(true);

        task.setOnSucceeded(event -> {
            showLoans(
                    task.getValue(), view.loanList(), view.resultLabel()
            );
            finishProgress(view, "Loan history updated successfully.");
        });
        task.setOnFailed(event -> finishProgress(
                view, "The loan history could not be updated."
        ));

        Thread thread = new Thread(task, "recent-loans-loader");
        thread.setDaemon(true);
        thread.start();
    }

    private static Task<ArrayList<String>> createLoansTask(
            Supporter supporter
    ) {
        return new Task<>() {
            @Override
            protected ArrayList<String> call()
                    throws InterruptedException {
                updateMessage("Loading recent loans...");
                updateProgress(0, 2);
                ArrayList<String> loans =
                        supporter.viewRecentLoansHistory();
                Thread.sleep(REFRESH_DELAY_MILLIS);

                updateMessage("Preparing the loan list...");
                updateProgress(1, 2);
                Thread.sleep(REFRESH_DELAY_MILLIS);
                updateProgress(2, 2);
                return loans;
            }
        };
    }

    private static void showLoans(
            ArrayList<String> loans,
            ListView<String> loanList,
            Label resultLabel
    ) {
        loanList.getItems().clear();

        for (String loan : loans) {
            String[] details = loan.split(",");
            String row = "Item ID: " + details[0]
                    + "     User ID: " + details[1]
                    + "     Due date: " + details[2];
            loanList.getItems().add(row);
        }

        resultLabel.setText(loans.size() + " loan(s) shown");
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
        Label heading = new Label("PROCESSING STATUS");
        heading.setStyle(
                "-fx-font-size: 11px; -fx-font-weight: bold; "
                        + "-fx-text-fill: " + MUTED_TEXT + ";"
        );
        VBox box = new VBox(7, heading, progressBar, progressLabel);
        box.setPadding(new Insets(14));
        box.setStyle(
                "-fx-background-color: -app-surface-alt; "
                        + "-fx-background-radius: 10;"
        );
        return box;
    }

    private static Button createButton(
            String text, String background, String textColor
    ) {
        Button button = new Button(text);
        button.setStyle(
                "-fx-background-color: " + background + "; "
                        + "-fx-text-fill: " + textColor + "; "
                        + "-fx-font-size: 13px; "
                        + "-fx-font-weight: bold; "
                        + "-fx-background-radius: 10; "
                        + "-fx-cursor: hand; "
                        + "-fx-padding: 10 18 10 18;"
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

    private record RefreshView(
            ListView<String> loanList, Label resultLabel,
            ProgressBar progressBar, Label progressLabel,
            Button refreshButton, VBox progressBox
    ) {
    }
}
