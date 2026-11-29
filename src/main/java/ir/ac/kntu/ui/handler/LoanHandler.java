package ir.ac.kntu.ui.handler;

import ir.ac.kntu.exception.AccessDeniedException;
import ir.ac.kntu.exception.DataNotFoundException;
import ir.ac.kntu.exception.InvalidInputException;
import ir.ac.kntu.exception.OutstandingFineException;
import ir.ac.kntu.exception.ReservationLimitExceededException;
import ir.ac.kntu.model.items.Item;
import ir.ac.kntu.model.users.regular.RegularUser;
import ir.ac.kntu.repository.ItemRepository;
import ir.ac.kntu.repository.ReservationRepository;
import ir.ac.kntu.ui.utils.Validator;
import ir.ac.kntu.ui.utils.ConsoleColors;
import ir.ac.kntu.ui.utils.ErrorHandler;
import ir.ac.kntu.ui.utils.UIArt;

import java.util.ArrayList;
import java.util.Scanner;

public class LoanHandler {
    private final Scanner scanner;
    private static final String STR_BACK = "back";
    private static final String SHORT_DASH_LINE = "----------------------------------------";
    private static final String CHOOSE_OPTION_PROMPT = "Enter your choice: ";
    private static final String CANCELLED="Cancelled";

    public LoanHandler(Scanner scanner) {
        this.scanner = scanner;
    }
    public void loanItemForUser(RegularUser regularUser) {
        while (true) {
            try {
                UIArt.printLoanMenu();
                int menuChoice = toInt(prompt(CHOOSE_OPTION_PROMPT));

                if (processLoanMenu(menuChoice, regularUser)) {
                    return;
                }
            } catch (InvalidInputException | DataNotFoundException e) {
                if (CANCELLED.equals(e.getMessage())){
                    return;
                }
                ErrorHandler.printError(e.getMessage());
            }
        }
    }


    private boolean processLoanMenu(int choice, RegularUser user) {
        switch (choice) {
            case 1:
                handleLoanProcess(user);
                break;
            case 2:
                handleReturnProcess(user);
                break;
            case 3:
                user.printBorrowedItems();
                System.out.println(SHORT_DASH_LINE);
                break;
            case 4:
                handleRenewProcess(user);
                break;
            case 5:
                return true;
            default:
                throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
        }
        return false;
    }
























//    public void loanItemForUser(RegularUser regularUser) {
//        while (true) {
//            try {
//                UIArt.printLoanMenu();
//                String menuInput = prompt(CHOOSE_OPTION_PROMPT);
//                int menuChoice = toInt(menuInput);
//                switch (menuChoice) {
//                    case 1:
//                        handleLoanProcess(regularUser);
//                        break;
//                    case 2:
//                        handleReturnProcess(regularUser);
//                        break;
//                    case 3:
//                        regularUser.printBorrowedItems();
//                        System.out.println(SHORT_DASH_LINE);
//                        break;
//                    case 4:
//                        handleRenewProcess(regularUser);
//                        break;
//                    case 5:
//                        return;
//                    default:
//                        throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
//                }
//            } catch (InvalidInputException | DataNotFoundException e) {
//                if(e.getMessage().equals(CANCELLED)){
//                    return;
//                }
//                ErrorHandler.printError(e.getMessage());
//            }
//        }
//    }
    //-------------------------------------------------------------------------
    private void handleLoanProcess(RegularUser regularUser) {
        validateLoanFine(regularUser);
        ArrayList<Item> allItems = ItemRepository.getInstance().getAllItems();
        if (allItems.isEmpty()) {
            throw new DataNotFoundException("No items available in the library.");
        }

        while (true) {
            try {
                displayAvailableItems(regularUser);

                String itemId = prompt("Enter Item ID to borrow (or type 'back' to return): ");
                processLoanRequest(itemId, regularUser);
                break;
            } catch (AccessDeniedException | DataNotFoundException
                     | InvalidInputException
                     | ReservationLimitExceededException e) {
                handleLoanException(e);
                if (CANCELLED.equals(e.getMessage())){
                    break;
                }
            }
        }
    }

