package ir.ac.kntu.ui.menu;

import ir.ac.kntu.api.MenuHandler;
import ir.ac.kntu.exception.*;

import ir.ac.kntu.model.users.regular.RegularUser;
import ir.ac.kntu.model.users.seller.Seller;
import ir.ac.kntu.model.users.staff.Manager;
import ir.ac.kntu.model.users.staff.Supporter;

import ir.ac.kntu.repository.UserRepository;
import ir.ac.kntu.service.auth.AuthHandler;
import ir.ac.kntu.ui.utils.ErrorHandler;

import ir.ac.kntu.service.system.UserService;
import ir.ac.kntu.ui.utils.Validator;
import ir.ac.kntu.ui.utils.ConsoleColors;
import ir.ac.kntu.ui.utils.UIArt;
import ir.ac.kntu.ui.handler.ItemCreationHandler;

import java.util.ArrayList;

import java.util.Scanner;

//DONE!

public class StaffMenuHandler implements MenuHandler {
    private final Scanner scanner;
    private static final String STR_BACK = "back";
    private final AuthHandler authHandler;
    private final MessageManagementHandler messageHandler;
    private static final String CANCELLED = "Cancelled";

    public StaffMenuHandler(Scanner scanner) {
        this.scanner = scanner;
        authHandler = new AuthHandler(scanner);
        messageHandler = new MessageManagementHandler(scanner);
    }

    @Override
    public void start() {
        while (true) {
            try {
                System.out.println(UIArt.STAFF_LOGIN_BANNER);
                String staffId = prompt("Enter Staff ID: ");
                String password = prompt("Enter Password: ");

                validateStaffLoginInput(staffId, password);
                performAuthentication(staffId, password);
                return;

            } catch (InvalidInputException e) {
                if (CANCELLED.equals(e.getMessage())) {
                    return;
                }
                ErrorHandler.printError(e.getMessage());
            } catch (UserNotFoundException | AuthenticationException e) {
                ErrorHandler.printError(e.getMessage());
            }
        }
    }

    private void validateStaffLoginInput(String id, String password) {
        if (id.isBlank() || password.isBlank()) {
            throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
        }
        if (!Validator.isValidSupporterId(id) && !Validator.isValidManagerId(id)) {
            throw new InvalidInputException("The Id is not valid. (Expected SUP-XXXX | MGR-XXXX )");
        }
    }

    private void performAuthentication(String id, String password) {
        boolean isBlackListed = authHandler.blackListed(id, false);

        Manager manager = UserService.loginManager(id, password);
        if (manager != null) {
            new ManagerMenuHandler(scanner, manager).start();
            return;
        }

        Supporter supporter = UserService.loginSupporterWithId(id, password);
        if (supporter != null) {
            supporterMenu(supporter);
            return;
        }

        if (isBlackListed) {
            throw new AuthenticationException(ErrorHandler.MEMBER_DELETED);
        }
        throw new UserNotFoundException(ErrorHandler.MEMBER_NOT_FOUND);
    }

    private void supporterMenu(Supporter supporter) {
        while (true) {
            try {
                System.out.print(UIArt.SUPPORTER_DASHBOARD);
                String choice = prompt("Enter your choice: ");

                if (!executeSupporterOption(choice, supporter)) {
                    return;
                }

            } catch (InvalidInputException | DataNotFoundException | DuplicateUsernameException e) {
                if (e.getMessage().equals(CANCELLED)) {
                    return;
                }
                ErrorHandler.printError(e.getMessage());
            }
        }
    }

    private boolean executeSupporterOption(String choice, Supporter supporter) {
        switch (choice) {
            case "1" -> addItemBySupporter(supporter);
            case "2" -> messageHandler.handleRequests(supporter);
            case "3" -> viewSortedPenalties();
            case "4" -> handleViewRecentLoans(supporter);
            case "5" -> addSeller();
            case "6" -> {
                System.out.println(ConsoleColors.YELLOW + "\n[INFO] Logged out." + ConsoleColors.RESET);
                return false;
            }
            default -> throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
        }
        return true;
    }

    private void addSeller() {
        try {
            System.out.println(ConsoleColors.BLUE_BOLD + "=== Add New Seller (Company) ===" + ConsoleColors.RESET);
            String companyName = prompt("Enter Company Name: ");
            if (companyName.isBlank()) {
                throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
            }
            Seller seller = UserService.findSellerByName(companyName);
            if (seller != null) {
                throw new DuplicateUsernameException("There is a seller with this username.");
            }

            System.out.print("The seller username is: SEL-" + companyName + "\n");
            String username = "SEL-" + companyName;

            String password = prompt("Enter Seller Password: ");
            if (!Validator.isValidPassword(password)) {
                throw new InvalidInputException(ErrorHandler.INVALID_PASSWORD);
            }

            System.out.println(ConsoleColors.GREEN + "\n[SUCCESS] Seller '" + companyName + "' registered successfully!" + ConsoleColors.RESET);
            UserRepository.getInstance().addSeller(new Seller(username, password, companyName));
            System.out.println("-----------------------------------");
        } catch (InvalidInputException e) {
            if (e.getMessage().equals(CANCELLED)) {
                return;
            }
            ErrorHandler.printError(e.getMessage());
        }
    }

    private void handleViewRecentLoans(Supporter supporter) {
        UIArt.printRecentLoans();
        ArrayList<String> recentLoans = supporter.viewRecentLoansHistory();
        if (recentLoans.isEmpty()) {
            UIArt.printNoLoansFound();
            UIArt.printRecentLoansFooter();
            return;
        }
        for (int i = 0; i < recentLoans.size(); i++) {
            String[] data = recentLoans.get(i).split(",");
            String itemId = data[0];
            String userId = data[1];
            java.time.LocalDate dueDate = java.time.LocalDate.parse(data[2]);
            UIArt.printLoanRow(i + 1, itemId, userId, dueDate);
        }
        UIArt.printRecentLoansFooter();
    }

    private void viewSortedPenalties() {
        UIArt.printPenaltiesHeader();
        ArrayList<RegularUser> sortedUsers = UserService.getUsersSortedByFine();
        ArrayList<RegularUser> usersWithFines = new ArrayList<>();
        for (RegularUser user : sortedUsers) {
            if (user.calculateTotalFine() > 0) {
                usersWithFines.add(user);
            }
        }
        if (usersWithFines.isEmpty()) {
            UIArt.printNoPenaltiesFound();
        } else {
            for (int i = 0; i < usersWithFines.size(); i++) {
                RegularUser user = usersWithFines.get(i);
                UIArt.printUserPenaltyRow(i + 1, user, user.calculateTotalFine());
            }
        }
        UIArt.printPenaltiesFooter();
    }

    private void addItemBySupporter(Supporter currentSupporter) {
        while (true) {
            try {
                String type = prompt(UIArt.ADD_ITEM_MENU);
                if ("5".equals(type)) {
                    return;
                }
                int choice = toInt(type);
                if (choice < 1 || choice > 4) {
                    throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
                }
                new ItemCreationHandler(scanner).startItemCreation(currentSupporter, choice);
            } catch (InvalidInputException e) {
                if (e.getMessage().equals(CANCELLED)) {
                    return;
                }
                ErrorHandler.printError(e.getMessage());
            }
        }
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
