package ir.ac.kntu.ui.menu;

import ir.ac.kntu.model.users.*;
import ir.ac.kntu.model.users.regular.RegularUser;
import ir.ac.kntu.model.users.seller.Seller;
import ir.ac.kntu.model.users.staff.Manager;
import ir.ac.kntu.model.users.staff.Supporter;
import ir.ac.kntu.repository.UserRepository;
import ir.ac.kntu.ui.utils.ConsoleColors;
import ir.ac.kntu.ui.utils.FilterUtils;
import ir.ac.kntu.ui.utils.UIArt;


import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class UserListHandler {
    private final Scanner scanner;

    public UserListHandler(Scanner scanner) {
        this.scanner = scanner;
    }

    public void executeViewAllUsers() {
        UIArt.printListOfAllUsers();
        List<User> allUsers = UserRepository.getInstance().getAllUsers();

        List<User> validUsers = FilterUtils.filter(new ArrayList<>(allUsers), user ->
                user instanceof RegularUser || user instanceof Supporter ||
                        user instanceof Seller || user instanceof Manager
        );

        if (validUsers.isEmpty()) {
            System.out.println(ConsoleColors.YELLOW + "[INFO] No users found." + ConsoleColors.RESET);
            return;
        }

        printUserList(validUsers);

        prompt("Press Enter to continue or type 'back' to return: ");
    }

    private void printUserList(List<User> users) {
        int index = 1;
        for (User user : users) {
            System.out.print(index++ + ". " + ConsoleColors.YELLOW + user.getId() + ConsoleColors.RESET);
            System.out.print(" | Name: " + user.getFirstName() + " " + user.getLastName());

            if (user instanceof RegularUser regular) {
                System.out.print(" | Active Loans: " + regular.getBorrowedItems().size());
            }
            System.out.println();
        }
        System.out.println("--------------------------------------------------");
    }

    private void prompt(String message) {
        System.out.print(message);
        scanner.nextLine();
    }
}