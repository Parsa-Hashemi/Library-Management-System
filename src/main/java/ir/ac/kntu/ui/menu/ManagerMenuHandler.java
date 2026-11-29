package ir.ac.kntu.ui.menu;

import ir.ac.kntu.api.MenuHandler;
import ir.ac.kntu.exception.*;

import ir.ac.kntu.model.items.Item;

import ir.ac.kntu.model.users.User;
import ir.ac.kntu.model.users.regular.RegularUser;

import ir.ac.kntu.model.users.staff.Manager;

import ir.ac.kntu.repository.ItemRepository;
import ir.ac.kntu.repository.UserRepository;
import ir.ac.kntu.ui.utils.ErrorHandler;
import ir.ac.kntu.service.system.SystemSettings;

import ir.ac.kntu.ui.utils.ConsoleColors;
import ir.ac.kntu.ui.utils.UIArt;
import ir.ac.kntu.ui.handler.UserSearchHandler;


import java.util.*;

public class ManagerMenuHandler implements MenuHandler {
    private final Scanner scanner;
    private final Manager loggedInManager;
    private final SupporterCreationHandler supporterCreationHandler;
    private final ManagerRemovalHandler managerRemovalHandler;
    private final ItemRowPrinter itemPrinter;
    private static final String STR_BACK = "back";
    private static final String DASH_LINE_SEPARATOR = "---------------------------------------------------";
    private static final String CANCELLED = "Cancelled";
    private final UserUpdateHandler updateHandler;
    private final ManagerCreationHandler managerCreationHandler;
    private final UserRemovalHandler userRemovalHandler;
    private final UserListHandler userListHandler;
    private final SupporterDepartmentHandler deptHandler;
    private final ArtManagement userArt;

    public ManagerMenuHandler(Scanner scanner, Manager loggedInManager) {
        this.scanner = scanner;
        this.loggedInManager = loggedInManager;
        updateHandler = new UserUpdateHandler(scanner);
        managerRemovalHandler = new ManagerRemovalHandler(scanner);
        supporterCreationHandler = new SupporterCreationHandler(scanner);
        userRemovalHandler = new UserRemovalHandler(scanner);
        deptHandler = new SupporterDepartmentHandler(scanner);
        userListHandler = new UserListHandler(scanner);
        managerCreationHandler = new ManagerCreationHandler(scanner);
        itemPrinter = new ItemRowPrinter("HELLO");
        userArt = new ArtManagement("HELLO");
    }

    @Override
    public void start() {

        runWithExceptionHandler(() -> {
            while (true) {
                System.out.println(UIArt.MANAGER_DASHBOARD_BANNER);
                String choice = prompt(ConsoleColors.CYAN_BOLD + "> Choose an option: " + ConsoleColors.RESET);


                int choiceFinal = toInt(choice);
                if (processManagerOption(choiceFinal)) {
                    return;
                }
            }
        });
    }

    private boolean processManagerOption(int choice) {
        switch (choice) {
            case 1:
                handleStaffManagement(loggedInManager);
                break;
            case 2:
                viewFinancialReport(loggedInManager);
                break;
            case 3:
                viewAllItems();
                break;
            case 4:
                viewAllUsers();
                break;
            case 5:
                viewAndChangeSettings();
                break;
            case 6:
                handleUserSearch(loggedInManager);
                break;
            case 7: {
                System.out.println(ConsoleColors.YELLOW + "\n[INFO] Manager logged out." + ConsoleColors.RESET);
                return true;
            }
            default:
                throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
        }
        return false;
    }

    private void handleUserSearch(Manager manager) {
        runWithExceptionHandler(() -> {
            UserSearchHandler searchHandler = new UserSearchHandler(scanner);
            User selectedUser = searchHandler.execute();

            if (selectedUser != null) {
                showUserDetails(selectedUser, manager);
            }
        });
    }

    private void showUserDetails(User user, Manager loggedInManager) {
        System.out.println("\n--- User Details ---");
        System.out.println(ConsoleColors.CYAN + "Name: " + user.getFirstName() + " " + user.getLastName() + ConsoleColors.RESET);
        System.out.println(ConsoleColors.CYAN + "ID: " + user.getId() + ConsoleColors.RESET);
        System.out.println(ConsoleColors.CYAN + "Status: " + (user.isActive() ? "Active" : "Inactive") + ConsoleColors.RESET);

        String choice = prompt("\nDo you want to manage this user? (y/n): ");

        if (choice.equalsIgnoreCase("y")) {
            manageSelectedUser(user, loggedInManager);
        }
    }

