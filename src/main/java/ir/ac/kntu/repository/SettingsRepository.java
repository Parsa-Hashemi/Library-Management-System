package ir.ac.kntu.repository;

import ir.ac.kntu.service.system.SystemSettings;
import ir.ac.kntu.ui.utils.ConsoleColors;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Saves and loads the four manager-controlled system settings.
 */
public final class SettingsRepository {
    private static final String SETTINGS_FILE = "settings.txt";
    private static final String SECTION = "\\|";

    private SettingsRepository() {
    }

    public static void save() {
        SystemSettings settings = SystemSettings.getInstance();
        try (PrintWriter writer = new PrintWriter(
                new FileWriter(SETTINGS_FILE)
        )) {
            writer.println(
                    settings.getMaxLoanDays() + "|"
                            + settings.getLateFeePerDay() + "|"
                            + settings.getReservationValidityDays() + "|"
                            + settings.getMaxConcurrentReservations()
            );
            System.out.println(
                    ConsoleColors.GREEN
                            + "[Database] System settings saved."
                            + ConsoleColors.RESET
            );
        } catch (IOException exception) {
            System.out.println(
                    "[Error] saving system settings: "
                            + exception.getMessage()
            );
        }
    }

    public static void load() {
        File file = new File(SETTINGS_FILE);
        if (!file.exists()) {
            return;
        }
        try (Scanner scanner = new Scanner(file)) {
            String[] data = scanner.nextLine().split(SECTION);
            SystemSettings settings = SystemSettings.getInstance();
            settings.setMaxLoanDays(Integer.parseInt(data[0]));
            settings.setLateFeePerDay(Double.parseDouble(data[1]));
            settings.setReservationValidityDays(
                    Integer.parseInt(data[2])
            );
            settings.setMaxConcurrentReservations(
                    Integer.parseInt(data[3])
            );
            System.out.println(
                    ConsoleColors.GREEN
                            + "[Database] System settings loaded."
                            + ConsoleColors.RESET
            );
        } catch (IOException | IllegalArgumentException
                 | NoSuchElementException
                 | IndexOutOfBoundsException exception) {
            System.out.println(
                    "[Error] loading system settings: "
                            + exception.getMessage()
            );
        }
    }
}
