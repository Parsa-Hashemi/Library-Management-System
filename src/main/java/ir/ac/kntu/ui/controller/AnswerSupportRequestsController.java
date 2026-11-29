package ir.ac.kntu.ui.controller;

import ir.ac.kntu.model.message.Department;
import ir.ac.kntu.model.message.Message;
import ir.ac.kntu.model.message.MessageStatus;
import ir.ac.kntu.model.users.staff.Supporter;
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
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.Objects;

public final class AnswerSupportRequestsController {
    private static final String ALL_STATUSES = "All statuses";
    private static final String ALL_DEPARTMENTS = "All departments";
    private static final String SUPPORT_SECTION = "support-section";

    private final Stage stage;
    private final Supporter supporter;
    private final ComboBox<String> statusFilter = new ComboBox<>();
    private final ComboBox<String> departmentFilter = new ComboBox<>();
    private final ListView<String> requestList = new ListView<>();
    private final TextArea replyArea = new TextArea();
    private final Label feedbackLabel = new Label();
    private final ArrayList<Message> shownMessages = new ArrayList<>();

    private AnswerSupportRequestsController(Stage stage, Supporter supporter) {
        this.stage = stage;
        this.supporter = supporter;
    }

    public static Parent getPane(Stage stage, Supporter supporter) {
        return new AnswerSupportRequestsController(
                stage, supporter
        ).buildPane();
    }

    private Parent buildPane() {
        Label title = new Label("Answer Support Requests");
        title.getStyleClass().add("support-title");

        Label subtitle = new Label(
                "Choose a request, write a reply and send your answer."
        );
        subtitle.getStyleClass().add("support-subtitle");

        VBox card = new VBox(
                10,
                title,
                subtitle,
                createFilterSection(),
                createRequestSection(),
                createReplySection(),
                createFooter()
        );
        card.getStyleClass().add("support-card");
        card.setMaxWidth(720);

        StackPane root = new StackPane(card);
        root.getStyleClass().add("support-root");
        root.setPadding(new Insets(15));
        root.getStylesheets().add(Objects.requireNonNull(
                getClass().getResource("/styles/support-messages.css")
        ).toExternalForm());

        refreshRequests();
        return root;
    }

    private VBox createFilterSection() {
        Label sectionTitle = createSectionTitle("Filter requests");

        statusFilter.getItems().addAll(
                ALL_STATUSES,
                MessageStatus.PENDING.name(),
                MessageStatus.ANSWERED.name()
        );
        statusFilter.setValue(MessageStatus.PENDING.name());

        departmentFilter.getItems().add(ALL_DEPARTMENTS);
        for (Department department : supporter.getManagedDepartments()) {
            departmentFilter.getItems().add(formatDepartment(department));
        }
        departmentFilter.setValue(ALL_DEPARTMENTS);

        statusFilter.getStyleClass().add("support-filter");
        departmentFilter.getStyleClass().add("support-filter");
        statusFilter.setOnAction(event -> refreshRequests());
        departmentFilter.setOnAction(event -> refreshRequests());

        HBox filters = new HBox(10, statusFilter, departmentFilter);
        HBox.setHgrow(statusFilter, Priority.ALWAYS);
        HBox.setHgrow(departmentFilter, Priority.ALWAYS);
        statusFilter.setMaxWidth(Double.MAX_VALUE);
        departmentFilter.setMaxWidth(Double.MAX_VALUE);

        VBox section = new VBox(8, sectionTitle, filters);
        section.getStyleClass().add(SUPPORT_SECTION);
        return section;
    }

    private VBox createRequestSection() {
        Label sectionTitle = createSectionTitle("Support requests");
        requestList.setPrefHeight(170);
        requestList.getStyleClass().add("support-list");
        requestList.setPlaceholder(
                new Label("No requests match these filters.")
        );

        VBox section = new VBox(8, sectionTitle, requestList);
        section.getStyleClass().add(SUPPORT_SECTION);
        VBox.setVgrow(requestList, Priority.ALWAYS);
        return section;
    }

    private VBox createReplySection() {
        Label sectionTitle = createSectionTitle("Your reply");
        replyArea.setPromptText("Write your answer here...");
        replyArea.setPrefRowCount(2);
        replyArea.setWrapText(true);
        replyArea.getStyleClass().add("support-text-area");

        feedbackLabel.getStyleClass().add("support-feedback");
        Button answerButton = new Button("Send answer");
        answerButton.getStyleClass().add("support-send-button");
        answerButton.setOnAction(event -> answerSelectedRequest());

        HBox actionRow = new HBox(10, feedbackLabel, answerButton);
        actionRow.setAlignment(Pos.CENTER_RIGHT);
        HBox.setHgrow(feedbackLabel, Priority.ALWAYS);

        VBox section = new VBox(
                8, sectionTitle, replyArea, actionRow
        );
        section.getStyleClass().add(SUPPORT_SECTION);
        return section;
    }

    private HBox createFooter() {
        Button backButton = new Button("\u2190 Back to dashboard");
        backButton.getStyleClass().add("support-back-button");
        backButton.setOnAction(event -> goBack());
        return new HBox(backButton);
    }

    private void refreshRequests() {
        shownMessages.clear();
        for (Message message
                : MessageRepository.getInstance().getValidMessages()) {
            if (supporter.canManage(message.getDepartment())
                    && matchesFilters(message)) {
                shownMessages.add(message);
            }
        }

        requestList.getItems().clear();
        for (Message message : shownMessages) {
            requestList.getItems().add(formatMessage(message));
        }
    }

    private boolean matchesFilters(Message message) {
        boolean statusMatches = ALL_STATUSES.equals(statusFilter.getValue())
                || message.getStatus().name().equals(statusFilter.getValue());
        boolean departmentMatches = ALL_DEPARTMENTS.equals(
                departmentFilter.getValue()
        ) || formatDepartment(message.getDepartment()).equals(
                departmentFilter.getValue()
        );
        return statusMatches && departmentMatches;
    }

    private String formatMessage(Message message) {
        String text = message.getStatus() + "  \u2022  "
                + formatDepartment(message.getDepartment())
                + "  \u2022  " + message.getDate()
                + "\nFrom: " + message.getSenderId()
                + "\n" + message.getContent();

        if (message.getStatus() == MessageStatus.ANSWERED) {
            text += "\nReply: " + message.getReply();
        }
        return text;
    }

    private void answerSelectedRequest() {
        int selectedIndex = requestList.getSelectionModel()
                .getSelectedIndex();
        if (selectedIndex < 0) {
            showFeedback("Please select a request.", false);
            return;
        }

        Message selectedMessage = shownMessages.get(selectedIndex);
        boolean answered = supporter.replyToMessage(
                selectedMessage, replyArea.getText()
        );
        if (!answered) {
            showFeedback("Please write a reply first.", false);
            return;
        }

        replyArea.clear();
        refreshRequests();
        showFeedback("Answer sent successfully.", true);
    }

    private void showFeedback(String text, boolean success) {
        feedbackLabel.setText(text);
        feedbackLabel.getStyleClass().setAll(
                "support-feedback",
                success ? "support-success" : "support-error"
        );
    }

    private void goBack() {
        Scene scene = new Scene(
                SupporterDashboardController.getPane(stage, supporter),
                stage.getScene().getWidth(),
                stage.getScene().getHeight()
        );
        UIStyleHelper.switchScene(stage, scene);
    }

    private static Label createSectionTitle(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("support-section-title");
        return label;
    }

    private static String formatDepartment(Department department) {
        return department.name().replace('_', ' ');
    }
}