    private void validateLoanFine(RegularUser user) {
        if (user.calculateTotalFine() > 0) {
            throw new OutstandingFineException(user.calculateTotalFine());
        }
        if (ItemRepository.getInstance().getAllItems().isEmpty()) {
            throw new DataNotFoundException("No items available in the library.");
        }
    }

    private void displayAvailableItems(RegularUser user) {
        UIArt.printLoanItem();
        System.out.println("Available Items in Library:");
        System.out.println(SHORT_DASH_LINE);

        ArrayList<Item> allItems = ItemRepository.getInstance().getAllItems();

        for (Item item : allItems) {
//            if(item.getCopiesAvailable() > 0)
//                System.out.println(item.getId());
            boolean canBorrow = ReservationRepository.getInstance()
                    .canUserBorrow(item.getId(), user.getId());
            if (item.getCopiesAvailable() > 0 && canBorrow) {
                System.out.println("  ID: [" + ConsoleColors.YELLOW + item.getId() + ConsoleColors.RESET + "]  |  Title: " + item.getTitle());
            }
        }
        System.out.println(SHORT_DASH_LINE);
    }

    private void handleLoanException(RuntimeException exception) {
        if (!CANCELLED.equals(exception.getMessage())) {
            ErrorHandler.printError(exception.getMessage());
            System.out.println(SHORT_DASH_LINE);
        }
    }

    private void processLoanRequest(String itemId, RegularUser user) {
        if (!Validator.isValidItemId(itemId)) {
            throw new InvalidInputException(ErrorHandler.INVALID_ITEM_ID);
        }

        user.loanItem(itemId);

        System.out.println(ConsoleColors.GREEN + "\n[Success]: Item added." + ConsoleColors.RESET);
        System.out.println(SHORT_DASH_LINE);
    }










    //--------------------------------------------------------------------------

//    private void handleLoanProcess(RegularUser regularUser) {
//        if (regularUser.calculateTotalFine() > 0) {
//            throw new OutstandingFineException(regularUser.calculateTotalFine());
//        }
//        ArrayList<Item> allItems = ItemRepository.getInstance().getAllItems();
//        if (allItems.isEmpty()) {
//            throw new DataNotFoundException("No items available in the library.");
//        }
//        while (true) {
//            try {
//                UIArt.printLoanItem();
//                System.out.println("Available Items in Library:");
//                System.out.println(SHORT_DASH_LINE);
//                ArrayList<Reservation> activeReservations = ReservationRepository.getInstance().getActiveReservations();
//                for (Item item : allItems) {
//                    if (item.getCopiesAvailable() > 0) {
//                        Reservation firstInQueue = null;
//                        for (Reservation res : activeReservations) {
//                            if (res.getItemId().equals(item.getId())) {
//                                firstInQueue = res;
//                                break;
//                            }
//                        }
//                        if (firstInQueue == null || firstInQueue.getUserId().equals(regularUser.getId())) {
//                            System.out.println("  ID: [" + ConsoleColors.YELLOW + item.getId() + ConsoleColors.RESET + "]  |  Title: " + item.getTitle());
//                        }
//                    }
//                }
//                System.out.println(SHORT_DASH_LINE);
//                String itemId = prompt("Enter Item ID to borrow (or type 'back' to return): ");
//                if (!Validator.isValidItemId(itemId)) {
//                    throw new InvalidInputException(ErrorHandler.INVALID_ITEM_ID);
//                }
//                regularUser.loanItem(itemId);
//                for (Reservation res : ReservationRepository.getInstance().getReservationsByUserId(regularUser.getId())) {
//                    if (res.getItemId().equals(itemId)) {
//                        ReservationRepository.getInstance().removeReservation(res);
//                    }
//                }
//                System.out.println(ConsoleColors.GREEN + "\n[Success]: The item has been successfully added to your account." + ConsoleColors.RESET);
//                System.out.println(SHORT_DASH_LINE);
//                break;
//            } catch (RuntimeException e) {
//                if (!e.getMessage().equals(CANCELLED)) {
//                    ErrorHandler.printError(e.getMessage());
//                } else {
//                    break;
//                }
//                System.out.println(SHORT_DASH_LINE);
//            }
//        }
//    }


