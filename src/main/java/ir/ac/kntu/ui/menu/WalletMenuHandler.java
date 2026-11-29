package ir.ac.kntu.ui.menu;

import ir.ac.kntu.api.MenuHandler;
import ir.ac.kntu.exception.DataNotFoundException;
import ir.ac.kntu.exception.InvalidInputException;
import ir.ac.kntu.model.finance.Wallet;
import ir.ac.kntu.model.users.regular.RegularUser;
import ir.ac.kntu.ui.utils.ErrorHandler;
import ir.ac.kntu.ui.utils.Validator;
import ir.ac.kntu.ui.utils.ConsoleColors;
import ir.ac.kntu.ui.utils.UIArt;

import java.time.LocalDate;
import java.util.Scanner;

import static java.lang.Double.parseDouble;

public class WalletMenuHandler implements MenuHandler {
    private final Scanner scanner;
    private static final String STR_BACK = "back";
    private static final String SHORT_DASH_LINE = "----------------------------------------";
    private RegularUser regularUser;

    public WalletMenuHandler(Scanner scanner,RegularUser regularUser) {
        this.scanner = scanner;
        this.regularUser = regularUser;
    }
    ////
    ///
    @Override
    public void start() {
        Wallet wallet = regularUser.getWallet();
        while (true) {
            try {
                UIArt.printWalletMenu();
                String choice = prompt("Enter your choice: ");


                if ("5".equals(choice)){
                    return;
                }

                processWalletChoice(choice, wallet);

                System.out.println(SHORT_DASH_LINE);
            } catch (InvalidInputException | DataNotFoundException e) {
                if ("Cancelled".equals(e.getMessage())){
                    return;
                }
                ErrorHandler.printError(e.getMessage());
            }
        }
    }


    private void processWalletChoice(String choice, Wallet wallet) {
        switch (choice) {
            case "1":
                System.out.println("\nYour balance: " + ConsoleColors.GREEN + wallet.getBalance() + " Tomans" + ConsoleColors.RESET);
                break;
            case "2":
                handleWalletDeposit(wallet);
                break;
            case "3":
                System.out.println("\n=== All Transactions ===");
                wallet.printHistory();
                break;
            case "4":
                handleWalletFilter(wallet);
                break;
            default:
                throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
        }
    }









//    @Override
//    public void start() {
//        Wallet wallet = regularUser.getWallet();
//        while (true) {
//            try {
//                UIArt.printWalletMenu();
//                String choice = prompt("Enter your choice: ");
//
//                switch (choice) {
//                    case "1":
//                        System.out.println("\nYour balance: " + ConsoleColors.GREEN + wallet.getBalance() + " Tomans" + ConsoleColors.RESET);
//                        break;
//                    case "2":
//                        handleWalletDeposit(wallet);
//                        break;
//                    case "3":
//                        System.out.println("\n=== All Transactions ===");
//                        wallet.printHistory();
//                        break;
//                    case "4":
//                        handleWalletFilter(wallet);
//                        break;
//                    case "5":
//                        return;
//                    default:
//                        throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
//                }
//                System.out.println(SHORT_DASH_LINE);
//            } catch (InvalidInputException |DataNotFoundException e) {
//                if (e.getMessage().equals("Cancelled")){
//                    return;
//                }
//                ErrorHandler.printError(e.getMessage());
//            }
//        }
//    }

    private void handleWalletFilter(Wallet wallet) {
        String startInput = prompt("Enter Start Date (YYYY-MM-DD): ");
        String endInput = prompt("Enter End Date (YYYY-MM-DD): ");

        if (!Validator.isDate(startInput) || !Validator.isDate(endInput)) {
            throw new InvalidInputException("[Error]: Invalid date format. Use YYYY-MM-DD.");
        }

        LocalDate startDate =LocalDate.parse(startInput);
        LocalDate endDate = LocalDate.parse(endInput);

        try {
            wallet.printHistoryFiltered(
                    startDate.atStartOfDay(),
                    endDate.atTime(23, 59, 59)
            );
        } catch (DataNotFoundException | InvalidInputException e){
            throw e;
        }

        System.out.println(SHORT_DASH_LINE);
    }

    private void handleWalletDeposit(Wallet wallet) {
        String amountInput = prompt("Enter deposit amount (Tomans): ");
        double amount = parseDouble(amountInput);

        if (amount <= 0) {
            throw new InvalidInputException("Deposit amount must be a positive number.");
        }

        wallet.deposit(amount);
        System.out.println(ConsoleColors.GREEN + "\n[Success]: " + amount + " Tomans added to your wallet." + ConsoleColors.RESET);
        System.out.println(SHORT_DASH_LINE);
    }


    private String prompt(String message) {
        System.out.print(message);
        String input = scanner.nextLine().trim();
        if (input.equalsIgnoreCase(STR_BACK)){
            throw new InvalidInputException("Cancelled");
        }
        return input;
    }


}

