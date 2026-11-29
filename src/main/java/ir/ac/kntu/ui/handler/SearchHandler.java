package ir.ac.kntu.ui.handler;

import ir.ac.kntu.exception.DataNotFoundException;
import ir.ac.kntu.exception.InvalidInputException;
import ir.ac.kntu.model.users.regular.RegularUser;
import ir.ac.kntu.service.search.SearchCriteria;
import ir.ac.kntu.ui.menu.SearchFilterCollector;
import ir.ac.kntu.ui.utils.Validator;
import ir.ac.kntu.ui.utils.ConsoleColors;
import ir.ac.kntu.ui.utils.ErrorHandler;
import ir.ac.kntu.ui.utils.UIArt;

import java.util.ArrayList;
import java.util.Scanner;

public class SearchHandler {
    private final Scanner scanner;
    private static final String STR_BACK = "back";
    private static final String REGEX_SPACE = "\\s+";
    private static final String SHORT_DASH_LINE = "----------------------------------------";
    private static final String CANCELLED="Cancelled";
    private final SearchFilterCollector filterCollector;

    public SearchHandler(Scanner scanner) {
        this.scanner = scanner;
        this.filterCollector = new SearchFilterCollector(scanner);
    }

    public void showSearchMenu(RegularUser regularUser) {
        while (true) {
            try {
                UIArt.printSearchItemsMenu();
                String choice = prompt("Choose search type: ");
                int choiceFinal = toInt(choice);

                switch (choiceFinal) {
                    case 1:
                        simpleSearch(regularUser);
                        break;
                    case 2:
                        advancedSearch(regularUser);
                        break;
                    case 3:
                        return;
                    default:
                        throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
                }
            } catch (InvalidInputException e) {
                if (e.getMessage().equals(CANCELLED)) {
                    return;
                }
                ErrorHandler.printError(e.getMessage());
            }
        }
    }

    private void simpleSearch(RegularUser regularUser) {
        try {
            UIArt.printSimpleSearch();
            String keyword = prompt(ConsoleColors.CYAN_BOLD + "Enter item title or keyword: " + ConsoleColors.RESET);
            String keywordTotal = keyword.replaceAll(REGEX_SPACE, " ").trim().toLowerCase();

            ArrayList<String> founds = regularUser.simpleSearch(keywordTotal);
            String displayKeyword = keywordTotal.isEmpty() ? "ALL ITEMS" : keyword;

            UIArt.printSimpleSearchResult(ConsoleColors.YELLOW + displayKeyword + ConsoleColors.RESET);
            if (founds.isEmpty()) {
                throw new DataNotFoundException("No items found matching your keyword.");
            }

            for (String found : founds) {
                System.out.println(found);
            }

        } catch (InvalidInputException e) {
            if (e.getMessage().equals(CANCELLED)) {
                return;
            }
            ErrorHandler.printError(e.getMessage());
        } catch (DataNotFoundException e) {
            ErrorHandler.printError(e.getMessage());
        }
    }

    private void advancedSearch(RegularUser regularUser) {
        while (true) {
            try {
                UIArt.printAdvancedSearch();
                UIArt.printItemTypeMenu();
                String typeInput = prompt(ConsoleColors.CYAN_BOLD+"Select item type (or 'back'): "+ConsoleColors.RESET);
                int typeChoice = toInt(typeInput);

                if (typeChoice < 1 || typeChoice > 6) {
                    throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
                }
                if(typeChoice==6){
                    return;
                }
                UIArt.printFilterForm();
                if (!processAdvancedSearchFlow(regularUser, typeChoice)) {
                    return;
                }

            } catch (InvalidInputException e) {
                if (e.getMessage().equals(CANCELLED)) {
                    return;
                }
                ErrorHandler.printError(e.getMessage());
            }
        }
    }

    private boolean processAdvancedSearchFlow(RegularUser regularUser, int typeChoice) {
        try {
            String category = getCategoryFromUser();
            int[] years = getMinMaxYears();
            int[] pages = getMinMaxPagesOrDuration(typeChoice);
            String[] filters = promptForDynamicFilters(typeChoice);

            SearchCriteria criteria = new SearchCriteria(
                    typeChoice, category, years[0], years[1],
                    pages[0], pages[1], filters[0], filters[1], filters[2], filters[3]
            );

            displayAdvancedSearchResults(regularUser.advancedSearch(criteria));
            return true;

        } catch (InvalidInputException | DataNotFoundException e) {
            if (CANCELLED.equals(e.getMessage())) {
                return false;
            }
            ErrorHandler.printError(e.getMessage());
            return false;
        }
    }

    private String getCategoryFromUser() {
        String category = prompt("Enter Category (e.g., PHYSICS, SPORTS): ");
        if (category.isEmpty()) {
            return "";
        }
        if (!Validator.isCategory(category)) {
            throw new InvalidInputException(ErrorHandler.INVALID_CATEGORY);
        }

        return category;
    }


