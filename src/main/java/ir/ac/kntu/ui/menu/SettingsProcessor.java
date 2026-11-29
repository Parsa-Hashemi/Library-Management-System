package ir.ac.kntu.ui.menu;

import ir.ac.kntu.exception.DataNotFoundException;
import ir.ac.kntu.exception.InvalidInputException;
import ir.ac.kntu.exception.InvalidSystemConfigurationException;
import ir.ac.kntu.service.system.SystemSettings;
import ir.ac.kntu.ui.utils.ConsoleColors;


import java.util.Scanner;



public class SettingsProcessor {
    private final Scanner scanner;
    private static final String STR_BACK = "back";

    public SettingsProcessor(Scanner scanner){
        this.scanner=scanner;
    }

    public void process(SystemSettings settings, int choice) {
        String newValue =prompt("Enter new value: ");

        switch (choice) {
            case 1 -> settings.setMaxLoanDays(validateInt(newValue, "Max Loan Days", 1, 30));
            case 2 -> settings.setLateFeePerDay(validateDouble(newValue, "Late Fee", 0.0, 50_000.0));
            case 3 -> settings.setReservationValidityDays(validateInt(newValue, "Reservation Validity", 1, 14));
            case 4 -> settings.setMaxConcurrentReservations(validateInt(newValue, "Max Reservations", 1, 10));
            default -> throw new InvalidInputException("Invalid option selected.");
        }
        System.out.println(ConsoleColors.GREEN + "[SUCCESS] Setting updated!" + ConsoleColors.RESET);
    }

    private static int validateInt(String value, String name, int min, int max) {
        try {
            int val = Integer.parseInt(value);
            if (val < min || val > max){
                throw new InvalidSystemConfigurationException("Your number is out of range.");
            }
            return val;
        } catch (InvalidInputException | InvalidSystemConfigurationException | DataNotFoundException e) {
            throw new InvalidInputException(name + " must be a number between " + min + " and " + max);
        }
    }

    private static double validateDouble(String value, String name, double min, double max) {
        try {
            double val = Double.parseDouble(value);
            if (val < min || val > max) {
                throw new InvalidSystemConfigurationException("Your number is out of range.");
            }
            return val;
        } catch (InvalidInputException | InvalidSystemConfigurationException | DataNotFoundException e) {
            throw new InvalidInputException(name + " must be a decimal between " + min + " and " + max);
        }
    }


    private String prompt(String message) {
        System.out.print(message);
        String input = scanner.nextLine().trim();
        if (input.equalsIgnoreCase(STR_BACK)){
            throw new InvalidInputException("Cancelled");
        }
        return input;
    }
}
