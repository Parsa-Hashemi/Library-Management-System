package ir.ac.kntu.ui.controller;

import ir.ac.kntu.exception.DuplicateDataException;
import ir.ac.kntu.exception.EmptyMessageException;
import ir.ac.kntu.model.message.Department;
import ir.ac.kntu.model.message.Message;
import ir.ac.kntu.model.message.MessageStatus;
import ir.ac.kntu.model.users.regular.RegularUser;
import ir.ac.kntu.repository.MessageRepository;
import ir.ac.kntu.ui.utils.UIStyleHelper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.Objects;

public final class SupportMessagesController {
    private static final String ALL_MESSAGES = "All messages";
    private static final String ANSWERED_ONLY = "Answered only";

    private final Stage stage;
    private final RegularUser regularUser;
    private final ComboBox<Department> departmentBox = new ComboBox<>();
    private final ComboBox<String> filterBox = new ComboBox<>();
    private final TextArea messageArea = new TextArea();
    private final ListView<String> messageList = new ListView<>();
    private final Label feedbackLabel = new Label();
    private final Label countLabel = new Label();
    private final ArrayList<Message> shownMessages = new ArrayList<>();

    private SupportMessagesController(
            Stage stage, RegularUser regularUser
    ) {
        this.stage = stage;
        this.regularUser = regularUser;
    }

    public static Parent getPane(Stage stage, RegularUser regularUser) {
        Parent content = new SupportMessagesController(
                stage, regularUser
        ).buildPane();
        return RegularUserPageLayout.wrap(stage, regularUser, content);
    }

    private Parent buildPane() {
        VBox card = new VBox(14);
        card.getStyleClass().add("support-card");
        card.setMaxWidth(720);
        card.getChildren().addAll(
                createHeader(),
                createComposeSection(),
                createHistorySection(),
                createFooter()
        );

        StackPane root = new StackPane(card);
        root.getStyleClass().add("support-root");
        root.setPadding(new Insets(20));
        root.getStylesheets().add(Objects.requireNonNull(
                SupportMessagesController.class.getResource(
                        "/styles/support-messages.css"
                )
        ).toExternalForm());

        refreshMessages();
        return root;
    }

    private VBox createHeader() {
        Label title = new Label("Support Messages");
        title.getStyleClass().add("support-title");

        Label subtitle = new Label(
                "Send a question and keep track of the support team's reply."
        );
        subtitle.getStyleClass().add("support-subtitle");
        subtitle.setWrapText(true);

        return new VBox(4, title, subtitle);
    }

    private VBox createComposeSection() {
        Label sectionTitle = createSectionTitle("New message");
        Label departmentLabel = createFieldLabel("Department");
        departmentBox.getItems().setAll(Department.values());
        departmentBox.setValue(Department.BOOK_REQUEST);
        departmentBox.getStyleClass().add("support-input");
        departmentBox.setMaxWidth(Double.MAX_VALUE);

        Label messageLabel = createFieldLabel("How can we help?");
        messageArea.setPromptText("Write your message here...");
        messageArea.setPrefRowCount(3);
        messageArea.setWrapText(true);
        messageArea.getStyleClass().add("support-text-area");

        configureFeedback();
        Button sendButton = new Button("Send message");
        sendButton.getStyleClass().add("support-send-button");
        sendButton.setOnAction(event -> sendMessage());

        HBox actionRow = new HBox(12, feedbackLabel, sendButton);
        actionRow.setAlignment(Pos.CENTER_RIGHT);
        HBox.setHgrow(feedbackLabel, Priority.ALWAYS);

        VBox section = new VBox(
                8, sectionTitle, departmentLabel, departmentBox,
                messageLabel, messageArea, actionRow
        );
        section.getStyleClass().add("support-section");
        return section;
    }

    private VBox createHistorySection() {
        Label sectionTitle = createSectionTitle("Your message history");
        countLabel.getStyleClass().add("support-count");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        filterBox.getItems().addAll(ALL_MESSAGES, ANSWERED_ONLY);
        filterBox.setValue(ALL_MESSAGES);
        filterBox.getStyleClass().add("support-filter");
        filterBox.setOnAction(event -> refreshMessages());

        HBox header = new HBox(
                10, sectionTitle, countLabel, spacer, filterBox
        );
        header.setAlignment(Pos.CENTER_LEFT);

        messageList.setPrefHeight(225);
        messageList.getStyleClass().add("support-list");
        messageList.setPlaceholder(createPlaceholder());

        VBox section = new VBox(10, header, messageList);
        section.getStyleClass().add("support-section");
        VBox.setVgrow(messageList, Priority.ALWAYS);
        return section;
    }

