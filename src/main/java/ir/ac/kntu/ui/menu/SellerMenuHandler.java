package ir.ac.kntu.ui.menu;

import ir.ac.kntu.api.MenuHandler;
import ir.ac.kntu.exception.AuthenticationException;
import ir.ac.kntu.exception.DataCorruptionException;
import ir.ac.kntu.exception.InvalidInputException;
import ir.ac.kntu.exception.UserNotFoundException;
import ir.ac.kntu.model.users.seller.Seller;
import ir.ac.kntu.model.items.Item;
import ir.ac.kntu.service.auth.AuthHandler;
import ir.ac.kntu.ui.utils.ErrorHandler;
import ir.ac.kntu.service.items.ItemService;
import ir.ac.kntu.service.system.UserService;
import ir.ac.kntu.ui.utils.ConsoleColors;
import ir.ac.kntu.ui.utils.UIArt;

import java.util.Scanner;
import java.util.ArrayList;

public class SellerMenuHandler implements MenuHandler {
    private final Scanner scanner;
    private static final String STR_BACK = "back";
    private static final String BACK_COMMAND = "'back'";
    private static final String CHOOSE_OPTION = "Choose an option: ";
    private final AuthHandler authHandler;
    private static final String CANCELLED = "Cancelled";

    public SellerMenuHandler(Scanner scanner) {
        this.scanner = scanner;
        authHandler = new AuthHandler(scanner);
    }

    ///
    ///
    @Override
    public void start() {
        try {
            UIArt.printLoginSeller();
            String id = prompt("Enter your id: ");
            String password = prompt("Enter Password: ");

            validateInputs(id, password);
            authenticateSeller(id, password);

        } catch (InvalidInputException | UserNotFoundException | AuthenticationException e) {
            if (CANCELLED.equals(e.getMessage())) {
                return;
            }
            ErrorHandler.printError(e.getMessage());
        }
    }

    private void validateInputs(String id, String password) {
        if (id.isBlank() || password.isBlank()) {
            throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
        }
    }

    private void authenticateSeller(String id, String password) {
        Seller foundSeller = UserService.findSellerById(id);

        if (foundSeller != null) {
            if (!foundSeller.getPassword().equals(password)) {
                throw new InvalidInputException("The Password is wrong.");
            }
            System.out.println(ConsoleColors.GREEN + "\n[SUCCESS] Welcome back, " + foundSeller.getCompanyName() + "!" + ConsoleColors.RESET);
            manageSellerMenu(foundSeller);
            return;
        }

        if (authHandler.blackListed(id, false)) {
            throw new AuthenticationException(ErrorHandler.MEMBER_DELETED);
        }
        throw new UserNotFoundException(ErrorHandler.MEMBER_NOT_FOUND);
    }


    //    @Override
//    public void start() {
//        try {
//            UIArt.printLoginSeller();
//            String id = prompt("Enter your id: ");
//            String password = prompt("Enter Password: ");
//            boolean isBlackListed=false;
//
//            if (id.isBlank() || password.isBlank()) {
//                throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
//            }
//            Seller foundSeller = UserService.findSellerById(id);
//            if(foundSeller!=null) {
//                if(!foundSeller.getPassword().equals(password)){
//                    throw new InvalidInputException("The Password is wrong.");
//                }
//                System.out.println(ConsoleColors.GREEN + "\n[SUCCESS] Welcome back, " + foundSeller.getCompanyName() + "!" + ConsoleColors.RESET);
//                manageSellerMenu(foundSeller);
//            }
//            isBlackListed = authHandler.blackListed(id, false);
//            if(isBlackListed){
//                throw new AuthenticationException(ErrorHandler.MEMBER_DELETED);
//            }else {
//                throw new UserNotFoundException(ErrorHandler.MEMBER_NOT_FOUND);
//            }
//
//        } catch (InvalidInputException | UserNotFoundException | AuthenticationException e) {
//            if (e.getMessage().equals(CANCELLED)) {
//                return;
//            }
//            ErrorHandler.printError(e.getMessage());
//        }
//    }
    //=-----------------------------------------------------------
    private void manageSellerMenu(Seller currentSeller) {
        while (true) {
            try {
                UIArt.printSellerMenu(currentSeller);
                String choice = prompt("Type " + BACK_COMMAND + " to log out.\n" + CHOOSE_OPTION);

                if ("5".equalsIgnoreCase(choice) || choice.equalsIgnoreCase(STR_BACK)) {
                    System.out.println("[System] Logged out from seller panel.");
                    return;
                }

                processSellerChoice(toInt(choice), currentSeller);

            } catch (InvalidInputException | DataCorruptionException e) {
                if (CANCELLED.equals(e.getMessage())) {
                    return;
                }
                ErrorHandler.printError(e.getMessage());
            }
        }
    }

