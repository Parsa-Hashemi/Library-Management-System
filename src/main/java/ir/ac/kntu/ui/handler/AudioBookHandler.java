package ir.ac.kntu.ui.handler;

import ir.ac.kntu.api.ItemHandler;
import ir.ac.kntu.exception.DataNotFoundException;
import ir.ac.kntu.exception.InvalidInputException;
import ir.ac.kntu.model.items.Category;
import ir.ac.kntu.model.items.digitalresource.AudioBookFormat;
import ir.ac.kntu.model.users.seller.Seller;
import ir.ac.kntu.model.users.staff.Supporter;
import ir.ac.kntu.repository.ItemRepository;
import ir.ac.kntu.service.items.AudioBookInfo;
import ir.ac.kntu.service.system.UserService;
import ir.ac.kntu.ui.utils.Validator;
import ir.ac.kntu.ui.utils.ConsoleColors;
import ir.ac.kntu.ui.utils.ErrorHandler;

import java.util.Scanner;

public class AudioBookHandler implements ItemHandler {
    private final Scanner scanner;
    private static final String INPUT_SIZE_PROMPT = "Enter File Size (MB): ";
    private static final String STR_BACK = "back";
    private static final int AUDIOBOOK_PRICE = 200_000;
    private static final String INPUT_URL_PROMPT = "Enter Download Url(https://.....): ";
    private static final String INPUT_YEAR_PROMPT = "Enter Publication Year: ";
    private static final String CANCELLED="Cancelled";

    public AudioBookHandler(Scanner scanner) {
        this.scanner = scanner;
    }

    @Override
    public boolean create(Supporter supporter) {
        try {
            AudioBookData data = new AudioBookData();
            data.narrator = getValidNarrator();
            data.duration = getValidDuration();
            data.id = getValidItemId(4);
            data.title = getValidTitle();
            data.seller = getValidSeller();
            data.category = getValidCategory();
            data.year = getValidYear();
            data.size = getValidSize();
            data.format = getValidFormat();
            data.url = getValidUrl();

            AudioBookInfo audioBookInfo = new AudioBookInfo(data.id, data.title, data.year,
                    Category.valueOf(data.category), data.size, data.url, data.duration,
                    data.narrator, AudioBookFormat.valueOf(data.format));

            if (ItemRepository.getInstance().existsById(data.id)) {
                throw new InvalidInputException("An item with this ID already exists!");
            }

            supporter.addAudioBook(audioBookInfo, data.seller, AUDIOBOOK_PRICE);
            data.seller.addItemId(data.id);

            System.out.println(ConsoleColors.GREEN + "[SUCCESS] AudioBook created." + ConsoleColors.RESET);
            return true;

        } catch (InvalidInputException | DataNotFoundException e) {
            ErrorHandler.printError(e.getMessage());
            return false;
        }
    }

    private String getValidNarrator() {
        String name = prompt("Enter Narrator Name: ");
        if (name.equalsIgnoreCase(STR_BACK)){
            throw new InvalidInputException(CANCELLED);
        }
        if (!Validator.isValidName(name)){
            throw new InvalidInputException(ErrorHandler.INVALID_NARRATOR_NAME);
        }
        return name;
    }

    private int getValidDuration() {
        System.out.print("Enter Duration (Minutes): ");
        String input = scanner.nextLine().trim();
        int duration = toInt(input, -1);
        if (duration <= 0) {
            throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
        }
        return duration;
    }

    private String getValidFormat() {
        System.out.print("Enter Format(AAC,MP): ");
        String format = scanner.nextLine().trim();
        if (format.equalsIgnoreCase(STR_BACK)) {
            throw new InvalidInputException(CANCELLED);
        }
        if (!Validator.isFormatAudioBook(format)) {
            throw new InvalidInputException(ErrorHandler.INVALID_AUDIOBOOK_FORMAT);
        }
        return format;
    }

