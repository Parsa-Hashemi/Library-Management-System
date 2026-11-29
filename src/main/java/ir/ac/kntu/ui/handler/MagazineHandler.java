package ir.ac.kntu.ui.handler;


import ir.ac.kntu.api.ItemHandler;
import ir.ac.kntu.exception.DataNotFoundException;
import ir.ac.kntu.exception.InvalidInputException;
import ir.ac.kntu.model.items.Category;
import ir.ac.kntu.model.items.PublicationFrequency;
import ir.ac.kntu.model.users.seller.Seller;
import ir.ac.kntu.model.users.staff.Supporter;
import ir.ac.kntu.repository.ItemRepository;
import ir.ac.kntu.service.items.MagazineInfo;
import ir.ac.kntu.service.system.UserService;
import ir.ac.kntu.ui.utils.Validator;
import ir.ac.kntu.ui.utils.ConsoleColors;
import ir.ac.kntu.ui.utils.ErrorHandler;

import java.util.Scanner;

public class MagazineHandler implements ItemHandler {
    private final Scanner scanner;
    private static final String INPUT_YEAR_PROMPT = "Enter Publication Year: ";
    private static final String STR_BACK = "back";
    private static final String INPUT_PAGES_PROMPT = "Enter Count of pages: ";
    private static final String INPUT_AUTHOR_PROMPT = "Enter Author Name: ";
    private static final int MAGAZINE_PRICE = 300_000;

    public MagazineHandler(Scanner scanner) {
        this.scanner = scanner;
    }

    @Override
    public boolean create(Supporter supporter) {
        try {
            String id = getValidItemId(2);
            String title = getValidTitle();
            String author = getValidAuthor();
            Seller seller = getValidSeller();
            int year = getValidYear();
            int copies = getValidCopies();
            int pages = getValidPages();
            String category = getValidCategory();
            String issn = getValidIssn();
            String frequency = getValidFrequency();

            MagazineInfo magazineInfo = new MagazineInfo(id, copies, title, year, Category.valueOf(category),
                    pages, author, issn, PublicationFrequency.valueOf(frequency));

            if (ItemRepository.getInstance().existsById(id)) {
                throw new InvalidInputException("An item with this ID already exists!");
            }

            supporter.addMagazine(magazineInfo, seller, MAGAZINE_PRICE);
            seller.addItemId(id);

            System.out.println(ConsoleColors.GREEN + "[SUCCESS] Magazine created." + ConsoleColors.RESET);
            return true;

        } catch (InvalidInputException | DataNotFoundException e) {
            ErrorHandler.printError(e.getMessage());
            return false;
        }
    }

    private String getValidTitle() {
        String title = prompt("Enter Item Title: ");
        if (title.isEmpty()){
            throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
        }
        return title;
    }

    private String getValidAuthor() {
        String author = prompt(INPUT_AUTHOR_PROMPT);
        if (!Validator.isValidName(author)){
            throw new InvalidInputException(ErrorHandler.INVALID_AUTHOR_NAME);
        }
        return author;
    }

    private int getValidYear() {
        int year = toInt(prompt(INPUT_YEAR_PROMPT));
        if (!Validator.isValidPublishYear(year)){
            throw new InvalidInputException(ErrorHandler.INVALID_PUBLISH_YEAR);
        }
        return year;
    }

    private int getValidCopies() {
        return toInt(prompt("Enter Available Copies: "));
    }

    private int getValidPages() {
        return toInt(prompt(INPUT_PAGES_PROMPT));
    }

    private String getValidCategory() {
        String cat = prompt("Enter Category (COMPUTER, SCIENCE, ...): ");
        if (!Validator.isCategory(cat)){
            throw new InvalidInputException(ErrorHandler.INVALID_CATEGORY);
        }
        return cat;
    }

    private String getValidIssn() {
        String issn = prompt("Enter ISSN(XXXX-XXX[0-9X]): ");
        if (!Validator.isValidISSN(issn)){
            throw new InvalidInputException(ErrorHandler.INVALID_ISSN);
        }
        return issn;
    }

    private String getValidFrequency() {
        String freq = prompt("Enter Publication frequency(WEEKLY,MONTHLY,YEARLY): ");
        if (!Validator.isFrequency(freq)){
            throw new InvalidInputException(ErrorHandler.INVALID_PUBLICATION_FREQUENCY);
        }
        return freq;
    }

    private String getValidItemId(int choiceFinal) {
        String id = prompt("Enter Item ID ((EBK|MAG|BOK|AUD)-XXXXXXXX): ");
        if (!Validator.isValidItemId(id)) {
            throw new InvalidInputException("[Error]: Invalid item ID format. Expected format: (MAG-XXXXXXXX) .");
        }
        boolean isPatternValid = false;
        switch (choiceFinal) {
            case 1:
                isPatternValid = Validator.isBookPattern(id);
                break;
            case 2:
                isPatternValid = Validator.isMagPattern(id);
                break;
            case 3:
                isPatternValid = Validator.isEbookPattern(id);
                break;
            case 4:
                isPatternValid = Validator.isAudioPattern(id);
                break;
            default:
                isPatternValid = false;
                break;
        }
        if (!isPatternValid) {
            throw new InvalidInputException(ErrorHandler.INVALID_ITEM_ID);
        }
        return id;
    }

    private Seller getValidSeller() throws DataNotFoundException {
        String company = prompt("Enter Company: ");
        Seller seller = UserService.findSellerByName(company);
        if (seller == null){
            throw new DataNotFoundException("Company not found! Or member has been deleted.");
        }
        return seller;
    }

    private String prompt(String message) {
        System.out.print(message);
        String input = scanner.nextLine().trim();
        if (input.equalsIgnoreCase(STR_BACK)){
            throw new InvalidInputException("Cancelled");
        }
        return input;
    }

    private int toInt(String input) {
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
        }
    }
}
