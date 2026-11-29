package ir.ac.kntu.ui.controller;

import ir.ac.kntu.exception.InvalidInputException;
import ir.ac.kntu.repository.ItemRepository;
import ir.ac.kntu.ui.utils.Validator;
import javafx.scene.control.TextField;

public final class AddLibraryItemInput {
    private AddLibraryItemInput() {
    }

    public static String readItemId(
            TextField field, String expectedPrefix
    ) {
        String id = readRequired(field, "Item ID").toUpperCase();
        if (!Validator.isValidItemId(id)
                || !id.startsWith(expectedPrefix + "-")) {
            throw new InvalidInputException("Item ID must use "
                    + expectedPrefix + "-XXXXXXXX with eight digits.");
        }
        if (ItemRepository.getInstance().existsById(id)) {
            throw new InvalidInputException(
                    "An item with this ID already exists.");
        }
        return id;
    }

    public static int readYear(TextField field) {
        int year = readPositiveInt(field, "Publication year");
        if (!Validator.isValidPublishYear(year)) {
            throw new InvalidInputException("Publication year must be "
                    + "between 1450 and the current year.");
        }
        return year;
    }

    public static String readName(TextField field, String label) {
        String name = readRequired(field, label);
        if (!Validator.isValidName(name)) {
            throw new InvalidInputException(
                    label + " may contain letters and spaces only.");
        }
        return name;
    }

    public static String readUrl(TextField field) {
        String url = readRequired(field, "Download URL");
        if (!Validator.isValidDownloadUrl(url)) {
            throw new InvalidInputException(
                    "Download URL must start with https://.");
        }
        return url;
    }

    public static String readRequired(TextField field, String label) {
        String value = field.getText().trim();
        if (value.isEmpty()) {
            throw new InvalidInputException(label + " is required.");
        }
        return value;
    }

    public static int readPositiveInt(TextField field, String label) {
        try {
            int value = Integer.parseInt(field.getText().trim());
            if (value <= 0) {
                throw new NumberFormatException();
            }
            return value;
        } catch (NumberFormatException exception) {
            throw new InvalidInputException(
                    label + " must be a positive whole number.");
        }
    }

    public static double readPositiveDouble(
            TextField field, String label
    ) {
        try {
            double value = Double.parseDouble(field.getText().trim());
            if (value <= 0) {
                throw new NumberFormatException();
            }
            return value;
        } catch (NumberFormatException exception) {
            throw new InvalidInputException(
                    label + " must be a positive number.");
        }
    }
}
