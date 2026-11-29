package ir.ac.kntu.ui;

import ir.ac.kntu.Main;
import ir.ac.kntu.ui.controller.LoginController;
import ir.ac.kntu.ui.utils.UIStyleHelper;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MainApp extends Application {

    private static Scene mainScene;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Library Management System - Phase 3 (GUI)");

        Label statusLabel = createStatusLabel();

        mainScene = new Scene(
                createLoadingPane(statusLabel), 700, 700
        );
        UIStyleHelper.prepareScene(mainScene);
        primaryStage.setScene(mainScene);
        primaryStage.show();

        loadDataInBackground(primaryStage);
    }

    private static Label createStatusLabel() {
        Label label = new Label("Loading library data...");
        label.setStyle("-fx-font-size: 13px; -fx-text-fill: -app-muted-text;");
        return label;
    }

    private static void loadDataInBackground(Stage stage) {
        Thread loadingThread = new Thread(() -> {
            Main.loadData();
            Platform.runLater(() -> showWelcomePane(stage));
        }, "library-data-loader");
        loadingThread.setDaemon(true);
        loadingThread.start();
    }

    private static Parent createLoadingPane(Label statusLabel) {
        Label title = new Label("Starting Library System");
        title.setStyle(
                "-fx-font-size: 20px; -fx-font-weight: bold; "
                        + "-fx-text-fill: -app-text;"
        );

        VBox card = new VBox(14, title, statusLabel);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setMaxWidth(420);
        card.setPadding(new Insets(25));
        card.setStyle(
                "-fx-background-color: -app-surface; "
                        + "-fx-background-radius: 10; "
                        + "-fx-border-color: -app-border; "
                        + "-fx-border-radius: 10;"
        );

        StackPane root = new StackPane(card);
        root.setPadding(new Insets(25));
        root.setStyle("-fx-background-color: -app-background;");
        return root;
    }

    private static void showWelcomePane(Stage stage) {
        Parent rootPane = createMainWelcomePane(stage);
        Scene welcomeScene = new Scene(
                rootPane, mainScene.getWidth(), mainScene.getHeight()
        );
        UIStyleHelper.switchScene(stage, welcomeScene);
    }

    private static Parent createMainWelcomePane(Stage stage) {
        StackPane root = UIStyleHelper.createMainContainer();
        VBox contentBox = (VBox) root.getChildren().get(0);

        Label titleLabel = new Label("Welcome to Library Management System");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: -app-text;");

        Button loginButton = UIStyleHelper.createStyledButton("Open Login / Main Menu", "-app-primary-blue", "white");

        loginButton.setOnAction(e -> {
            Scene loginScene = LoginController.getMainPortalScene(stage);
            UIStyleHelper.switchScene(stage, loginScene);
        });

        contentBox.getChildren().addAll(titleLabel, loginButton);
        return root;
    }

    @Override
    public void stop() {
        System.out.println("Saving data in the background... Goodbye!");
        Main.saveDataInBackground();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
