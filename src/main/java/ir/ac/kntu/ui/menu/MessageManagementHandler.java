package ir.ac.kntu.ui.menu;

import ir.ac.kntu.exception.*;
import ir.ac.kntu.model.message.Department;
import ir.ac.kntu.model.message.Message;
import ir.ac.kntu.model.message.MessageStatus;
import ir.ac.kntu.model.users.staff.Supporter;
import ir.ac.kntu.repository.MessageRepository;
import ir.ac.kntu.service.message.MessageService;
import ir.ac.kntu.ui.utils.*;
import java.util.ArrayList;
import java.util.Scanner;

public class MessageManagementHandler {
    private final Scanner scanner;
    private static final String CANCELLED = "Cancelled";

    public MessageManagementHandler(Scanner scanner) {
        this.scanner = scanner;
    }

    public void handleRequests(Supporter supporter) {
        while (true) {
            try {
                System.out.println(UIArt.REQUESTS_MANAGEMENT_BANNER);
                String choice = prompt("Select option (4 to back): ");
                if ("4".equals(choice)){
                    return;
                }

                FilterResult result = processFilterChoice(choice, supporter);
                if (result == null){
                    throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
                }

                showAndReplyToMessages(result.messages(), result.title(), supporter);
            } catch (InvalidInputException e) {
                if (CANCELLED.equals(e.getMessage())){
                    return;
                }
                ErrorHandler.printError(e.getMessage());
            }
        }
    }

    public void showAndReplyToMessages(ArrayList<Message> messages, String title, Supporter supporter) {
        ArrayList<Message> filtered = getManagedMessages(messages, supporter);

        UIArt.printActiveMessagesHeader(title);
        if (filtered.isEmpty()) {
            throw new DataNotFoundException("No messages found for your assigned departments.");
        }
        for (int i = 0; i < filtered.size(); i++) {
            UIArt.printMessageRow(i + 1, filtered.get(i));
        }
        UIArt.printActiveMessagesFooter();

        processReplyFlow(filtered, supporter);
    }

    private ArrayList<Message> getManagedMessages(ArrayList<Message> all, Supporter supporter) {
        ArrayList<Message> result = new ArrayList<>();
        for (Message m : all) {
            if (supporter.canManage(m.getDepartment())){
                result.add(m);
            }
        }
        return result;
    }

    private void processReplyFlow(ArrayList<Message> filtered, Supporter supporter) {
        try {
            String input = prompt("Enter message number to reply: ");
            int index = toInt(input) - 1;

            if (index < 0 || index >= filtered.size()){
                throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
            }

            Message target = filtered.get(index);
            System.out.println("\nContent: " + target.getContent());
            String reply = prompt("Type your official response: ");

            supporter.replyToMessage(target, reply);
            System.out.println(ConsoleColors.GREEN + "\n[SUCCESS] Reply registered." + ConsoleColors.RESET);
        } catch (InvalidInputException e) {
            if (!CANCELLED.equals(e.getMessage())){
                ErrorHandler.printError(e.getMessage());
            }
        }
    }

    private FilterResult processFilterChoice(String choice, Supporter supporter) {
        switch (choice) {
            case "1":
                return new FilterResult(MessageRepository.getInstance().getAllMessages(), "ALL MESSAGES");
            case "2":
                return handleStatusFilter();
            case "3":
                return handleSectionFilter(supporter);
            default:
                throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
        }
    }

    private FilterResult handleStatusFilter() {
        String statusChoice = prompt(UIArt.STATUS_FILTER_MENU);
        if ("1".equals(statusChoice)) {
            return new FilterResult(MessageService.filterByStatus(MessageStatus.PENDING), "PENDING REQUESTS");
        } else if ("2".equals(statusChoice)) {
            return new FilterResult(MessageService.filterByStatus(MessageStatus.ANSWERED), "ANSWERED REQUESTS");
        }
        throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
    }

    private FilterResult handleSectionFilter(Supporter supporter) {
        java.util.Set<Department> allowedDepts = supporter.getManagedDepartments();
        if (allowedDepts.isEmpty()) {
            throw new DataNotFoundException("You have no assigned departments to filter.");
        }

        java.util.List<Department> deptList = new java.util.ArrayList<>(allowedDepts);
        System.out.println("\n--- [ Select Department to Filter ] ---");
        for (int i = 0; i < deptList.size(); i++) {
            System.out.println((i + 1) + ". " + deptList.get(i));
        }

        String choice = prompt("> ");
        int index = toInt(choice) - 1;
        if (index >= 0 && index < deptList.size()) {
            Department selected = deptList.get(index);
            return new FilterResult(MessageService.filterByDepartment(selected), selected.name() + " SECTION");
        }
        throw new InvalidInputException("Invalid department index.");
    }

    private String prompt(String message) {
        System.out.print(message);
        String input = scanner.nextLine().trim();
        if ("back".equalsIgnoreCase(input)){
            throw new InvalidInputException(CANCELLED);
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

    public record FilterResult(ArrayList<Message> messages, String title) {}
}