    private void handleReturnProcess(RegularUser regularUser) {
        ArrayList<String> ids = regularUser.getBorrowedItemIds();
        if (ids.isEmpty()) {
            throw new DataNotFoundException("You don't have any items to return.");
        }
        while (true) {
            try {
                UIArt.printReturnItem();
                int count = 1;
                for (String id : ids) {
                    System.out.print("[" + count + "] " + ConsoleColors.YELLOW + id + ConsoleColors.RESET + "\n");
                    count++;
                }
                String itemId = prompt("Enter Item ID to return: ");
                if (!Validator.isValidItemId(itemId)) {
                    throw new InvalidInputException(ErrorHandler.INVALID_ITEM_ID);
                }
                regularUser.returnItem(itemId);

                System.out.println(ConsoleColors.GREEN + "\nSuccess: The item has been successfully returned." + ConsoleColors.RESET);
                System.out.println(SHORT_DASH_LINE);
                break;
            } catch (DataNotFoundException|InvalidInputException e) {
                if (e.getMessage().equals(CANCELLED)) {
                    break;
                }
                ErrorHandler.printError(e.getMessage());
                System.out.println(SHORT_DASH_LINE);
            }
        }
    }

    /////////////////////////////////////////







    private void handleRenewProcess(RegularUser user) {
        ArrayList<String> itemIds = user.getBorrowedItemIds();
        if (itemIds.isEmpty()) {
            throw new DataNotFoundException("You have not borrowed any items to renew.");
        }

        while (true) {
            try {
                displayBorrowedItems(user, itemIds);

                String selected = prompt("\nEnter the number of the item to RENEW: ");
                processRenewal(selected, itemIds, user);
                break;
            } catch (DataNotFoundException | InvalidInputException e) {
                if (CANCELLED.equals(e.getMessage())){
                    break;
                }
                ErrorHandler.printError(e.getMessage());
                System.out.println(SHORT_DASH_LINE);
            }
        }
    }

    private void displayBorrowedItems(RegularUser user, ArrayList<String> itemIds) {
        System.out.println("\n--- Your Borrowed Items ---");
        for (int i = 0; i < itemIds.size(); i++) {
            String id = itemIds.get(i);
            String dueDate = user.getBorrowedItems().get(id).toString();
            System.out.println((i + 1) + ". Item ID: " + ConsoleColors.YELLOW + id +
                    ConsoleColors.RESET + " | Due Date: " + dueDate);
        }
    }

    private void processRenewal(String selected, ArrayList<String> itemIds, RegularUser user) {
        int index = toInt(selected);
        if (index < 1 || index > itemIds.size()) {
            throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
        }
        String itemId = itemIds.get(index - 1);
        user.renewItemExpiry(itemId);
    }

//    private void handleRenewProcess(RegularUser regularUser) {
//        ArrayList<String> itemIds = regularUser.getBorrowedItemIds();
//        if (itemIds.isEmpty()) {
//            throw new DataNotFoundException("You have not borrowed any items to renew.");
//        }
//        while (true) {
//            try {
//                System.out.println("\n--- Your Borrowed Items ---");
//                int index = 1;
//                for (String id : itemIds) {
//                    System.out.println(index + ". Item ID: " + ConsoleColors.YELLOW + id + ConsoleColors.RESET + " | Due Date: " + regularUser.getBorrowedItems().get(id));
//                    index++;
//                }
//                String selected = prompt("\nEnter the number of the item you want to RENEW (1, 2, ...): ");
//                int selectedIndex = toInt(selected);
//
//                if (selectedIndex < 1 || selectedIndex > itemIds.size()) {
//                    throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
//                }
//                String itemIdToRenew = itemIds.get(selectedIndex - 1);
//                regularUser.renewItemExpiry(itemIdToRenew);
//                break;
//
//            } catch (DataNotFoundException|InvalidInputException e) {
//                if (e.getMessage().equals(CANCELLED)) {
//                    break;
//                }
//                ErrorHandler.printError(e.getMessage());
//                System.out.println(SHORT_DASH_LINE);
//            }
//        }
//    }
    ////////////////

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
