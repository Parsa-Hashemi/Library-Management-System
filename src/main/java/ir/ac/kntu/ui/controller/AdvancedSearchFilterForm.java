package ir.ac.kntu.ui.controller;

import ir.ac.kntu.exception.InvalidInputException;
import ir.ac.kntu.model.items.Category;
import ir.ac.kntu.model.items.PublicationFrequency;
import ir.ac.kntu.model.items.digitalresource.AudioBookFormat;
import ir.ac.kntu.model.items.digitalresource.EbookFormat;
import ir.ac.kntu.service.search.SearchCriteria;
import ir.ac.kntu.ui.utils.Validator;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

public final class AdvancedSearchFilterForm {
    private static final int ALL_ITEMS = 1;
    private static final int BOOK = 2;
    private static final int MAGAZINE = 3;
    private static final int EBOOK = 4;
    private static final int AUDIOBOOK = 5;
    private static final String MINIMUM_PAGES = "Minimum pages";
    private static final String MAXIMUM_PAGES = "Maximum pages";

    private final ComboBox<String> typeCombo = new ComboBox<>();
    private final ComboBox<String> categoryCombo = new ComboBox<>();
    private final ComboBox<String> frequencyCombo = new ComboBox<>();
    private final ComboBox<String> formatCombo = new ComboBox<>();
    private final TextField keywordField = createTextField(
            "Type a title..."
    );
    private final TextField minYearField = createTextField("From");
    private final TextField maxYearField = createTextField("To");
    private final TextField minValueField = createTextField(MINIMUM_PAGES);
    private final TextField maxValueField = createTextField(MAXIMUM_PAGES);
    private final TextField authorField = createTextField("Author name");
    private final TextField narratorField = createTextField("Narrator name");
    private final Label modeHintLabel = new Label();

    private VBox typeGroup;
    private VBox keywordGroup;
    private VBox categoryGroup;
    private VBox minYearGroup;
    private VBox maxYearGroup;
    private VBox minValueGroup;
    private VBox maxValueGroup;
    private VBox authorGroup;
    private VBox frequencyGroup;
    private VBox formatGroup;
    private VBox narratorGroup;
    private Label minValueLabel;
    private Label maxValueLabel;

    public AdvancedSearchFilterForm() {
        configureControls();
    }

    public Label getModeHintLabel() {
        modeHintLabel.getStyleClass().add("advanced-search-mode-hint");
        modeHintLabel.setWrapText(true);
        return modeHintLabel;
    }

    public GridPane createGrid() {
        GridPane grid = new GridPane();
        grid.getStyleClass().add("advanced-search-form");
        grid.setHgap(12);
        grid.setVgap(10);
        grid.getColumnConstraints().addAll(createColumn(), createColumn());
        createGroups();
        addGroups(grid);
        updateFilterMode(ALL_ITEMS);
        return grid;
    }

    public void setOnChange(Runnable searchAction) {
        // Each typed character requests a fresh real-time search.
        for (TextField field : getTextFields()) {
            field.textProperty().addListener(
                    (observable, oldValue, newValue) -> searchAction.run()
            );
        }
        typeCombo.valueProperty().addListener(
                (observable, oldValue, newValue) -> {
                    updateFilterMode(
                            typeCombo.getSelectionModel()
                                    .getSelectedIndex() + 1
                    );
                    searchAction.run();
                }
        );
        addComboListener(categoryCombo, searchAction);
        addComboListener(frequencyCombo, searchAction);
        addComboListener(formatCombo, searchAction);
    }

    public SearchCriteria readCriteria() {
        int typeChoice =
                typeCombo.getSelectionModel().getSelectedIndex() + 1;
        if (typeChoice < ALL_ITEMS || typeChoice > AUDIOBOOK) {
            throw new InvalidInputException(
                    "Please select a valid item type."
            );
        }
        if (typeChoice == ALL_ITEMS) {
            return createAllItemsCriteria();
        }
        return createSpecificCriteria(typeChoice);
    }

    public void clear() {
        typeCombo.getSelectionModel().selectFirst();
        categoryCombo.getSelectionModel().clearSelection();
        frequencyCombo.getSelectionModel().clearSelection();
        formatCombo.getSelectionModel().clearSelection();
        for (TextField field : getTextFields()) {
            field.clear();
        }
        updateFilterMode(ALL_ITEMS);
    }

    private void configureControls() {
        typeCombo.getItems().addAll(
                "All item types",
                "Books",
                "Magazines",
                "Ebooks",
                "Audiobooks"
        );
        typeCombo.getSelectionModel().selectFirst();
        categoryCombo.getItems().addAll(getEnumNames(Category.values()));
        frequencyCombo.getItems().addAll(
                getEnumNames(PublicationFrequency.values())
        );
        configureCombo(typeCombo, "Select an item type");
        configureCombo(categoryCombo, "Any category");
        configureCombo(frequencyCombo, "Any frequency");
        configureCombo(formatCombo, "Any format");
        for (TextField field : getTextFields()) {
            field.getStyleClass().add("advanced-search-input");
            field.setMaxWidth(Double.MAX_VALUE);
        }
    }

