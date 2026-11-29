package ir.ac.kntu.ui.handler;
import ir.ac.kntu.exception.BlacklistedIdException;
import ir.ac.kntu.exception.DataNotFoundException;
import ir.ac.kntu.exception.InvalidInputException;
import ir.ac.kntu.exception.OutstandingFineException;
import ir.ac.kntu.model.users.regular.RegularUser;
import ir.ac.kntu.ui.utils.ConsoleColors;
import ir.ac.kntu.ui.utils.ErrorHandler;
import ir.ac.kntu.ui.utils.UIArt;

import java.util.Map;
import java.util.Scanner;

public class FineHandler {
    private final Scanner scanner;
    private static final String STR_BACK = "back";
    private static final String SHORT_DASH_LINE = "----------------------------------------";

    public FineHandler(Scanner scanner) {
        this.scanner = scanner;
    }

    public void manageFinesAndDebts(RegularUser regularUser) {
        while (true) {
            try {
                UIArt.printFineHeader();
                Map<String, Double> fines = regularUser.getFinesMap();
                if (fines.isEmpty()) {
                    System.out.println("  You have no outstanding fines. Great job!");
                    UIArt.printFineFooter(0);
                    prompt("Press Enter to return: ");
                    return;
                }
                printFinedItemsList(fines);
                UIArt.printFineFooter(regularUser.calculateTotalFine());
                String choice = prompt("Enter Item ID to pay (or 'back'): ");
                if (!fines.containsKey(choice)) {
                    throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
                }

                regularUser.paySingleItemFine(choice, fines.get(choice));

                System.out.println(ConsoleColors.GREEN + "\n[Success]: Fine paid." + ConsoleColors.RESET);
                System.out.println(SHORT_DASH_LINE);

            } catch (DataNotFoundException | InvalidInputException | BlacklistedIdException | OutstandingFineException e) {
                if (e.getMessage().equals("Cancelled")) {
                    return;
                }
                ErrorHandler.printError(e.getMessage());
            }
        }
    }

    private void printFinedItemsList(Map<String, Double> fines) {
        int counter = 1;
        for (Map.Entry<String, Double> entry : fines.entrySet()) {
            String id = entry.getKey();
            Double amount = entry.getValue();
            System.out.println("  " + counter + ". Item ID: " + ConsoleColors.YELLOW + id +
                    ConsoleColors.RESET + " | Fine: " + ConsoleColors.RED + amount +
                    ConsoleColors.RESET + " Tomans");
            counter++;
        }
    }

    private String prompt(String message) {
        System.out.print(message);
        String input = scanner.nextLine().trim();
        if (input.equalsIgnoreCase(STR_BACK)){
            throw new InvalidInputException("Cancelled");
        }
        return input;
    }















































//    public void manageFinesAndDebts(RegularUser regularUser) {
//        while (true) {
//            FineSummary summary = calculateUserFines(regularUser);
//            UIArt.printFineHeader();
//
//            if (summary.items.isEmpty()) {
//                System.out.println("  You have no outstanding fines. Great job!");
//                UIArt.printFineFooter(0);
//                System.out.print("\nPress Enter to return: ");
//                scanner.nextLine();
//                return;
//            }
//            printFinedItemsList(summary);
//            UIArt.printFineFooter(summary.totalFine);
//
//            if (processFinePayment(regularUser, summary)) {
//                return;
//            }
//        }
//    }
//
//    private FineSummary calculateUserFines(RegularUser regularUser) {
//        ArrayList<String> finedItems = new ArrayList<>();
//        ArrayList<Double> finedAmounts = new ArrayList<>();
//        double totalFine = 0;
//
//        for (String itemId : regularUser.getBorrowedItemIds()) {
//            double fine = regularUser.calculateFineForItem(itemId);
//            if (fine > 0) {
//                finedItems.add(itemId);
//                finedAmounts.add(fine);
//                totalFine += fine;
//            }
//        }
//        return new FineSummary(finedItems, finedAmounts, totalFine);
//    }
//
//    private void printFinedItemsList(FineSummary summary) {
//        int counter = 1;
//        for (int i = 0; i < summary.items.size(); i++) {
//            System.out.println("  " + counter + ". Item ID: " + ConsoleColors.YELLOW + summary.items.get(i) + ConsoleColors.RESET + " | Fine: " + ConsoleColors.RED + summary.amounts.get(i) + ConsoleColors.RESET + " Tomans");
//            counter++;
//        }
//    }
//
//    private boolean processFinePayment(RegularUser regularUser, FineSummary summary) {
//        System.out.print("Enter item number to pay (or 'back'): ");
//        String menuInput = scanner.nextLine().replaceAll(REGEX_SPACE, "").trim();
//        if (menuInput.equalsIgnoreCase(STR_BACK)) {
//            return true;
//        }
//        int choice = toInt(menuInput, -1);
//        if (choice < 1 || choice > summary.items.size()) {
//            ErrorHandler.printError(ConsoleColors.RED_BOLD + ErrorHandler.INVALID_INPUT + ConsoleColors.RESET);
//            return false;
//        }
//
//        String selectedItemId = summary.items.get(choice - 1);
//        double selectedItemFine = summary.amounts.get(choice - 1);
//
//        if (regularUser.paySingleItemFine(selectedItemId, selectedItemFine)) {
//            System.out.println(ConsoleColors.GREEN + "\n[SUCCESS] Fine for item " + selectedItemId + " has been paid!" + ConsoleColors.RESET);
//            System.out.println(SHORT_DASH_LINE);
//            return true;
//        }
//        return false;
//    }
//
//    private record FineSummary(ArrayList<String> items, ArrayList<Double> amounts, double totalFine) {
//    }
//
//    private int toInt(String input, int defaultValue) {
//        try {
//            return Integer.parseInt(input);
//        } catch (NumberFormatException e) {
//            return defaultValue;
//        }
//    }
}