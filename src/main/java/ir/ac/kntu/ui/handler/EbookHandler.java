package ir.ac.kntu.ui.handler;

import ir.ac.kntu.api.ItemHandler;
import ir.ac.kntu.exception.DataNotFoundException;
import ir.ac.kntu.exception.InvalidInputException;
import ir.ac.kntu.model.items.Category;
import ir.ac.kntu.model.items.digitalresource.EbookFormat;
import ir.ac.kntu.model.users.seller.Seller;
import ir.ac.kntu.model.users.staff.Supporter;
import ir.ac.kntu.repository.ItemRepository;
import ir.ac.kntu.service.items.EbookInfo;
import ir.ac.kntu.service.system.UserService;
import ir.ac.kntu.ui.utils.Validator;
import ir.ac.kntu.ui.utils.ConsoleColors;
import ir.ac.kntu.ui.utils.ErrorHandler;

import java.util.Scanner;

public class EbookHandler implements ItemHandler {
    private final Scanner scanner;
    private static final String INPUT_SIZE_PROMPT = "Enter File Size (MB): ";
    private static final String STR_BACK = "back";
    private static final String INPUT_PAGES_PROMPT = "Enter Count of pages: ";
    private static final int EBOOK_PRICE = 100_000;
    private static final String INPUT_URL_PROMPT = "Enter Download Url(https://.....): ";
    private static final String INPUT_YEAR_PROMPT = "Enter Publication Year: ";
    private static final String CANCELLED="Cancelled";

    public EbookHandler(Scanner scanner) {
        this.scanner = scanner;
    }

    @Override
    public boolean create(Supporter supporter) {
        try {
            double fileSize = getValidSize();
            int year = getValidYear();
            String url = getValidUrl();
            int pages = getValidPages();
            String format = getValidEbookFormat();
            String id = getValidItemId(3);
            String title = getValidTitle();
            String category = getValidCategory();
            Seller seller = getValidSeller();

            EbookInfo ebookInfo = new EbookInfo(id, title, year, Category.valueOf(category),
                    fileSize, url, pages, EbookFormat.valueOf(format));

            if (ItemRepository.getInstance().existsById(id)) {
                throw new InvalidInputException("An item with this ID already exists!");
            }

            supporter.addEbook(ebookInfo, seller, EBOOK_PRICE);
            seller.addItemId(id);

            System.out.println(ConsoleColors.GREEN + "[SUCCESS] Ebook created." + ConsoleColors.RESET);
            return true;

        } catch (InvalidInputException | DataNotFoundException e) {
            ErrorHandler.printError(e.getMessage());
            return false;
        }
    }

    private double getValidSize() {
        System.out.print(INPUT_SIZE_PROMPT);
        double size = toDouble(scanner.nextLine().trim());
        if (size <= 0){
            throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
        }
        return size;
    }

    private int getValidYear() {
        System.out.print(INPUT_YEAR_PROMPT);
        int year = toInt(scanner.nextLine().trim());
        if (!Validator.isValidPublishYear(year)){
            throw new InvalidInputException(ErrorHandler.INVALID_PUBLISH_YEAR);
        }
        return year;
    }

    private String getValidUrl() {
        System.out.print(INPUT_URL_PROMPT);
        String url = scanner.nextLine().trim();
        if (url.equalsIgnoreCase(STR_BACK)){
            throw new InvalidInputException(CANCELLED);
        }
        if (url.isEmpty() || !Validator.isValidDownloadUrl(url)){
            throw new InvalidInputException(ErrorHandler.INVALID_URL);
        }
        return url;
    }

    private int getValidPages() {
        System.out.print(INPUT_PAGES_PROMPT);
        return toInt(scanner.nextLine().trim());
    }

    public String getValidEbookFormat() {
        System.out.print("Enter Format(EPUB,PDF): ");
        String format = scanner.nextLine().trim();
        if (format.equalsIgnoreCase(STR_BACK)){
            throw new InvalidInputException(CANCELLED);
        }
        if (!Validator.isFormatEbook(format)){
            throw new InvalidInputException(ErrorHandler.INVALID_EBOOK_FORMAT);
        }
        return format;
    }

    private String getValidTitle() {
        System.out.print("Enter Item Title: ");
        String title = scanner.nextLine().trim();
        if (title.equalsIgnoreCase(STR_BACK)){
            throw new InvalidInputException(CANCELLED);
        }
        if (title.isEmpty()){
            throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
        }
        return title;
    }

    private String getValidCategory() {
        System.out.print("Enter Category (COMPUTER, SCIENCE, ...): ");
        String category = scanner.nextLine().trim();
        if (category.equalsIgnoreCase(STR_BACK)){
            throw new InvalidInputException(CANCELLED);
        }
        if (!Validator.isCategory(category)){
            throw new InvalidInputException(ErrorHandler.INVALID_CATEGORY);
        }
        return category;
    }

    private String getValidItemId(int choiceFinal) {
        System.out.print("Enter Item ID ((EBK|MAG|BOK|AUD)-XXXXXXXX): ");
        String id = scanner.nextLine().trim();
        if (id.equalsIgnoreCase(STR_BACK)) {
            throw new InvalidInputException(CANCELLED);
        }
        if (id.isEmpty() || !Validator.isValidItemId(id)) {
            throw new InvalidInputException(ErrorHandler.INVALID_ITEM_ID);
        }
        boolean isPatternValid = (choiceFinal == 1 && Validator.isBookPattern(id))
                || (choiceFinal == 2 && Validator.isMagPattern(id))
                || (choiceFinal == 3 && Validator.isEbookPattern(id))
                || (choiceFinal == 4 && Validator.isAudioPattern(id));
        if (!isPatternValid) {
            throw new InvalidInputException("[Error]: Invalid item ID format. Expected format: (EBK-XXXXXXXX.");
        }
        return id;
    }

    private Seller getValidSeller() throws DataNotFoundException {
        System.out.print("Enter Company: ");
        String company = scanner.nextLine().trim();
        if (company.equalsIgnoreCase(STR_BACK)){
            throw new InvalidInputException(CANCELLED);
        }
        Seller seller = UserService.findSellerByName(company);
        if (seller == null){
            throw new DataNotFoundException("Company not found!");
        }
        return seller;
    }

    private int toInt(String input) {
        try {
            if (input.equalsIgnoreCase(STR_BACK)){
                throw new InvalidInputException(CANCELLED);
            }
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
        }
    }

    private double toDouble(String input) {
        try {
            if (input.equalsIgnoreCase(STR_BACK)){
                throw new InvalidInputException(CANCELLED);
            }
            return Double.parseDouble(input);
        } catch (NumberFormatException e) {
            throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
        }
    }
}