    private void createGroups() {
        keywordGroup = createFieldGroup("Title", keywordField);
        typeGroup = createFieldGroup("Item type", typeCombo);
        categoryGroup = createFieldGroup("Category", categoryCombo);
        minYearGroup = createFieldGroup("Published from", minYearField);
        maxYearGroup = createFieldGroup("Published to", maxYearField);
        minValueGroup = createFieldGroup(MINIMUM_PAGES, minValueField);
        maxValueGroup = createFieldGroup(MAXIMUM_PAGES, maxValueField);
        minValueLabel = (Label) minValueGroup.getChildren().get(0);
        maxValueLabel = (Label) maxValueGroup.getChildren().get(0);
        authorGroup = createFieldGroup("Author", authorField);
        frequencyGroup = createFieldGroup(
                "Publication frequency", frequencyCombo
        );
        formatGroup = createFieldGroup("File format", formatCombo);
        narratorGroup = createFieldGroup("Narrator", narratorField);
    }

    private void addGroups(GridPane grid) {
        grid.add(keywordGroup, 0, 0, 2, 1);
        grid.add(typeGroup, 0, 1);
        grid.add(categoryGroup, 1, 1);
        grid.add(minYearGroup, 0, 2);
        grid.add(maxYearGroup, 1, 2);
        grid.add(minValueGroup, 0, 3);
        grid.add(maxValueGroup, 1, 3);
        grid.add(authorGroup, 0, 4);
        grid.add(frequencyGroup, 1, 4);
        grid.add(formatGroup, 0, 4);
        grid.add(narratorGroup, 1, 4);
    }

    private void updateFilterMode(int typeChoice) {
        if (typeGroup == null) {
            return;
        }
        boolean hasSpecificType = typeChoice >= BOOK
                && typeChoice <= AUDIOBOOK;
        setCommonFiltersVisible(hasSpecificType);
        setGroupVisible(authorGroup, usesAuthor(typeChoice));
        setGroupVisible(frequencyGroup, typeChoice == MAGAZINE);
        setGroupVisible(formatGroup, usesFormat(typeChoice));
        setGroupVisible(narratorGroup, typeChoice == AUDIOBOOK);
        GridPane.setColumnSpan(typeGroup, hasSpecificType ? 1 : 2);
        updateRangeLabels(typeChoice);
        updateFormatOptions(typeChoice);
        modeHintLabel.setText(getModeHint(typeChoice));
    }

    private void setCommonFiltersVisible(boolean visible) {
        setGroupVisible(categoryGroup, visible);
        setGroupVisible(minYearGroup, visible);
        setGroupVisible(maxYearGroup, visible);
        setGroupVisible(minValueGroup, visible);
        setGroupVisible(maxValueGroup, visible);
    }

    private void updateRangeLabels(int typeChoice) {
        boolean usesDuration = typeChoice == AUDIOBOOK;
        String unit = usesDuration ? "duration (minutes)" : "pages";
        minValueLabel.setText("Minimum " + unit);
        maxValueLabel.setText("Maximum " + unit);
        minValueField.setPromptText(
                usesDuration ? "Minimum minutes" : MINIMUM_PAGES
        );
        maxValueField.setPromptText(
                usesDuration ? "Maximum minutes" : MAXIMUM_PAGES
        );
    }

    private void updateFormatOptions(int typeChoice) {
        String selectedFormat = formatCombo.getValue();
        formatCombo.getItems().clear();
        if (typeChoice == EBOOK) {
            formatCombo.getItems().addAll(
                    getEnumNames(EbookFormat.values())
            );
        } else if (typeChoice == AUDIOBOOK) {
            formatCombo.getItems().addAll(
                    getEnumNames(AudioBookFormat.values())
            );
        }
        if (formatCombo.getItems().contains(selectedFormat)) {
            formatCombo.setValue(selectedFormat);
        } else {
            formatCombo.getSelectionModel().clearSelection();
        }
    }

    private SearchCriteria createSpecificCriteria(int typeChoice) {
        int minYear = parseOptionalInteger(
                minYearField, "Minimum publication year"
        );
        int maxYear = parseOptionalInteger(
                maxYearField, "Maximum publication year"
        );
        int minValue = parseOptionalInteger(
                minValueField, "Minimum pages or duration"
        );
        int maxValue = parseOptionalInteger(
                maxValueField, "Maximum pages or duration"
        );
        validateRanges(minYear, maxYear, minValue, maxValue);
        SearchCriteria criteria = new SearchCriteria(
                typeChoice,
                getComboValue(categoryCombo),
                minYear,
                maxYear,
                minValue,
                maxValue,
                usesAuthor(typeChoice) ? authorField.getText().trim() : "",
                typeChoice == MAGAZINE
                        ? getComboValue(frequencyCombo) : "",
                usesFormat(typeChoice) ? getComboValue(formatCombo) : "",
                typeChoice == AUDIOBOOK
                        ? narratorField.getText().trim() : ""
        );
        criteria.setKeyword(keywordField.getText().trim());
        return criteria;
    }

