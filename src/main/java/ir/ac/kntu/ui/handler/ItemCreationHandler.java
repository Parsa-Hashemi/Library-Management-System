package ir.ac.kntu.ui.handler;


import ir.ac.kntu.api.ItemHandler;
import ir.ac.kntu.exception.InvalidInputException;
import ir.ac.kntu.model.users.staff.Supporter;
import ir.ac.kntu.ui.utils.ErrorHandler;


import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class ItemCreationHandler {
    private final Map<Integer, ItemHandler> handlers = new HashMap<>();
    private static final String DASH_LINE_SEPARATOR = "-----------------------------------";

    //POLYMORPHISM
    public ItemCreationHandler(Scanner scanner) {
        handlers.put(1, new BookHandler(scanner));
        handlers.put(2, new MagazineHandler(scanner));
        handlers.put(3, new EbookHandler(scanner));
        handlers.put(4, new AudioBookHandler(scanner));
    }

    public void startItemCreation(Supporter supporter, int choice) {
        ItemHandler handler = handlers.get(choice);
        if (handler == null) {
            throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
        }
        boolean success = handler.create(supporter);
        if (success) {
           // System.out.println(ConsoleColors.GREEN + "\n[SUCCESS] Item added successfully." + ConsoleColors.RESET);
            System.out.println(DASH_LINE_SEPARATOR);
        }
    }
}
