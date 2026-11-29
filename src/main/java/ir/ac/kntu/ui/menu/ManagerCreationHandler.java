package ir.ac.kntu.ui.menu;

import ir.ac.kntu.exception.InvalidInputException;
import ir.ac.kntu.model.users.staff.Manager;
import ir.ac.kntu.repository.UserRepository;
import ir.ac.kntu.ui.utils.*;
import java.util.Scanner;

public class ManagerCreationHandler {
    private final Scanner scanner;
    private static final String STR_BACK = "back";
    private static final String CANCELLED = "Cancelled";

    public ManagerCreationHandler(Scanner scanner) {
        this.scanner = scanner;
    }

    public void createManager(Manager loggedInManager) {
        System.out.println("\n--- [ Enter New Manager Details ] ---");

        String id = getValidId();
        String firstName = getValidName("First Name", ErrorHandler.INVALID_FIRSTNAME);
        String lastName = getValidName("Last Name", ErrorHandler.INVALID_LASTNAME);
        String password = getValidPassword();

        Manager newManager = new Manager(id, firstName, lastName, password, loggedInManager, true);
        UserRepository.getInstance().addManager(newManager);

        System.out.println(ConsoleColors.GREEN + "[SUCCESS] Manager " + firstName + " added successfully!" + ConsoleColors.RESET);
    }

    private String getValidId() {
        String id = prompt("Enter Manager ID (MGR-XXXX): ");
        if (!Validator.isValidManagerId(id)){
            throw new InvalidInputException(ErrorHandler.MANAGER_ID);
        }
        if (UserRepository.getInstance().isIdBlacklisted(id)) {
            throw new InvalidInputException("This ID was previously used and is no longer available.");
        }
        return id;
    }

    private String getValidName(String label, String errorCode) {
        String name = prompt("Enter " + label + ": ");
        if (!Validator.isValidName(name)) {
            throw new InvalidInputException(errorCode);
        }
        return name;
    }

    private String getValidPassword() {
        String pass = prompt("Enter Password: ");
        if (!Validator.isValidPassword(pass)){
            throw new InvalidInputException(ErrorHandler.INVALID_PASSWORD);
        }
        return pass;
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