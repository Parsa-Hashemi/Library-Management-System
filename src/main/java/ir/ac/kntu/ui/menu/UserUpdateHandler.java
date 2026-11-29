package ir.ac.kntu.ui.menu;

import ir.ac.kntu.exception.*;
import ir.ac.kntu.model.users.User;
import ir.ac.kntu.model.users.regular.RegularUser;
import ir.ac.kntu.model.users.staff.Manager;
import ir.ac.kntu.model.users.staff.Supporter;
import ir.ac.kntu.ui.utils.*;
import ir.ac.kntu.service.system.UserService;
import java.util.Scanner;

public class UserUpdateHandler {
    private final Scanner scanner;
    private static final String STR_BACK = "back";
    private static final String CANCELLED = "Cancelled";

    public UserUpdateHandler(Scanner scanner) {
        this.scanner = scanner;
    }

    public void toggleUserStatus(User user) {
        UserService.toggleUserStatus(user);
        System.out.println(ConsoleColors.GREEN + "[SUCCESS] Status changed to: "
                + (user.isActive() ? "Active" : "Inactive") + ConsoleColors.RESET);
    }

    public void updatePassword(User user) {
        String pass = prompt("Enter new Password: ");
        if (!Validator.isValidPassword(pass)) {
            throw new InvalidInputException(ErrorHandler.INVALID_PASSWORD);
        }

        user.setPassword(pass);
        System.out.println(ConsoleColors.GREEN + "[SUCCESS] Password updated.");
    }
    //////////////////////////

    public void updatePersonalInfo(User user) {
        String first = prompt("Enter new First Name (leave blank to keep current): ");
        String last = prompt("Enter new Last Name (leave blank to keep current): ");

        validateNameInputs(first, last);

        if (first.isEmpty() && last.isEmpty()) {
            throw new InvalidInputException("No changes were entered.");
        }
        applyChanges(user, first, last);
        System.out.println(ConsoleColors.GREEN + "[SUCCESS] Personal info updated.");
    }

    private void validateNameInputs(String first, String last) {
        if (!first.isEmpty() && !Validator.isValidName(first)) {
            throw new InvalidInputException(ErrorHandler.INVALID_FIRSTNAME);
        }
        if (!last.isEmpty() && !Validator.isValidName(last)) {
            throw new InvalidInputException(ErrorHandler.INVALID_LASTNAME);
        }
    }

    private void applyChanges(User user, String first, String last) {
        if (!first.isEmpty()){
            user.setFirstName(first);
        }
        if (!last.isEmpty()){
            user.setLastName(last);
        }
    }


    ////////////////////////////////

    public void isValidIdForRole(User user, String id) {
        String error = getValidationError(user, id);
        if (error != null) {
            throw new UnauthorizedRequestAccessException(error);
        }
    }

    private String getValidationError(User user, String id) {
        if (user instanceof Manager && !Validator.isValidManagerId(id)){
            return ErrorHandler.MANAGER_ID;
        }
        if (user instanceof Supporter && !Validator.isValidSupporterId(id)){
            return ErrorHandler.SUPPORTER_ID;
        }
        if (user instanceof RegularUser && !Validator.isValidMemberId(id)){
            return ErrorHandler.INVALID_MEMBER_ID;
        }
        return null;
    }

    public void updateUserId(User user) {
        String newId = prompt("Enter new ID: ");
        try {
            isValidIdForRole(user, newId);
            if (UserService.existsById(newId)) {
                throw new InvalidInputException("[Error] This ID is already taken.");
            }
            user.setId(newId);
            System.out.println(ConsoleColors.GREEN + "[SUCCESS] ID updated.");
        } catch (UnauthorizedRequestAccessException | DataNotFoundException e) {
            if (CANCELLED.equalsIgnoreCase(e.getMessage())) {
                return;
            }
            ErrorHandler.printError(e.getMessage());
        }
    }

    public void updateContactInfo(RegularUser user) {
        String newPhone = prompt("Enter new phone (leave blank to keep current): ");
        String newEmail = prompt("Enter new email (leave blank to keep current): ");

        validateContactInputs(newPhone, newEmail);
        applyContactChanges(user, newPhone, newEmail);

        System.out.println(ConsoleColors.GREEN + "[SUCCESS] Contact info updated." + ConsoleColors.RESET);
    }

    private void validateContactInputs(String phone, String email) {
        if (!phone.isEmpty() && !Validator.isValidPhone(phone)) {
            throw new InvalidInputException(ErrorHandler.INVALID_PHONE);
        }
        if (!email.isEmpty() && !Validator.isValidEmail(email)) {
            throw new InvalidInputException(ErrorHandler.INVALID_EMAIL);
        }
    }

    private void applyContactChanges(RegularUser user, String phone, String email) {
        boolean phoneChanged = !phone.isEmpty() && !phone.equals(user.getPhoneNumber());
        boolean emailChanged = !email.isEmpty() && !email.equals(user.getEmail());

        if (!phoneChanged && !emailChanged) {
            throw new InvalidInputException("No changes were made to contact information.");
        }

        if (phoneChanged){
            user.setPhoneNumber(phone);
        }
        if (emailChanged){
            user.setEmail(email);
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
