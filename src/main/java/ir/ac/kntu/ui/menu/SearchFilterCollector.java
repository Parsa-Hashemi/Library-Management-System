package ir.ac.kntu.ui.menu;
import ir.ac.kntu.exception.InvalidInputException;
import ir.ac.kntu.ui.utils.ErrorHandler;
import ir.ac.kntu.ui.utils.Validator;
import java.util.Scanner;

public class SearchFilterCollector {
    private final Scanner scanner;

    public SearchFilterCollector(Scanner scanner) {
        this.scanner = scanner;
    }

    public String[] collectFilters(int typeChoice) {
        return new String[]{
                getAuthor(typeChoice),
                getFrequency(typeChoice),
                getFormat(typeChoice),
                getNarrator(typeChoice)
        };
    }

    private String getAuthor(int type) {
        return (type >= 1 && type <= 3) ? prompt("Enter Author Name: ") : "";
    }

    private String getFrequency(int type) {
        if (type == 1 || type == 3) {
            String input = prompt("Enter Publication Frequency: ");
            if (!input.isEmpty() && !Validator.isFrequency(input)) {
                throw new InvalidInputException(ErrorHandler.INVALID_PUBLICATION_FREQUENCY);
            }
            return input;
        }
        return "";
    }

    private String getFormat(int type) {
        if (type == 1 || type == 4 || type == 5) {
            String input = prompt("Enter File Format (AAC, MP, PDF, MP3): ");
            if (isInvalidFormat(type, input)) {
                throw new InvalidInputException("[ERROR] Incorrect format!");
            }
            return input;
        }
        return "";
    }

    private boolean isInvalidFormat(int type, String input) {
        if (input.isEmpty()) {
            return false;
        }
        return switch (type) {
            case 4 -> !Validator.isFormatEbook(input);
            case 5 -> !Validator.isFormatAudioBook(input);
            default -> false;
        };
    }

    private String getNarrator(int type) {
        return (type == 1 || type == 5) ? prompt("Enter Narrator Name: ") : "";
    }

    private String prompt(String message) {
        System.out.print(message);
        return scanner.nextLine().trim();
    }
}