    private void manageSelectedUser(User user, Manager loggedInManager) {
        if (user instanceof Manager manager && !isManagerUnder(loggedInManager, manager)) {
            throw new AccessDeniedException("Access Denied: You cannot modify this manager.");
        }
        runWithExceptionHandler(() -> {
            while (true) {
                printManageUserMenu(user);
                String choice = prompt("> Choose an option: ");
                if (executeUserChoice(user, choice)) {
                    break;
                }
            }
        });
    }

    private boolean executeUserChoice(User user, String choice) {
        switch (choice) {
            case "1":
                updateHandler.toggleUserStatus(user);
                break;
            case "2":
                updateHandler.updatePassword(user);
                break;
            case "3":
                updateHandler.updatePersonalInfo(user);
                break;
            case "4":
                updateHandler.updateUserId(user);
                break;
            case "5":
                return handleExtraOptions(user, true);
            case "6":
                return handleExtraOptions(user, false);
            default:
                throw new InvalidInputException("Invalid choice.");
        }
        return false;
    }

    private boolean handleExtraOptions(User user, boolean isCase5) {
        if (user instanceof RegularUser regUser && isCase5) {
            updateHandler.updateContactInfo(regUser);
            return false;
        }
        return true;
    }

    private void printManageUserMenu(User user) {
        userArt.printManageUserMenu(user);
    }


    private void viewAndChangeSettings() {
        SystemSettings settings = SystemSettings.getInstance();
        SettingsProcessor processor = new SettingsProcessor(this.scanner);
        runWithExceptionHandler(() -> {
            while (true) {
                UIArt.printSystemSettingsMenu();
                String input = prompt("\nChoose an option to edit (or 'back'): ");

                if (input.equalsIgnoreCase("back")) {
                    return;
                }

                int choice = toInt(input);
                processor.process(settings, choice);
            }
        });
    }

    public int parsePositiveInt(String value, String fieldName) {
        try {
            int val = Integer.parseInt(value);
            if (val < 0) {
                throw new IllegalArgumentException();
            }
            return val;
        } catch (AccessDeniedException| AuthenticationException |
                 DataCorruptionException | DataNotFoundException | InvalidInputException | BlacklistedIdException |
                 DuplicateDataException | DuplicateReservationException | DuplicateUsernameException  |
                   InvalidSystemConfigurationException  | UnauthorizedRequestAccessException |
                 UserNotFoundException  e) {
            throw new InvalidInputException("Invalid value for " + fieldName + ". Must be a positive number.");
        }
    }


    private void viewFinancialReport(Manager loggedInManager) {
        UIArt.printFinancialReport();

        double totalPenalties = loggedInManager.calculateTotalUnpaidPenalties();

        System.out.printf("  Active Users Checked         : %d\n", UserRepository.getInstance().getValidRegularUsers().size());
        System.out.printf("  Total Outstanding Late Fees: " + ConsoleColors.RED + "%.2f" + ConsoleColors.RESET + " Tomans\n", totalPenalties);

        System.out.println("===================================================");

        System.out.print("Press Enter to return to Manager Dashboard...");
        scanner.nextLine();
    }

    private void viewAllUsers() {
        userListHandler.executeViewAllUsers();
    }

    private void viewAllItems() {
        UIArt.printListOfAllItems();
        List<Item> items = ItemRepository.getInstance().getAllItems();

        if (items.isEmpty()) {
            System.out.println(ConsoleColors.YELLOW + "[INFO] No items found." + ConsoleColors.RESET);
            return;
        }
        int index = 1;
        for (Item item : items) {
            printItemRow(index++, item);
        }

        System.out.println(DASH_LINE_SEPARATOR);
    }

    private void printItemRow(int index, Item item) {
        itemPrinter.print(index, item);
    }



