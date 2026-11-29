package ir.ac.kntu.ui.handler;

import ir.ac.kntu.api.ItemHandler;
import ir.ac.kntu.exception.DataNotFoundException;
import ir.ac.kntu.exception.InvalidInputException;
import ir.ac.kntu.model.items.Category;
import ir.ac.kntu.model.users.seller.Seller;
import ir.ac.kntu.model.users.staff.Supporter;
import ir.ac.kntu.repository.ItemRepository;
import ir.ac.kntu.service.items.BookInfo;
import ir.ac.kntu.service.system.DayContainer;
import ir.ac.kntu.service.system.UserService;
import ir.ac.kntu.ui.utils.Validator;
import ir.ac.kntu.ui.utils.ConsoleColors;
import ir.ac.kntu.ui.utils.ErrorHandler;

import java.util.Scanner;

public class BookHandler implements ItemHandler {
    private final Scanner scanner;
    private static final int BOOK_PRICE = 400_000;
    private static final String STR_BACK = "back";
    private static final String INPUT_PAGES_PROMPT = "Enter Count of pages: ";
    private static final String INPUT_AUTHOR_PROMPT = "Enter Author Name: ";
    private static final String CANCELLED="Cancelled";

    public BookHandler(Scanner scanner) {
        this.scanner = scanner;
    }

    @Override
    public boolean create(Supporter supporter) {
        try {
            String id = getValidItemId(1);
            String title = getValidTitle();
            Seller targetSeller = getValidSeller();
            String category = getValidCategory();
            String author = getValidAuthor();
            int countPages = getValidPages();
            String isbn = getValidIsbnCode();
            int copies = getValidCopies();

            BookInfo bookInfo = new BookInfo(
                    id, copies, title,
                    DayContainer.getCurrentDate().getYear(),
                    Category.valueOf(category), countPages, author, isbn
            );
            if (ItemRepository.getInstance().existsById(id)) {
                throw new InvalidInputException("An item with this ID already exists!");
            }

            supporter.addBook(bookInfo, targetSeller, BOOK_PRICE);
            targetSeller.addItemId(id);

            System.out.println(ConsoleColors.GREEN + "[SUCCESS] Book created." + ConsoleColors.RESET);
            return true;

        } catch (InvalidInputException | DataNotFoundException e) {
            ErrorHandler.printError(e.getMessage());
            return false;
        }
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
        if (category.isEmpty() || !Validator.isCategory(category)){
            throw new InvalidInputException(ErrorHandler.INVALID_CATEGORY);
        }
        return category;
    }

    private String getValidItemId(int choiceFinal) {
        System.out.print("Enter Item ID ((EBK|MAG|BOK|AUD)-XXXXXXXX): ");
        String id = scanner.nextLine().trim();
        if (id.equalsIgnoreCase(STR_BACK)){
            throw new InvalidInputException(CANCELLED);
        }
        if (id.isEmpty() || !Validator.isValidItemId(id)){
            throw new InvalidInputException(ErrorHandler.INVALID_ITEM_ID);
        }

        boolean isPatternValid = (choiceFinal == 1 && Validator.isBookPattern(id))
                || (choiceFinal == 2 && Validator.isMagPattern(id))
                || (choiceFinal == 3 && Validator.isEbookPattern(id))
                || (choiceFinal == 4 && Validator.isAudioPattern(id));
        if (!isPatternValid){
            throw new InvalidInputException("[Error]: Invalid item ID format. Expected format: (BOK-XXXXXXXX) .");
        }
        return id;
    }

    private Seller getValidSeller()  {
        System.out.print("Enter Company: ");
        String company = scanner.nextLine().trim();
        if (company.equalsIgnoreCase(STR_BACK)){
            throw new InvalidInputException(CANCELLED);
        }
        if (company.isEmpty()){
            throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
        }

        Seller targetSeller = UserService.findSellerByName(company);
        if (targetSeller == null){
            throw new DataNotFoundException("Company not found!");
        }
        return targetSeller;
    }

    private String getValidIsbnCode() {
        System.out.print("Enter ISBN( 978XXXXXXXXXX | 979XXXXXXXXXX ): ");
        String isbn = scanner.nextLine().trim();
        if (isbn.equalsIgnoreCase(STR_BACK)){
            throw new InvalidInputException(CANCELLED);
        }
        if (!Validator.isValidISBN(isbn)){
            throw new InvalidInputException(ErrorHandler.INVALID_ISBN);
        }
        return isbn;
    }

    private String getValidAuthor() {
        System.out.print(INPUT_AUTHOR_PROMPT);
        String author = scanner.nextLine().trim();
        if (author.equalsIgnoreCase(STR_BACK)){
            throw new InvalidInputException(CANCELLED);
        }
        if (!Validator.isValidName(author)){
            throw new InvalidInputException(ErrorHandler.INVALID_AUTHOR_NAME);
        }
        return author;
    }

    private int getValidPages() {
        System.out.print(INPUT_PAGES_PROMPT);
        return toInt(scanner.nextLine().trim());
    }

    private int getValidCopies() {
        System.out.print("Enter Available Copies: ");
        return toInt(scanner.nextLine().trim());
    }

    private int toInt(String input) {
        try {
            int val = Integer.parseInt(input);
            if (val <= 0){
                throw new NumberFormatException();
            }
            return val;
        } catch (NumberFormatException e) {
            throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
        }
    }
}
