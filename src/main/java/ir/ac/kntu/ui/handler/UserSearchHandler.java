package ir.ac.kntu.ui.handler;

import ir.ac.kntu.exception.DataNotFoundException;
import ir.ac.kntu.exception.InvalidInputException;
import ir.ac.kntu.model.users.User;
import ir.ac.kntu.service.system.UserService;
import ir.ac.kntu.ui.utils.Validator;
import ir.ac.kntu.ui.utils.ErrorHandler;

import java.util.List;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class UserSearchHandler {
    private final Scanner scanner;

    public UserSearchHandler(Scanner scanner) {
        this.scanner = scanner;
    }

    /// /////////
    ///
    public User execute() {
        System.out.println("\n--- Search & Filter Users ---");
        System.out.println("Leave blank to skip any field.");

        String name = prompt("Enter Name: ");
        String lastName = prompt("Enter Last Name: ");
        String id = prompt("Enter ID: ");
        String role = prompt("Enter Role (Faculty/Student/Manager/Guest/Supporter/Seller): ");

        validateSearchInputs(name, lastName, id, role);

        List<User> results = UserService.findUsers(
                name.isEmpty() ? null : name,
                lastName.isEmpty() ? null : lastName,
                id.isEmpty() ? null : id,
                role.isEmpty() ? null : role
        );

        if (results.isEmpty()) {
            throw new DataNotFoundException("No users found matching your criteria.");
        }

        return selectUserFromResults(results);
    }

    private void validateSearchInputs(String name, String lastName, String id, String role) {
        validateName(name, true);
        validateName(lastName, false);
        validateId(id);
        validateRole(role);
    }

    private void validateName(String name, boolean isFirstName) {
        if (!name.isEmpty() && !Validator.isValidName(name)) {
            throw new InvalidInputException(isFirstName ? ErrorHandler.INVALID_FIRSTNAME : ErrorHandler.INVALID_LASTNAME);
        }
    }

    private void validateId(String id) {
        if (!id.isEmpty() && !isAnyIdValid(id)) {
            throw new InvalidInputException("Invalid Id.");
        }
    }

    private void validateRole(String role) {
        if (!role.isEmpty() && !isValidRole(role)) {
            throw new InvalidInputException(ErrorHandler.MEMBER_ROLE);
        }
    }

    private boolean isAnyIdValid(String id) {
        return Validator.isValidSupporterId(id) || Validator.isValidManagerId(id) || Validator.isValidMemberId(id);
    }

    private User selectUserFromResults(List<User> results) {
        for (int i = 0; i < results.size(); i++) {
            User user = results.get(i);
            System.out.println((i + 1) + ". " + user.getFirstName() + " " + user.getLastName() + " | ID: " + user.getId());
        }

        String choice = prompt("\nSelect a user number to view details (or 'back'): ");
        int index = toInt(choice) - 1;

        if (index < 0 || index >= results.size()) {
            throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
        }
        return results.get(index);
    }


//        public User execute() {
//            System.out.println("\n--- Search & Filter Users ---");
//            System.out.println("Leave blank to skip any field.");
//
//            String name = prompt("Enter Name: ");
//            String lastName = prompt("Enter Last Name: ");
//            String id = prompt("Enter ID: ");
//            String role = prompt("Enter Role (Faculty/Student/Manager/Guest/Supporter/Seller): ");
//
//            if (!name.isEmpty() && !Validator.isValidName(name)){
//                throw new InvalidInputException(ErrorHandler.INVALID_FIRSTNAME);
//            }
//            if (!lastName.isEmpty() && !Validator.isValidName(lastName)){
//                throw new InvalidInputException(ErrorHandler.INVALID_LASTNAME);
//            }
//            if(!id.isEmpty() && !Validator.isValidSupporterId(id) &&!Validator.isValidManagerId(id) &&!Validator.isValidMemberId(id)){
//                throw new InvalidInputException("Invalid Id.");
//            }
//
//            if (!role.isEmpty() && !isValidRole(role)) {
//                throw new InvalidInputException(ErrorHandler.MEMBER_ROLE);
//            }
//
//            List<User> results = UserService.findUsers(
//                    name.isEmpty() ? null : name,
//                    lastName.isEmpty() ? null : lastName,
//                    id.isEmpty() ? null : id,
//                    role.isEmpty() ? null : role
//            );
//
//            if (results.isEmpty()) {
//                throw new DataNotFoundException("No users found matching your criteria.");
//            }
//
//            for (int i = 0; i < results.size(); i++) {
//                User user = results.get(i);
//                System.out.println((i + 1) + ". " + user.getFirstName() + " " + user.getLastName() + " | ID: " + user.getId());
//            }
//
//            String choice = prompt("\nSelect a user number to view details (or 'back'): ");
//            int index = toInt(choice) - 1;
//
//            if (index >= 0 && index < results.size()) {
//                return results.get(index);
//            } else {
//                throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
//            }
//        }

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

    private boolean isValidRole(String role) {
        Pattern pattern = Pattern.compile("Faculty|Student|Manager|Guest|Supporter|Seller", Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(role);
        return matcher.matches();
    }
}
