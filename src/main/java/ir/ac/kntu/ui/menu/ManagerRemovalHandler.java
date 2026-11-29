package ir.ac.kntu.ui.menu;

import ir.ac.kntu.exception.InvalidInputException;
import ir.ac.kntu.model.users.staff.Manager;
import ir.ac.kntu.repository.UserRepository;
import ir.ac.kntu.ui.utils.ConsoleColors;
import ir.ac.kntu.ui.utils.FilterUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ManagerRemovalHandler {
    private static final String STR_BACK = "back";
    private static final String CANCELLED = "Cancelled";
    private final Scanner scanner;

    public ManagerRemovalHandler(Scanner scanner) {
        this.scanner = scanner;
    }

    public void executeRemoveManagers(Manager loggedInManager) {
        List<Manager> managers = UserRepository.getInstance().getValidManagers();
        List<Manager> manageableManagers = FilterUtils.filter(new ArrayList<>(managers),
                m -> !m.getId().equals(loggedInManager.getId()) && isManagerUnder(loggedInManager, m));

        if (manageableManagers.isEmpty()) {
            System.out.println(ConsoleColors.YELLOW + "[INFO] No managers available for you to remove." + ConsoleColors.RESET);
            return;
        }

        System.out.println("\n--- Manageable Managers List ---");
        for (int i = 0; i < manageableManagers.size(); i++) {
            Manager manager = manageableManagers.get(i);
            System.out.println((i + 1) + ". " + manager.getId() + " | " + manager.getFirstName() + " " + manager.getLastName());
        }

        String input = prompt("\nEnter the number of the manager to remove: ");

        int index;
        try {
            index = Integer.parseInt(input) - 1;
        } catch (NumberFormatException e) {
            throw new InvalidInputException("Please enter a valid number.");
        }

        if (index < 0 || index >= manageableManagers.size()) {
            throw new InvalidInputException("Invalid manager index selected.");
        }

        Manager targetManager = manageableManagers.get(index);
        UserRepository.getInstance().removeManager(targetManager);
        UserRepository.getInstance().addToBlacklist(targetManager);
        System.out.println(ConsoleColors.GREEN + "[SUCCESS] Manager removed." + ConsoleColors.RESET);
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

    private String prompt(String message) {
        System.out.print(message);
        String input = scanner.nextLine().trim();
        if (input.equalsIgnoreCase(STR_BACK)) {
            throw new InvalidInputException(CANCELLED);
        }
        return input;
    }
}
