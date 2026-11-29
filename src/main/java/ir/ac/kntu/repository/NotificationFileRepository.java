package ir.ac.kntu.repository;

import ir.ac.kntu.model.notification.Notification;
import ir.ac.kntu.ui.utils.ErrorHandler;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Scanner;

public final class NotificationFileRepository {
    private static final String FILE_NAME = "notifications.txt";

    private NotificationFileRepository() {
    }

    public static void save(ArrayList<Notification> notifications) {
        try (PrintWriter writer = new PrintWriter(
                new FileWriter(FILE_NAME)
        )) {
            for (Notification notification : notifications) {
                writer.println(notification.toFileString());
            }
        } catch (IOException exception) {
            ErrorHandler.printError(
                    "[Error] saving notifications: "
                            + exception.getMessage()
            );
        }
    }

    public static void load() {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            return;
        }
        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                addLine(scanner.nextLine());
            }
        } catch (IOException | IllegalArgumentException exception) {
            ErrorHandler.printError(
                    "[Error] loading notifications: "
                            + exception.getMessage()
            );
        }
    }

    private static void addLine(String line) {
        if (!line.isBlank()) {
            NotificationRepository.getInstance().addIfMissing(
                    Notification.fromFileString(line)
            );
        }
    }
}
