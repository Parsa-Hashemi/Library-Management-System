package ir.ac.kntu.ui.controller;

import ir.ac.kntu.ui.utils.UIStyleHelper;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public final class LoginController {
    private static final String WHITE = "white";

    private LoginController() {
    }

    public static Scene getMainPortalScene(Stage stage) {
        StackPane root = UIStyleHelper.createMainContainer();
        VBox contentBox = (VBox) root.getChildren().get(0);

        Label titleLabel = new Label("Library Management System");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: -app-text;");

        Label subtitleLabel = new Label("Please select your portal:");
        subtitleLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: -app-muted-text;");

        Button userButton = UIStyleHelper.createStyledButton("Regular User Portal (Login / Register)", "-app-primary-blue", WHITE);
        Button staffButton = UIStyleHelper.createStyledButton("Staff Portal (Manager / Supporter)", "-app-primary-green", WHITE);
        Button sellerButton = UIStyleHelper.createStyledButton("Seller Portal", "-app-primary-orange", WHITE);

        userButton.setOnAction(e -> {
            Scene scene = new Scene(RegularUserLoginController.getLoginPane(stage), stage.getScene().getWidth(), stage.getScene().getHeight());
            UIStyleHelper.switchScene(stage, scene);
        });

        staffButton.setOnAction(e -> {
            Scene scene = new Scene(StaffLoginController.getStaffLoginPane(stage), stage.getScene().getWidth(), stage.getScene().getHeight());
            UIStyleHelper.switchScene(stage, scene);
        });

        sellerButton.setOnAction(event -> {
            Scene scene = new Scene(
                    SellerLoginController.getLoginPane(stage),
                    stage.getScene().getWidth(),
                    stage.getScene().getHeight()
            );
            UIStyleHelper.switchScene(stage, scene);
        });

        contentBox.getChildren().addAll(titleLabel, subtitleLabel, userButton, staffButton, sellerButton);

        double width = stage.getScene() == null
                ? 650 : stage.getScene().getWidth();
        double height = stage.getScene() == null
                ? 450 : stage.getScene().getHeight();
        return new Scene(root, width, height);
    }

}