    private int getValidYear() {
        System.out.print(INPUT_YEAR_PROMPT);
        String pyStr = scanner.nextLine().trim();
        if (pyStr.equalsIgnoreCase(STR_BACK)) {
            throw new InvalidInputException(CANCELLED);
        }
        int year = toInt(pyStr, -1);
        if (year == -1 || !Validator.isValidPublishYear(year)) {
            throw new InvalidInputException(ErrorHandler.INVALID_PUBLISH_YEAR);
        }
        return year;
    }

    private String getValidUrl() {
        System.out.print(INPUT_URL_PROMPT);
        String url = scanner.nextLine().trim();
        if (url.equalsIgnoreCase(STR_BACK)) {
            throw new InvalidInputException(CANCELLED);
        }
        if (url.isEmpty() || !Validator.isValidDownloadUrl(url)) {
            throw new InvalidInputException(ErrorHandler.INVALID_URL);
        }
        return url;
    }

    private double getValidSize() {
        System.out.print(INPUT_SIZE_PROMPT);
        String sizeStr = scanner.nextLine().trim();
        if (sizeStr.equalsIgnoreCase(STR_BACK)) {
            throw new InvalidInputException(CANCELLED);
        }
        double size = toDouble(sizeStr, -1.0);
        if (size <= 0) {
            throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
        }
        return size;
    }

    private String getValidTitle() {
        System.out.print("Enter Item Title: ");
        String title = scanner.nextLine().trim();
        if(title.equalsIgnoreCase(STR_BACK)){
            throw new InvalidInputException(CANCELLED);
        }
        if(title.isEmpty()){
            throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
        }
        return title;
    }

    private String getValidCategory() {
        System.out.print("Enter Category (COMPUTER, SCIENCE, ...): ");
        String category = scanner.nextLine().trim();
        if(category.equalsIgnoreCase(STR_BACK)){
            throw new InvalidInputException(CANCELLED);
        }
        if(category.isEmpty() || !Validator.isCategory(category)){
            throw new InvalidInputException(ErrorHandler.INVALID_CATEGORY);
        }
        return category;
    }

    private String getValidItemId(int choiceFinal) {
        System.out.print("Enter Item ID ((EBK|MAG|BOK|AUD)-XXXXXXXX): ");
        String id = scanner.nextLine().trim();
        if(id.equalsIgnoreCase(STR_BACK)){
            throw new InvalidInputException(CANCELLED);
        }
        if(id.isEmpty()||!Validator.isValidItemId(id)){
            throw new InvalidInputException(ErrorHandler.INVALID_ITEM_ID);
        }
        boolean isPatternValid = (choiceFinal == 1 && Validator.isBookPattern(id))
                || (choiceFinal == 2 && Validator.isMagPattern(id))
                || (choiceFinal == 3 && Validator.isEbookPattern(id))
                || (choiceFinal == 4 && Validator.isAudioPattern(id));
        if (!isPatternValid) {
            throw new InvalidInputException("[Error]: Invalid item ID format. Expected format: (AUD-XXXXXXXX) .");
        }
        return id;
    }

    private Seller getValidSeller()  {
        System.out.print("Enter Company: ");
        String company = scanner.nextLine().trim();
        if(company.equalsIgnoreCase(STR_BACK)){
            throw new InvalidInputException(CANCELLED);
        }
        if(company.isEmpty()){
            throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
        }
        Seller targetSeller = UserService.findSellerByName(company);
        if (targetSeller == null) {
            throw new DataNotFoundException("Company not found! Or member has been deleted.");
        }
        return targetSeller;
    }


    private int toInt(String input, int defaultValue) {
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            return defaultValue;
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

    private double toDouble(String input, double defaultValue) {
        if (input == null || input.trim().isEmpty()) {
            return defaultValue;
        }
        String cleanInput = input.trim();
        if (Validator.isDouble(cleanInput)) {
            return Double.parseDouble(cleanInput);
        }
        return defaultValue;
    }

    private static class AudioBookData {
        private String id;
        private String title;
        private String narrator;
        private String  format;
        private String  url;
        private String  category;
        private Seller seller;
        private int year;
        private int duration;
        private double size;
    }

}