    private void processSellerChoice(int choice, Seller seller) {
        switch (choice) {
            case 1:
                System.out.println(ConsoleColors.CYAN + seller.getProfileDetails() + ConsoleColors.RESET);
                break;
            case 2:
                displaySellerItems(seller);
                break;
            case 3:
                seller.requestForReport();
                System.out.println(ConsoleColors.GREEN + "[Success] HTML report generated." + ConsoleColors.RESET);
                break;
            case 4:
                System.out.println(ConsoleColors.CYAN + "\n--- Wallet Info ---");
                System.out.println("Balance: $" + seller.getWalletBalance() + ConsoleColors.RESET);
                break;
            default:
                throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
        }
    }


//    private void manageSellerMenu(Seller currentSeller) {
//        while (true) {
//            try {
//                UIArt.printSellerMenu(currentSeller);
//                String choice = prompt("Type " + BACK_COMMAND + " to log out.\n" + CHOOSE_OPTION);
//                if ("5".equalsIgnoreCase(choice) || choice.equalsIgnoreCase(STR_BACK)) {
//                    System.out.println("[System] Logged out from seller panel.");
//                    return;
//                }
//
//                int choiceInt = toInt(choice);
//                switch (choiceInt) {
//                    case 1:
//                        System.out.println(ConsoleColors.CYAN + currentSeller.getProfileDetails() + ConsoleColors.RESET);
//                        break;
//                    case 2:
//                        displaySellerItems(currentSeller);
//                        break;
//                    case 3:
//                        currentSeller.requestForReport();
//                        System.out.println(ConsoleColors.GREEN + "[Success] HTML report generated successfully." + ConsoleColors.RESET);
//                        break;
//                    case 4:
//                        System.out.println(ConsoleColors.CYAN + "\n--- Wallet Info ---");
//                        System.out.println("Current Balance: $" + currentSeller.getWalletBalance() + ConsoleColors.RESET);
//                        break;
//                    default:
//                        throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
//                }
//            } catch (InvalidInputException |DataCorruptionException e) {
//                if (e.getMessage().equals(CANCELLED)) {
//                    return;
//                }
//                ErrorHandler.printError(e.getMessage());
//            }
//        }
//    }

    private void displaySellerItems(Seller currentSeller) {
        ArrayList<String> itemIds = currentSeller.getMyItemIds();
        if (itemIds.isEmpty()) {
            System.out.println(ConsoleColors.YELLOW + "  You haven't submitted any items yet." + ConsoleColors.RESET);
            return;
        }
        System.out.println("\n--- Your Items ---");
        int index = 1;
        for (String id : itemIds) {
            Item item = ItemService.findItemById(id);
            if (item != null) {
                System.out.println(ConsoleColors.GREEN + " " + index + ". " + ConsoleColors.RESET +
                        "[" + item.getId() + "] -> " + item.getTitle());
                index++;
            } else {
                throw new DataCorruptionException("Item [" + id + "] -> Data Corrupted/Missing");
            }
        }
        System.out.println(ConsoleColors.CYAN + "========================================\n" + ConsoleColors.RESET);
    }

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
        if (input.equalsIgnoreCase(STR_BACK)) {
            throw new InvalidInputException(CANCELLED);
        }
        return input;
    }
}

