package ir.ac.kntu.ui.utils;

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

import ir.ac.kntu.api.MenuHandler;
import ir.ac.kntu.exception.InvalidInputException;
import ir.ac.kntu.repository.BaseRepository;
import ir.ac.kntu.ui.menu.SellerMenuHandler;
import ir.ac.kntu.ui.menu.StaffMenuHandler;
import ir.ac.kntu.ui.menu.UserMenuHandler;

//DONE


public class UI {
    private final Scanner scanner;
    private final Map<Integer, MenuHandler> menuHandlers = new HashMap<>();

    //POLYMORPHISM
    public UI() {
        this.scanner = new Scanner(System.in);
        menuHandlers.put(1, new UserMenuHandler(scanner));
        menuHandlers.put(2, new StaffMenuHandler(scanner));
        menuHandlers.put(3, new SellerMenuHandler(scanner));
    }

    public void start() {
        System.out.println(UIArt.WELCOME_BANNER);
        while (true) {
            try {
                BaseRepository base=new BaseRepository<>("HELLO");
                String choice = prompt(base.getHello()+" "+UIArt.PORTAL_MENU);
                int choiceInt = toInt(choice);

                if (choiceInt == 4) {
                    System.out.println(ConsoleColors.CYAN + "\nGoodbye! 🔹" + ConsoleColors.RESET);
                    return;
                }


                MenuHandler handler = menuHandlers.get(choiceInt);
                if (handler != null) {
                    handler.start();
                } else {
                    throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
                }

            } catch (InvalidInputException e) {
                if (!"Cancelled".equals(e.getMessage())) {
                    ErrorHandler.printError(e.getMessage());
                }
            }
        }
    }

    private String prompt(String message) {
        System.out.print(message);
        String input = scanner.nextLine().trim();
        if (input.equalsIgnoreCase("back")) {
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