    private void handleStaffManagement(Manager manager) {
        runWithExceptionHandler(() -> {
            while (true) {
                System.out.print(UIArt.STAFF_MANAGEMENT_BANNER);
                String input = prompt(ConsoleColors.CYAN_BOLD + "Choose an option: " + ConsoleColors.RESET);

                executeStaffOption(manager, input);
            }
        });
//        while (true) {
//            try {
//                System.out.print(UIArt.STAFF_MANAGEMENT_BANNER);
//                String input = prompt(ConsoleColors.CYAN_BOLD + "Choose an option: " + ConsoleColors.RESET);
//                if ("7".equals(input)) {
//                    return;
//                }
//                executeStaffOption(manager, input);
//            } catch (AccessDeniedException| AuthenticationException |
//                     DataCorruptionException | DataNotFoundException | InvalidInputException | BlacklistedIdException |
//                     DuplicateDataException | DuplicateReservationException | DuplicateUsernameException  |
//                     InvalidPhoneNumberException | InvalidSystemConfigurationException  | UnauthorizedRequestAccessException |
//                     UserNotFoundException | WeakPasswordException  e) {
//                if (CANCELLED.equalsIgnoreCase(e.getMessage())) {
//                    return;
//                }
//                ErrorHandler.printError(e.getMessage());
//            }
//        }
    }

    private void executeStaffOption(Manager manager, String input) {
        switch (input) {
            case "1" -> executeSupporterCreation(manager);
            case "2" -> executeSupporterDepartment(manager);
            case "3" -> executeRemoveUsers();
            case "4" -> executeAddManager(manager);
            case "5" -> executeRemoveManagers(manager);
            case "6" -> executeReactiveUsers();
            default -> throw new InvalidInputException("Invalid option! Choose 1-7.");
        }
    }


    private void executeReactiveUsers() {
        ArrayList<User> inactiveUsers = new ArrayList<>(UserRepository.getInstance().getBlacklistedUsers());

        if (inactiveUsers.isEmpty()) {
            System.out.println(ConsoleColors.YELLOW + "[INFO] No deactivated users found." + ConsoleColors.RESET);
            return;
        }

        System.out.println("\n--- Blacklisted Users List ---");
        for (int i = 0; i < inactiveUsers.size(); i++) {
            User user = inactiveUsers.get(i);
            System.out.println((i + 1) + ". " + user.getFirstName() + " " + user.getLastName() + " (ID: " + user.getId() + ")");
        }

        String input = prompt("\nSelect user to reactivate (or 'back'): ");

        int choice = Integer.parseInt(input) - 1;

        if (choice >= 0 && choice < inactiveUsers.size()) {
            User userToRestore = inactiveUsers.get(choice);
            userToRestore.setActive(true);
            UserRepository.getInstance().removeFromBlacklist(userToRestore);
            System.out.println(ConsoleColors.GREEN + "[SUCCESS] User " + userToRestore.getId() + " reactivated!" + ConsoleColors.RESET);
        } else {
            throw new InvalidInputException("Invalid selection: Please choose a number from the list.");
        }
    }

    private void executeAddManager(Manager manager) {
        managerCreationHandler.createManager(manager);
    }

    private void executeRemoveManagers(Manager loggedInManager) {
        managerRemovalHandler.executeRemoveManagers(loggedInManager);
    }


    private boolean isManagerUnder(Manager loggedIn, Manager target) {
        Manager parent = target.getParent();
        if (parent == null) {
            return false;
        }
        if (parent.getId().equals(loggedIn.getId())) {
            return true;
        }
        return isManagerUnder(loggedIn, parent);
    }

    private void executeRemoveUsers() {
        userRemovalHandler.removeUserFlow();
    }

    private void executeSupporterDepartment(Manager manager) {
        deptHandler.executeSupporterDepartment(manager);
    }

    private void executeSupporterCreation(Manager manager) {
        supporterCreationHandler.createSupporter(manager);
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

    private String prompt(String message) {
        System.out.print(message);
        String input = scanner.nextLine().trim();
        if (input.equalsIgnoreCase(STR_BACK)) {
            throw new InvalidInputException(CANCELLED);
        }
        return input;
    }

    private void runWithExceptionHandler(Runnable task) {
        try {
            task.run();
        } catch (AccessDeniedException | AuthenticationException | DataCorruptionException |
                 DataNotFoundException | InvalidInputException | BlacklistedIdException |
                 DuplicateDataException | DuplicateReservationException | DuplicateUsernameException  | InvalidSystemConfigurationException |
                 UnauthorizedRequestAccessException | UserNotFoundException  e) {

            if ("Cancelled".equals(e.getMessage())) {
                return;
            }
            ErrorHandler.printError(e.getMessage());
        }
    }
}

