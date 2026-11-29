package ir.ac.kntu.ui.controller;

import ir.ac.kntu.exception.DataNotFoundException;
import ir.ac.kntu.exception.InvalidInputException;
import ir.ac.kntu.model.items.Category;
import ir.ac.kntu.model.items.PublicationFrequency;
import ir.ac.kntu.model.items.digitalresource.AudioBookFormat;
import ir.ac.kntu.model.items.digitalresource.EbookFormat;
import ir.ac.kntu.model.users.seller.Seller;
import ir.ac.kntu.model.users.staff.Supporter;
import ir.ac.kntu.service.items.AudioBookInfo;
import ir.ac.kntu.service.items.BookInfo;
import ir.ac.kntu.service.items.EbookInfo;
import ir.ac.kntu.service.items.MagazineInfo;
import ir.ac.kntu.service.system.UserService;
import ir.ac.kntu.ui.utils.UIStyleHelper;
import ir.ac.kntu.ui.utils.Validator;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.Year;

public final class AddLibraryItemController {
    private static final int BOOK_PRICE = 400_000;
    private static final int MAGAZINE_PRICE = 300_000;
    private static final int EBOOK_PRICE = 100_000;
    private static final int AUDIOBOOK_PRICE = 200_000;
    private static final String TYPE_BOOK = "Book";
    private static final String TYPE_MAGAZINE = "Magazine";
    private static final String TYPE_EBOOK = "Ebook";
    private static final String TYPE_AUDIOBOOK = "Audiobook";
    private static final String AUTHOR_NAME = "Author name";
    private static final String AVAILABLE_COPIES = "Available copies";
    private static final String PAGE_COUNT = "Page count";
    private static final String PAGE_COUNT_FIELD = "PAGE COUNT";
    private static final String PUBLICATION_YEAR_FIELD = "PUBLICATION YEAR";
    private static final String TITLE_LABEL = "Title";
    private final Stage stage;
    private final Supporter supporter;
    private final ComboBox<String> itemTypeBox = new ComboBox<>();
    private final ComboBox<Category> categoryBox = new ComboBox<>();
    private final ComboBox<PublicationFrequency> frequencyBox = new ComboBox<>();
    private final ComboBox<EbookFormat> ebookFormatBox = new ComboBox<>();
    private final ComboBox<AudioBookFormat> audioFormatBox = new ComboBox<>();
    private final TextField idField = new TextField();
    private final TextField titleField = new TextField();
    private final TextField sellerField = new TextField();
    private final TextField yearField = new TextField();
    private final TextField authorField = new TextField();
    private final TextField pagesField = new TextField();
    private final TextField copiesField = new TextField();
    private final TextField codeField = new TextField();
    private final TextField sizeField = new TextField();
    private final TextField urlField = new TextField();
    private final TextField narratorField = new TextField();
    private final TextField durationField = new TextField();
    private final GridPane formGrid = new GridPane();
    private final Label messageLabel = new Label();

    private AddLibraryItemController(Stage stage, Supporter supporter) {
        this.stage = stage;
        this.supporter = supporter;
        configureControls();
    }

    public static Parent getPane(Stage stage, Supporter supporter) {
        return new AddLibraryItemController(stage, supporter).buildPane();
    }

    private Parent buildPane() {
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
        card.getChildren().addAll(createHeader(), createTypeSection(),
                formGrid, messageLabel, createActions());
        StackPane root = new StackPane(card);
        root.setPadding(new Insets(25));
        root.setStyle("-fx-background-color: -app-background;");
        updateForm();
        return root;
    }

