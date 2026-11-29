package ir.ac.kntu.ui.menu;

import ir.ac.kntu.exception.InvalidInputException;
import ir.ac.kntu.model.users.User;
import ir.ac.kntu.model.users.staff.Manager;
import ir.ac.kntu.repository.UserRepository;
import ir.ac.kntu.ui.utils.*;
import java.util.List;
import java.util.Scanner;

public class UserRemovalHandler {
    private final Scanner scanner;
    private static final String STR_BACK = "back";
    private static final String CANCELLED = "Cancelled";

    public UserRemovalHandler(Scanner scanner) {
        this.scanner = scanner;
    }

    public void removeUserFlow() {
        List<User> allUsers = FilterUtils.getAllValidUsers();
        if (allUsers.isEmpty()){
            throw new InvalidInputException("No users available.");
        }

        printUserList(allUsers);
        User userToRemove = selectUserFromList(allUsers);

        if (userToRemove instanceof Manager) {
            throw new InvalidInputException("Action denied: You cannot remove a manager!");
        }

        UserRepository.getInstance().removeUser(userToRemove);
        UserRepository.getInstance().addToBlacklist(userToRemove);
        System.out.println(ConsoleColors.GREEN + "[SUCCESS] User removed." + ConsoleColors.RESET);
    }

    private void printUserList(List<User> users) {
        System.out.println("\n--- All Users List ---");
        for (int i = 0; i < users.size(); i++) {
            User user = users.get(i);
            System.out.printf("%d. %s | %s %s (%s)%n",
                    (i + 1), user.getId(), user.getFirstName(), user.getLastName(), user.getUserRole());
        }
    }

    private User selectUserFromList(List<User> users) {
        String input = prompt("Enter the number of the user to remove: ");
        int index;
        try {
            if (input.equalsIgnoreCase(STR_BACK)) {
                throw new InvalidInputException(CANCELLED);
            }
            index = Integer.parseInt(input) - 1;
        } catch (NumberFormatException e) {
            throw new InvalidInputException("Invalid format! Please enter a numeric value.");
        }

        if (index < 0 || index >= users.size()) {
            throw new InvalidInputException("Selection out of range. Please choose a valid index.");
        }
        return users.get(index);
    }

    private String prompt(String message) {
        System.out.print(message);
        return scanner.nextLine().trim();
    }
}