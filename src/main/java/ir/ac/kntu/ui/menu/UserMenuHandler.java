package ir.ac.kntu.ui.menu;


import ir.ac.kntu.api.MenuHandler;
import ir.ac.kntu.exception.*;

import ir.ac.kntu.model.users.regular.RegularUser;


import ir.ac.kntu.ui.utils.ErrorHandler;


import ir.ac.kntu.ui.utils.ConsoleColors;
import ir.ac.kntu.ui.handler.SearchHandler;
import ir.ac.kntu.ui.utils.UIArt;
import ir.ac.kntu.service.auth.AuthHandler;
import ir.ac.kntu.ui.handler.FineHandler;
import ir.ac.kntu.ui.handler.LoanHandler;
import ir.ac.kntu.ui.handler.ReservationHandler;


import java.util.Scanner;

public class UserMenuHandler implements MenuHandler {
    private final Scanner scanner;
    private static final String STR_BACK = "back";
    private static final String CHOOSE_OPTION_PROMPT = "> Choose an option: ";
    private final AuthHandler authHandler;
    private final UserAccountHandler accountHandler;
    private final SearchHandler searchHandler;
    private final SupportMessageHandler supportMessageHandler;
    private final FineHandler fineHandler;
    private final LoanHandler loanHandler;
    private static final String CANCELLED="Cancelled";

    public UserMenuHandler(Scanner scanner) {
        this.scanner = scanner;
        authHandler = new AuthHandler(scanner);
        searchHandler = new SearchHandler(scanner);
        accountHandler = new UserAccountHandler(scanner);
        fineHandler = new FineHandler(scanner);
        loanHandler = new LoanHandler(scanner);
        supportMessageHandler = new SupportMessageHandler(scanner);
    }

    @Override
    public void start() {
        while (true) {
            try {
                System.out.print(UIArt.MEMBER_MENU);
                String input = prompt(ConsoleColors.CYAN_BOLD +CHOOSE_OPTION_PROMPT+ConsoleColors.RESET);
                int choice = toInt(input);

                if (!processMainMenu(choice)) {
                    return;
                }
            } catch (InvalidInputException e) {
                if (e.getMessage().equals(CANCELLED)) {
                    return;
                }
                ErrorHandler.printError(e.getMessage());
            }
        }
    }

    private boolean processMainMenu(int choice) {
        switch (choice) {
            case 1:
                RegularUser reg = authHandler.loginFlow();
                if (reg != null) {
                    regularUserDashboard(reg);
                }
                return true;
            case 2:
                authHandler.signUpFlow();
                return true;
            case 3:
                return false;
            default:
                throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
        }
    }

    public void regularUserDashboard(RegularUser regularUser) {
        String fullName = ConsoleColors.YELLOW_BOLD + regularUser.getFirstName() + " " + regularUser.getLastName() + ConsoleColors.RESET;
        String userType = ConsoleColors.CYAN + regularUser.getId() + ConsoleColors.RESET;

        while (true) {
            try {
                UIArt.printRegularUserDashboard(fullName, userType);
                String input = prompt(CHOOSE_OPTION_PROMPT);
                int choice = toInt(input);
                if (handleDashboardChoice(choice, regularUser)) {
                    return;
                }
            } catch (InvalidInputException e) {
                if (e.getMessage().equals(CANCELLED)) {
                    return;
                }
                ErrorHandler.printError(e.getMessage());
            }
        }
    }

    private boolean handleDashboardChoice(int choice, RegularUser regularUser) {

        if (choice == 8) {
            System.out.println(ConsoleColors.YELLOW + "\n[System] Logging out." + ConsoleColors.RESET);
            return true;
        }
        executeChoice(choice, regularUser);
        return false;
    }

    private void executeChoice(int choice, RegularUser regularUser) {
        switch (choice) {
            case 1 -> searchItemsMenu(regularUser);
            case 2 -> loanItemForUser(regularUser);
            case 3 -> walletMenu(regularUser);
            case 4 -> manageFinesAndDebts(regularUser);
            case 5 -> manageSupportMenu(regularUser);
            case 6 -> manageAccountSettings(regularUser);
            case 7 -> manageReservation(regularUser);
            default -> throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
        }
    }

    private void manageReservation(RegularUser regularUser){
        ReservationHandler reservationHandler=new ReservationHandler(scanner);
        reservationHandler.executeReservationOptions(regularUser);
    }

    private void manageAccountSettings(RegularUser regularUser) {
        while (true) {
            try {
                UIArt.printAccountSettingsMenu();
                String choice = prompt(CHOOSE_OPTION_PROMPT);
                int choiceFinal = toInt(choice);

                if (executeAccountSettingOption(choiceFinal, regularUser)) {
                    return;
                }
            } catch (InvalidInputException e) {
                if (CANCELLED.equals(e.getMessage())) {
                    return;
                }
                ErrorHandler.printError(ConsoleColors.RED_BOLD + e.getMessage() + ConsoleColors.RESET);
            }
        }
    }

    private boolean executeAccountSettingOption(int choice, RegularUser regularUser) {
        switch (choice) {
            case 1:
                accountHandler.handlePasswordChange(regularUser);
                break;
                //handleChangePasswordFlow(regularUser);
            case 2:
                accountHandler.handleUpdatePhone(regularUser);
                break;
                //handleUpdatePhoneFlow(regularUser);
            case 3:
                regularUser.printProfileSettings();
                break;
            case 4:
                return true;
            default:
                throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
        }
        return false;
    }

    private void walletMenu(RegularUser regularUser) {
        WalletMenuHandler handler = new WalletMenuHandler(scanner,regularUser);
        handler.start();
    }

    private void manageFinesAndDebts(RegularUser regularUser) {
        fineHandler.manageFinesAndDebts(regularUser);
    }

    private void manageSupportMenu(RegularUser regularUser) {
        supportMessageHandler.manageSupportMenu(regularUser);
    }

    private void searchItemsMenu(RegularUser regularUser) {
        searchHandler.showSearchMenu(regularUser);
    }

    private void loanItemForUser(RegularUser regularUser) {
        loanHandler.loanItemForUser(regularUser);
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
        if (input.equalsIgnoreCase(STR_BACK)){
            throw new InvalidInputException(CANCELLED);
        }
        return input;
    }

}