    private int[] getMinMaxYears() {
        String minStr = prompt("Enter Minimum Publication Year: ");
        String maxStr = prompt("Enter Maximum Publication Year: ");

        int minYear = minStr.isEmpty() ? -1 : toInt(minStr);
        int maxYear = maxStr.isEmpty() ? -1 : toInt(maxStr);

        if (!minStr.isEmpty() && !Validator.isValidPublishYear(minYear)) {
            throw new InvalidInputException(ErrorHandler.INVALID_PUBLISH_YEAR);
        }
        if (!maxStr.isEmpty() && !Validator.isValidPublishYear(maxYear)) {
            throw new InvalidInputException(ErrorHandler.INVALID_PUBLISH_YEAR);
        }

        return new int[]{minYear, maxYear};
    }

    private int[] getMinMaxPagesOrDuration(int typeChoice) {
        String filterType = (typeChoice == 5) ? "Duration (mins)" : "Page Count";

        int minVal = getValidInput("Minimum " + filterType);
        int maxVal = getValidInput("Maximum " + filterType);

        return new int[]{minVal, maxVal};
    }

    private int getValidInput(String label) {
        String input = prompt("Enter " + label + ": ");
        if (input.isEmpty()) {
            return -1;
        }

        int value = toInt(input);
        if (!Validator.isValidCount(value)) {
            throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
        }
        return value;
    }

//    private int[] getMinMaxPagesOrDuration(int typeChoice) {
//        String filterType = (typeChoice == 5) ? "Duration (mins)" : "Page Count";
//        String minStr = prompt("Enter Minimum " + filterType + ": ");
//        String maxStr = prompt("Enter Maximum " + filterType + ": ");
//
//
//        int minVal = minStr.isEmpty() ? 0 : toInt(minStr);
//        int maxVal = maxStr.isEmpty() ? 0 : toInt(maxStr);
//
//        if (!minStr.isEmpty() && !Validator.isValidCount(minVal)) {
//            throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
//        }
//        if (!maxStr.isEmpty() && !Validator.isValidCount(maxVal)) {
//            throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
//        }
//
//        return new int[]{minVal, maxVal};
//    }

    private void displayAdvancedSearchResults(ArrayList<String> founds) {
        UIArt.printAdvancedSearchResult();

        if (founds.isEmpty()) {
            throw new DataNotFoundException("No items matched your advanced filters.");
        }

        for (String item : founds) {
            System.out.println(item);
        }
        System.out.println(SHORT_DASH_LINE);
    }

    private String[] promptForDynamicFilters(int typeChoice) {
        return filterCollector.collectFilters(typeChoice);

//        String author = getDynamicAuthor(typeChoice);
//        String frequency = getDynamicFrequency(typeChoice);
//        String format = getDynamicFormat(typeChoice);
//        String narrator = getDynamicNarrator(typeChoice);
//
//        return new String[]{author, frequency, format, narrator};
    }

//    private String getDynamicAuthor(int typeChoice) {
//        if (typeChoice == 1 || typeChoice == 2 || typeChoice == 3) {
//            return prompt("Enter Author Name: ");
//        }
//        return "";
//    }
//
//    private String getDynamicFrequency(int typeChoice) {
//        if (typeChoice == 1 || typeChoice == 3) {
//            String input = prompt("Enter Publication Frequency (e.g., Monthly): ");
//            if (!input.isEmpty() && !Validator.isFrequency(input)) {
//                throw new InvalidInputException(ErrorHandler.INVALID_PUBLICATION_FREQUENCY);
//            }
//            return input;
//        }
//        return "";
//    }
//
//    private String getDynamicFormat(int typeChoice) {
//        if (typeChoice == 1 || typeChoice == 4 || typeChoice == 5) {
//            String input = prompt("Enter File Format (AAC, MP, PDF, MP3): ");
//            if (isInvalidFormat(typeChoice, input)) {
//                throw new InvalidInputException("[ERROR] Incorrect format!");
//            }
//            return input;
//        }
//        return "";
//    }
//
//    private boolean isInvalidFormat(int typeChoice, String input) {
//        if (input.isEmpty()) {
//            return false;
//        }
//        if (typeChoice == 4){
//            return !Validator.isFormatEbook(input);
//        }
//        if (typeChoice == 5){
//            return !Validator.isFormatAudioBook(input);
//        }
//        return false;
//    }
//
//    private String getDynamicNarrator(int typeChoice) {
//        if (typeChoice == 1 || typeChoice == 5) {
//            return prompt("Enter Narrator Name: ");
//        }
//        return "";
//    }

    private int toInt(String input) {
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
        }
    }

    private String prompt(String message) {
        System.out.print(message);
        String input = scanner.nextLine().trim();
        if (input.equalsIgnoreCase(STR_BACK)){
            throw new InvalidInputException(CANCELLED);
        }
        return input;
    }
}