    private HBox createFooter() {
        Button backButton = new Button("\u2190 Back to dashboard");
        backButton.getStyleClass().add("support-back-button");
        backButton.setOnAction(event -> goBack());

        Button deleteButton = new Button("Delete selected");
        deleteButton.getStyleClass().add("support-delete-button");
        deleteButton.setOnAction(event -> deleteSelectedMessage());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        return new HBox(10, backButton, spacer, deleteButton);
    }

    private void sendMessage() {
        try {
            regularUser.sendSupportMessage(
                    messageArea.getText().trim(),
                    departmentBox.getValue()
            );
            messageArea.clear();
            filterBox.setValue(ALL_MESSAGES);
            refreshMessages();
            showFeedback("Your message was sent.", true);
        } catch (DuplicateDataException | EmptyMessageException exception) {
            showFeedback(exception.getMessage(), false);
        }
    }

    private void refreshMessages() {
        shownMessages.clear();
        for (Message message
                : MessageRepository.getInstance().getValidMessages()) {
            if (belongsToUser(message) && matchesFilter(message)) {
                shownMessages.add(message);
            }
        }

        messageList.getItems().clear();
        for (Message message : shownMessages) {
            messageList.getItems().add(formatMessage(message));
        }
        countLabel.setText(createCountText(shownMessages.size()));
    }

    private boolean belongsToUser(Message message) {
        return message.getSenderId().equals(regularUser.getId());
    }

    private boolean matchesFilter(Message message) {
        return ALL_MESSAGES.equals(filterBox.getValue())
                || message.getStatus() == MessageStatus.ANSWERED;
    }

    private String formatMessage(Message message) {
        String text = message.getStatus() + "  \u2022  "
                + formatDepartment(message.getDepartment())
                + "  \u2022  " + message.getDate()
                + "\n" + message.getContent();
        if (message.getStatus() == MessageStatus.ANSWERED) {
            text += "\nSupport reply: " + message.getReply();
        } else {
            text += "\nWaiting for a reply";
        }
        return text;
    }

    private static String formatDepartment(Department department) {
        return department.name().replace('_', ' ');
    }

    private void deleteSelectedMessage() {
        int selectedIndex = messageList.getSelectionModel()
                .getSelectedIndex();
        if (selectedIndex < 0) {
            showFeedback("Select a message before deleting it.", false);
            return;
        }
        Message selectedMessage = shownMessages.get(selectedIndex);
        MessageRepository.getInstance().removeMessage(selectedMessage);
        refreshMessages();
        showFeedback("The selected message was deleted.", true);
    }

    private void goBack() {
        Scene scene = new Scene(
                RegularUserDashboardController.getDashboardPane(
                        stage, regularUser
                ),
                stage.getScene().getWidth(),
                stage.getScene().getHeight()
        );
        UIStyleHelper.switchScene(stage, scene);
    }

    private void configureFeedback() {
        feedbackLabel.getStyleClass().add("support-feedback");
        feedbackLabel.setWrapText(true);
        feedbackLabel.setManaged(false);
        feedbackLabel.setVisible(false);
    }

    private void showFeedback(String message, boolean success) {
        feedbackLabel.setText(message);
        feedbackLabel.getStyleClass().setAll(
                "support-feedback",
                success ? "support-success" : "support-error"
        );
        feedbackLabel.setManaged(true);
        feedbackLabel.setVisible(true);
    }

    private static Label createSectionTitle(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("support-section-title");
        return label;
    }

    private static Label createFieldLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("support-field-label");
        return label;
    }

    private static Label createPlaceholder() {
        Label label = new Label("No support messages to show.");
        label.getStyleClass().add("support-placeholder");
        return label;
    }

    private static String createCountText(int count) {
        return count + (count == 1 ? " message" : " messages");
    }
}
