package ir.ac.kntu.ui.menu;
import ir.ac.kntu.exception.*;
import ir.ac.kntu.model.users.regular.RegularUser;
import ir.ac.kntu.ui.utils.*;
import java.util.Scanner;

public class UserAccountHandler {
    private final Scanner scanner;
    private static final String CANCELLED = "Cancelled";

    public UserAccountHandler(Scanner scanner) {
        this.scanner = scanner;
    }

    public void handlePasswordChange(RegularUser user) {
        while (true) {
            try {
                String oldPass = prompt("Enter your CURRENT password: ");
                validateCurrentPassword(user, oldPass);

                String newPass = prompt("Enter your NEW password: ");
                validateNewPassword(newPass);

                user.changePassword(oldPass, newPass);
                System.out.println(ConsoleColors.GREEN + "[SUCCESS] Password updated." + ConsoleColors.RESET);
                return;
            } catch (AuthenticationException  | InvalidInputException e) {
                if (CANCELLED.equals(e.getMessage())){
                    return;
                }
                ErrorHandler.printError(e.getMessage());
            }
        }
    }

    public void handleUpdatePhone(RegularUser user) {
        while (true) {
            try {
                String newPhone = prompt("Enter your NEW phone number: ");

                if (!Validator.isValidPhone(newPhone)) {
                    throw new InvalidInputException(ErrorHandler.INVALID_PHONE);
                }

                user.updatePhoneNumber(newPhone);
                System.out.println(ConsoleColors.GREEN + "[SUCCESS] Phone number updated." + ConsoleColors.RESET);
                return;

            } catch (InvalidInputException e) {
                if (CANCELLED.equals(e.getMessage())) {
                    return;
                }
                ErrorHandler.printError(e.getMessage());
            }
        }
    }

    private void validateCurrentPassword(RegularUser user, String pass) {
        if (!user.getPassword().equals(pass)) {
            throw new AuthenticationException("Incorrect current password!");
        }
    }

    private void validateNewPassword(String pass) {
        if (pass.isEmpty() || !Validator.isValidPassword(pass)) {
            throw new InvalidInputException(ErrorHandler.INVALID_PASSWORD);
        }
    }

    private String prompt(String message) {
        System.out.print(message);
        String input = scanner.nextLine().trim();
        if ("back".equalsIgnoreCase(input)){
            throw new InvalidInputException(CANCELLED);
        }
        return input;
    }
}