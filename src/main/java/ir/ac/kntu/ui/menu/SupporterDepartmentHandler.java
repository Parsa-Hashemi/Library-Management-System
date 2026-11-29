package ir.ac.kntu.ui.menu;

import ir.ac.kntu.exception.DataNotFoundException;
import ir.ac.kntu.exception.InvalidInputException;
import ir.ac.kntu.model.message.Department;
import ir.ac.kntu.model.users.staff.Manager;
import ir.ac.kntu.model.users.staff.Supporter;
import ir.ac.kntu.repository.UserRepository;
import ir.ac.kntu.ui.utils.ConsoleColors;


import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

public class SupporterDepartmentHandler {
    private static final String STR_BACK = "back";
    private static final String CANCELLED = "Cancelled";
    private final Scanner scanner;

    public SupporterDepartmentHandler(Scanner scanner) {
        this.scanner = scanner;
    }

    public void updateSupporterDepartments(Manager manager, Supporter supporter) {
        System.out.println(ConsoleColors.CYAN + "\nEditing departments for: " + ConsoleColors.RESET + supporter.getFirstName());
        System.out.println("Current: " + supporter.getManagedDepartments());

        Department[] allDepts = Department.values();
        printAvailableDepartments(allDepts);

        String input = prompt(ConsoleColors.CYAN + "Enter new departments (comma separated, e.g., 1, 2): " + ConsoleColors.RESET);
        Set<Department> newDepts = parseDepartments(input, allDepts);

        manager.assignDepartmentToSupporter(supporter, newDepts);
        System.out.println(ConsoleColors.GREEN + "[SUCCESS] Departments updated!" + ConsoleColors.RESET);
    }

    private void printAvailableDepartments(Department[] depts) {
        for (int i = 0; i < depts.length; i++) {
            System.out.println((i + 1) + ". " + ConsoleColors.CYAN + depts[i] + ConsoleColors.RESET);
        }
    }

    private Set<Department> parseDepartments(String input, Department[] allDepts) {
        Set<Department> selected = new HashSet<>();
        String[] parts = input.split(",");

        for (String part : parts) {
            try {
                int idx = Integer.parseInt(part.trim()) - 1;
                if (idx < 0 || idx >= allDepts.length) {
                    throw new InvalidInputException("Invalid department ID: " + (idx + 1));
                }
                selected.add(allDepts[idx]);
            } catch (NumberFormatException e) {
                throw new InvalidInputException("Invalid format! Use numbers.");
            }
        }
        if (selected.isEmpty()) {
            throw new InvalidInputException("No valid departments selected.");
        }
        return selected;
    }

    /// ///////////

    public void executeSupporterDepartment(Manager manager) {
        List<Supporter> supporters = UserRepository.getInstance().getValidSupporters();

        if (supporters.isEmpty()) {
            throw new DataNotFoundException("No supporters found in the system.");
        }

        System.out.println("\n--- Current Supporter Departments ---");
        for (int i = 0; i < supporters.size(); i++) {
            Supporter supporter = supporters.get(i);
            System.out.println((i + 1) + ". " + supporter.getFirstName() + " " + supporter.getLastName() +
                    " | Departments: " + supporter.getManagedDepartments());
        }

        String input = prompt("\nEnter the number of the supporter to edit their departments: ");

        int index;
        try {
            index = Integer.parseInt(input) - 1;
        } catch (NumberFormatException e) {
            throw new InvalidInputException("Invalid format! Please enter a valid number.");
        }

        if (index < 0 || index >= supporters.size()) {
            throw new InvalidInputException("Invalid supporter index selected.");
        }

        Supporter selectedSupporter = supporters.get(index);
        updateSupporterDepartments(manager, selectedSupporter);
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