    private void validateRanges(
            int minYear, int maxYear, int minValue, int maxValue
    ) {
        validateIndividualRanges(minYear, maxYear, minValue, maxValue);
        if (minYear != -1 && maxYear != -1 && minYear > maxYear) {
            throw new InvalidInputException(
                    "Minimum year cannot be greater than maximum year."
            );
        }
        if (minValue != -1 && maxValue != -1 && minValue > maxValue) {
            throw new InvalidInputException(
                    "Minimum pages or duration cannot exceed the maximum."
            );
        }
    }

    private void validateIndividualRanges(
            int minYear, int maxYear, int minValue, int maxValue
    ) {
        boolean invalidYear =
                minYear != -1 && !Validator.isValidPublishYear(minYear)
                || maxYear != -1 && !Validator.isValidPublishYear(maxYear);
        if (invalidYear) {
            throw new InvalidInputException(
                    "Publication years must be between 1450 and this year."
            );
        }
        boolean invalidValue =
                minValue != -1 && !Validator.isValidCount(minValue)
                || maxValue != -1 && !Validator.isValidCount(maxValue);
        if (invalidValue) {
            throw new InvalidInputException(
                    "Pages and duration cannot be negative."
            );
        }
    }

    private static int parseOptionalInteger(
            TextField field, String label
    ) {
        String value = field.getText().trim();
        if (value.isEmpty()) {
            return -1;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            throw new InvalidInputException(
                    label + " must be a whole number."
            );
        }
    }

    private SearchCriteria createAllItemsCriteria() {
        SearchCriteria criteria = new SearchCriteria(
                ALL_ITEMS,
                "",
                -1,
                -1,
                -1,
                -1,
                "",
                "",
                "",
                ""
        );
        criteria.setKeyword(keywordField.getText().trim());
        return criteria;
    }

    private static String getModeHint(int typeChoice) {
        return switch (typeChoice) {
            case ALL_ITEMS ->
                    "All item types returns the complete catalog.";
            case BOOK ->
                    "Books support category, year, page count, and author.";
            case MAGAZINE ->
                    "Magazines also support publication frequency.";
            case EBOOK ->
                    "Ebooks support page count and EPUB or PDF format.";
            case AUDIOBOOK ->
                    "Audiobooks use duration, AAC or MP format, and narrator.";
            default ->
                    "Select an item type to reveal its supported filters.";
        };
    }

    private List<TextField> getTextFields() {
        return List.of(
                keywordField,
                minYearField,
                maxYearField,
                minValueField,
                maxValueField,
                authorField,
                narratorField
        );
    }

    private static void configureCombo(
            ComboBox<String> combo, String prompt
    ) {
        combo.setPromptText(prompt);
        combo.setMaxWidth(Double.MAX_VALUE);
        combo.getStyleClass().add("advanced-search-input");
    }

    private static void addComboListener(
            ComboBox<String> combo, Runnable searchAction
    ) {
        combo.valueProperty().addListener(
                (observable, oldValue, newValue) -> searchAction.run()
        );
    }

    private static VBox createFieldGroup(String title, Control field) {
        Label label = new Label(title);
        label.getStyleClass().add("advanced-search-field-label");
        VBox group = new VBox(5, label, field);
        group.setFillWidth(true);
        GridPane.setHgrow(group, Priority.ALWAYS);
        return group;
    }

    private static TextField createTextField(String promptText) {
        TextField field = new TextField();
        field.setPromptText(promptText);
        return field;
    }

    private static ColumnConstraints createColumn() {
        ColumnConstraints column = new ColumnConstraints();
        column.setPercentWidth(50);
        column.setHgrow(Priority.ALWAYS);
        return column;
    }

    private static void setGroupVisible(VBox group, boolean visible) {
        group.setManaged(visible);
        group.setVisible(visible);
    }

    private static boolean usesAuthor(int typeChoice) {
        return typeChoice == BOOK || typeChoice == MAGAZINE;
    }

    private static boolean usesFormat(int typeChoice) {
        return typeChoice == EBOOK || typeChoice == AUDIOBOOK;
    }

    private static String getComboValue(ComboBox<String> combo) {
        return combo.getValue() == null ? "" : combo.getValue();
    }

    private static <T extends Enum<T>> List<String> getEnumNames(
            T[] values
    ) {
        List<String> names = new ArrayList<>();
        for (T value : values) {
            names.add(value.name());
        }
        return names;
    }
}