    private VBox createHeader() {
        Label title = new Label("Add Library Item");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; "
                + "-fx-text-fill: -app-heading-text;");
        Label subtitle = new Label("Choose an item type, enter its "
                + "information, and add it to the catalog.");
        subtitle.setStyle("-fx-font-size: 13px; -fx-text-fill: -app-muted-text;");
        subtitle.setWrapText(true);
        return new VBox(4, title, subtitle);
    }

    private VBox createTypeSection() {
        Label label = new Label("ITEM TYPE");
        label.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; "
                + "-fx-text-fill: -app-secondary-text;");
        itemTypeBox.setMaxWidth(Double.MAX_VALUE);
        itemTypeBox.setPrefHeight(42);
        itemTypeBox.setStyle("""
                    -fx-background-radius: 10;
                    -fx-border-radius: 10;
                    -fx-border-color: -app-border;
                    -fx-border-width: 1.2;
                    -fx-font-size: 13px;
                """);
        return new VBox(6, label, itemTypeBox);
    }

    private HBox createActions() {
        Button addButton = new Button("Add item");
        addButton.setMaxWidth(Double.MAX_VALUE);
        addButton.setPrefHeight(42);
        addButton.setStyle("""
                    -fx-background-color: -app-primary-green;
                    -fx-text-fill: white;
                    -fx-font-size: 14px;
                    -fx-font-weight: bold;
                    -fx-background-radius: 10;
                    -fx-cursor: hand;
                """);
        addButton.setOnAction(event -> addSelectedItem());
        Button clearButton = new Button("Clear");
        clearButton.setStyle("""
                    -fx-background-color: -app-secondary-button;
                    -fx-text-fill: -app-text;
                    -fx-font-size: 13px;
                    -fx-font-weight: bold;
                    -fx-background-radius: 10;
                    -fx-padding: 10 18 10 18;
                """);
        clearButton.setOnAction(event -> clearForm());
        Button backButton = new Button("\u2190 Back");
        backButton.setStyle("""
                    -fx-background-color: -app-secondary-button;
                    -fx-text-fill: -app-text;
                    -fx-font-size: 13px;
                    -fx-font-weight: bold;
                    -fx-background-radius: 10;
                    -fx-padding: 10 18 10 18;
                """);
        backButton.setOnAction(event -> goBack());
        HBox.setHgrow(addButton, Priority.ALWAYS);
        HBox actions = new HBox(10, backButton, clearButton, addButton);
        actions.setAlignment(Pos.CENTER_LEFT);
        return actions;
    }

    private void configureControls() {
        itemTypeBox.getItems().addAll(
                TYPE_BOOK, TYPE_MAGAZINE, TYPE_EBOOK, TYPE_AUDIOBOOK);
        itemTypeBox.setValue(TYPE_BOOK);
        itemTypeBox.setOnAction(event -> {
            hideMessage();
            updateForm();
        });
        categoryBox.getItems().addAll(Category.values());
        frequencyBox.getItems().addAll(PublicationFrequency.values());
        ebookFormatBox.getItems().addAll(EbookFormat.values());
        audioFormatBox.getItems().addAll(AudioBookFormat.values());
        idField.setPromptText("BOK-12345678");
        titleField.setPromptText("Item title");
        sellerField.setPromptText("Registered company name");
        yearField.setPromptText("For example: 2024");
        authorField.setPromptText(AUTHOR_NAME);
        pagesField.setPromptText("Number of pages");
        copiesField.setPromptText(AVAILABLE_COPIES);
        sizeField.setPromptText("File size in MB");
        urlField.setPromptText("https://example.com/item");
        narratorField.setPromptText("Narrator name");
        durationField.setPromptText("Duration in minutes");
        messageLabel.setWrapText(true);
        hideMessage();
        formGrid.setHgap(14);
        formGrid.setVgap(12);
    }

    private void updateForm() {
        formGrid.getChildren().clear();
        String type = itemTypeBox.getValue();
        idField.setPromptText(idPrefix(type) + "-12345678");
        addField("ITEM ID", idField, 0);
        addField("TITLE", titleField, 1);
        addField("SELLER COMPANY", sellerField, 2);
        addField("CATEGORY", categoryBox, 3);
        switch (type) {
            case TYPE_BOOK -> addBookFields();
            case TYPE_MAGAZINE -> addMagazineFields();
            case TYPE_EBOOK -> addEbookFields();
            case TYPE_AUDIOBOOK -> addAudiobookFields();
            default -> throw new IllegalStateException("Unknown item type");
        }
    }

    private void addBookFields() {
        authorField.setPromptText(AUTHOR_NAME);
        codeField.setPromptText("978 or 979 + 10 digits");
        addField("AUTHOR", authorField, 4);
        addField(PAGE_COUNT_FIELD, pagesField, 5);
        addField("ISBN-13", codeField, 6);
        addField("AVAILABLE COPIES", copiesField, 7);
    }

    private void addMagazineFields() {
        authorField.setPromptText(AUTHOR_NAME);
        codeField.setPromptText("1234-567X");
        addField(PUBLICATION_YEAR_FIELD, yearField, 4);
        addField("AUTHOR", authorField, 5);
        addField(PAGE_COUNT_FIELD, pagesField, 6);
        addField("AVAILABLE COPIES", copiesField, 7);
        addField("ISSN", codeField, 8);
        addField("FREQUENCY", frequencyBox, 9);
    }

    private void addEbookFields() {
        addField(PUBLICATION_YEAR_FIELD, yearField, 4);
        addField(PAGE_COUNT_FIELD, pagesField, 5);
        addField("FILE SIZE (MB)", sizeField, 6);
        addField("FORMAT", ebookFormatBox, 7);
        addField("DOWNLOAD URL", urlField, 8);
    }

    private void addAudiobookFields() {
        addField(PUBLICATION_YEAR_FIELD, yearField, 4);
        addField("NARRATOR", narratorField, 5);
        addField("DURATION (MINUTES)", durationField, 6);
        addField("FILE SIZE (MB)", sizeField, 7);
        addField("FORMAT", audioFormatBox, 8);
        addField("DOWNLOAD URL", urlField, 9);
    }

    private void addField(
            String labelText, Control input, int position
    ) {
        Label label = new Label(labelText);
        label.setStyle(
                "-fx-font-size: 11px; -fx-font-weight: bold; "
                        + "-fx-text-fill: -app-secondary-text;"
        );
        input.setMaxWidth(Double.MAX_VALUE);
        input.setPrefHeight(42);
        input.setStyle("""
                    -fx-background-radius: 10;
                    -fx-border-radius: 10;
                    -fx-border-color: -app-border;
                    -fx-border-width: 1.2;
                    -fx-font-size: 13px;
                    -fx-padding: 0 12 0 12;
                """);
        VBox fieldGroup = new VBox(6, label, input);
        GridPane.setHgrow(fieldGroup, Priority.ALWAYS);
        formGrid.add(fieldGroup, position % 2, position / 2);
    }

    private void addSelectedItem() {
        try {
            hideMessage();
            switch (itemTypeBox.getValue()) {
                case TYPE_BOOK -> createBook();
                case TYPE_MAGAZINE -> createMagazine();
                case TYPE_EBOOK -> createEbook();
                case TYPE_AUDIOBOOK -> createAudiobook();
                default -> throw new InvalidInputException(
                        "Please choose an item type.");
            }
            showSuccess(itemTypeBox.getValue()
                    + " was added to the library catalog.");
            clearFields();
            updateForm();
        } catch (InvalidInputException | DataNotFoundException exception) {
            showError(exception.getMessage());
        }
    }

    private void createBook() {
        String id = AddLibraryItemInput.readItemId(idField, "BOK");
        String title = AddLibraryItemInput.readRequired(
                titleField, TITLE_LABEL
        );
        Seller seller = readSeller();
        Category category = readCategory();
        String author = AddLibraryItemInput.readName(authorField, "Author");
        int pages = AddLibraryItemInput.readPositiveInt(
                pagesField, PAGE_COUNT
        );
        String isbn = AddLibraryItemInput.readRequired(codeField, "ISBN");
        int copies = AddLibraryItemInput.readPositiveInt(
                copiesField, AVAILABLE_COPIES
        );
        if (!Validator.isValidISBN(isbn)) {
            throw new InvalidInputException("ISBN must start with 978 or 979 "
                    + "and contain 13 digits.");
        }
        BookInfo info = new BookInfo(id, copies, title,
                Year.now().getValue(), category, pages, author, isbn);
        supporter.addBook(info, seller, BOOK_PRICE);
        seller.addItemId(id);
    }

    private void createMagazine() {
        String id = AddLibraryItemInput.readItemId(idField, "MAG");
        String title = AddLibraryItemInput.readRequired(
                titleField, TITLE_LABEL
        );
        Seller seller = readSeller();
        Category category = readCategory();
        int year = AddLibraryItemInput.readYear(yearField);
        String author = AddLibraryItemInput.readName(authorField, "Author");
        int pages = AddLibraryItemInput.readPositiveInt(
                pagesField, PAGE_COUNT
        );
        int copies = AddLibraryItemInput.readPositiveInt(
                copiesField, AVAILABLE_COPIES
        );
        String issn = AddLibraryItemInput.readRequired(
                codeField, "ISSN"
        ).toUpperCase();
        PublicationFrequency frequency = frequencyBox.getValue();
        if (!Validator.isValidISSN(issn)) {
            throw new InvalidInputException(
                    "ISSN must use the format 1234-567X.");
        }
        if (frequency == null) {
            throw new InvalidInputException("Please choose a frequency.");
        }
        MagazineInfo info = new MagazineInfo(id, copies, title, year,
                category, pages, author, issn, frequency);
        supporter.addMagazine(info, seller, MAGAZINE_PRICE);
        seller.addItemId(id);
    }

    private void createEbook() {
        String id = AddLibraryItemInput.readItemId(idField, "EBK");
        String title = AddLibraryItemInput.readRequired(
                titleField, TITLE_LABEL
        );
        Seller seller = readSeller();
        Category category = readCategory();
        int year = AddLibraryItemInput.readYear(yearField);
        int pages = AddLibraryItemInput.readPositiveInt(
                pagesField, PAGE_COUNT
        );
        double size = AddLibraryItemInput.readPositiveDouble(
                sizeField, "File size"
        );
        String url = AddLibraryItemInput.readUrl(urlField);
        EbookFormat format = ebookFormatBox.getValue();
        if (format == null) {
            throw new InvalidInputException("Please choose an ebook format.");
        }
        EbookInfo info = new EbookInfo(
                id, title, year, category, size, url, pages, format);
        supporter.addEbook(info, seller, EBOOK_PRICE);
        seller.addItemId(id);
    }

    private void createAudiobook() {
        String id = AddLibraryItemInput.readItemId(idField, "AUD");
        String title = AddLibraryItemInput.readRequired(
                titleField, TITLE_LABEL
        );
        Seller seller = readSeller();
        Category category = readCategory();
        int year = AddLibraryItemInput.readYear(yearField);
        String narrator = AddLibraryItemInput.readName(
                narratorField, "Narrator"
        );
        int duration = AddLibraryItemInput.readPositiveInt(
                durationField, "Duration"
        );
        double size = AddLibraryItemInput.readPositiveDouble(
                sizeField, "File size"
        );
        String url = AddLibraryItemInput.readUrl(urlField);
        AudioBookFormat format = audioFormatBox.getValue();
        if (format == null) {
            throw new InvalidInputException(
                    "Please choose an audiobook format.");
        }
        AudioBookInfo info = new AudioBookInfo(id, title, year, category,
                size, url, duration, narrator, format);
        supporter.addAudioBook(info, seller, AUDIOBOOK_PRICE);
        seller.addItemId(id);
    }

    private Seller readSeller() {
        String company = AddLibraryItemInput.readRequired(
                sellerField, "Seller company"
        );
        Seller seller = UserService.findSellerByName(company);
        if (seller == null) {
            throw new DataNotFoundException(
                    "Seller company was not found.");
        }
        return seller;
    }

    private Category readCategory() {
        Category category = categoryBox.getValue();
        if (category == null) {
            throw new InvalidInputException("Please choose a category.");
        }
        return category;
    }

    private void clearForm() {
        clearFields();
        hideMessage();
        updateForm();
    }

    private void clearFields() {
        idField.clear();
        titleField.clear();
        sellerField.clear();
        yearField.clear();
        authorField.clear();
        pagesField.clear();
        copiesField.clear();
        codeField.clear();
        sizeField.clear();
        urlField.clear();
        narratorField.clear();
        durationField.clear();
        categoryBox.setValue(null);
        frequencyBox.setValue(null);
        ebookFormatBox.setValue(null);
        audioFormatBox.setValue(null);
    }

    private void goBack() {
        Scene scene = new Scene(
                SupporterDashboardController.getPane(stage, supporter),
                stage.getScene().getWidth(), stage.getScene().getHeight());
        UIStyleHelper.switchScene(stage, scene);
    }

    private void showError(String message) {
        messageLabel.setStyle("""
                    -fx-background-color: -app-error-surface;
                    -fx-text-fill: -app-error-text;
                    -fx-background-radius: 9;
                    -fx-padding: 9 11 9 11;
                """);
        showMessage(message);
    }

    private void showSuccess(String message) {
        messageLabel.setStyle("""
                    -fx-background-color: -app-success-surface;
                    -fx-text-fill: -app-success-text;
                    -fx-background-radius: 9;
                    -fx-padding: 9 11 9 11;
                """);
        showMessage(message);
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

    private static String idPrefix(String type) {
        return switch (type) {
            case TYPE_BOOK -> "BOK";
            case TYPE_MAGAZINE -> "MAG";
            case TYPE_EBOOK -> "EBK";
            case TYPE_AUDIOBOOK -> "AUD";
            default -> "";
        };
    }
}
