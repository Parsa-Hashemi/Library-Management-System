package ir.ac.kntu.ui.menu;

import ir.ac.kntu.exception.BlacklistedIdException;
import ir.ac.kntu.exception.InvalidInputException;
import ir.ac.kntu.model.message.Department;
import ir.ac.kntu.model.users.staff.Manager;
import ir.ac.kntu.repository.UserRepository;
import ir.ac.kntu.ui.utils.*;
import java.util.*;

public class SupporterCreationHandler {
    private static final String STR_BACK = "back";
    private static final String CANCELLED = "Cancelled";
    private final Scanner scanner;

    public SupporterCreationHandler(Scanner scanner) {
        this.scanner = scanner;
    }

    public void createSupporter(Manager manager) {
        System.out.println("\n--- [ Enter New Supporter Details ] ---");

        String id = getValidId();
        String firstName = getValidName("First Name", ErrorHandler.INVALID_FIRSTNAME);
        String lastName = getValidName("Last Name", ErrorHandler.INVALID_LASTNAME);
        String password = getValidPassword();
        Set<Department> depts = getSelectedDepartments();


        Manager.SupporterInfo suporterInfo=new Manager.SupporterInfo(id, firstName, lastName, password, depts);
        manager.createAndAddSupporter(suporterInfo);
        System.out.println(ConsoleColors.GREEN + "[SUCCESS] Supporter added successfully!" + ConsoleColors.RESET);
    }

    private String getValidId() {
        String id = prompt("Enter Supporter ID (SUP-XXXX): ");
        if (!Validator.isValidSupporterId(id)) {
            throw new InvalidInputException(ErrorHandler.SUPPORTER_ID);
        }
        if (UserRepository.getInstance().isIdBlacklisted(id)){
            throw new BlacklistedIdException("This ID is used before.");
        }
        return id;
    }

    private String getValidName(String label, String errorCode) {
        String name = prompt("Enter " + label + ": ");
        if (!Validator.isValidName(name)){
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

    private Set<Department> getSelectedDepartments() {
        Department[] allDepts = Department.values();
        for (int i = 0; i < allDepts.length; i++){
            System.out.println((i + 1) + ". " + allDepts[i]);
        }

        String[] choices = prompt("Select departments (e.g., 1,2): ").split(",");
        Set<Department> selected = new HashSet<>();
        for (String choice : choices) {
            int idx = Integer.parseInt(choice.trim()) - 1;
            if (idx < 0 || idx >= allDepts.length){
                throw new InvalidInputException("Invalid department selection.");
            }
            selected.add(allDepts[idx]);
        }
        if (selected.isEmpty()){
            throw new InvalidInputException("At least one department needed.");
        }
        return selected;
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
