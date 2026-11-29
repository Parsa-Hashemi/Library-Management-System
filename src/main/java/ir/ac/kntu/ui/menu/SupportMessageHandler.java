package ir.ac.kntu.ui.menu;
import ir.ac.kntu.exception.*;
import ir.ac.kntu.model.message.Department;
import ir.ac.kntu.model.message.Message;
import ir.ac.kntu.model.users.regular.RegularUser;
import ir.ac.kntu.repository.MessageRepository;
import ir.ac.kntu.ui.utils.*;
import java.util.ArrayList;
import java.util.Scanner;

public class SupportMessageHandler {
    private final Scanner scanner;
    private static final String DASH_LINE_SEPARATOR = "---------------------------------------------------";
    private static final String CANCELLED = "Cancelled";
    private static final String CHOOSE_OPTION_PROMPT = "> Choose an option: ";

    public SupportMessageHandler(Scanner scanner) {
        this.scanner = scanner;
    }

    public void manageSupportMenu(RegularUser regularUser) {
        while (true) {
            try {
                UIArt.printSupportSectionMenu();
                String choice = prompt(CHOOSE_OPTION_PROMPT);
                int choiceFinal = toInt(choice);

                if (executeSupportOption(choiceFinal, regularUser)) {
                    return;
                }
            } catch (AccessDeniedException | AlreadyBorrowedException | AuthenticationException| DataCorruptionException | DataNotFoundException |
                     DuplicateDataException | DuplicateReservationException | DuplicateUsernameException |
                     EmptyMessageException | InsufficientBalanceException  |
                     InvalidPhoneNumberException | InvalidSystemConfigurationException | OutstandingFineException |
                     ReservationLimitExceededException | UnauthorizedRequestAccessException |
                     UserNotFoundException | WeakPasswordException | WrongPasswordException e) {
                if (CANCELLED.equals(e.getMessage())) {
                    return;
                }
                ErrorHandler.printError(e.getMessage() );
            }
        }
    }

    private boolean executeSupportOption(int choice, RegularUser user) {
        switch (choice) {
            case 1 -> handleNewSupportMessage(user);
            case 2 -> displayMessageHistory(user);
            case 3 -> displayAnsweredMessages(user);
            case 4 -> removeMessages(user);
            case 5 -> {
                return true;
            }
            default -> throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
        }
        return false;
    }

    //////////////////////////////
    ///
    private void handleNewSupportMessage(RegularUser user) {
        while (true) {
            try {
                Department department = selectDepartment();
                String content = getMessageContent();

                user.sendSupportMessage(content, department);
                System.out.println(ConsoleColors.GREEN + "\n[SUCCESS] Your message sent to " + department + ConsoleColors.RESET);
                return;
            } catch (AccessDeniedException | AlreadyBorrowedException | AuthenticationException |
                     BlacklistedIdException | DataCorruptionException | DataNotFoundException |
                     DuplicateDataException | DuplicateReservationException | DuplicateUsernameException |
                     EmptyMessageException | InsufficientBalanceException | InvalidInputException  | InvalidSystemConfigurationException | OutstandingFineException |
                     ReservationLimitExceededException | UnauthorizedRequestAccessException |
                     UserNotFoundException  | WrongPasswordException e) {
                if (CANCELLED.equals(e.getMessage())) {
                    return;
                }
                ErrorHandler.printError(ConsoleColors.RED_BOLD + e.getMessage() + ConsoleColors.RESET);
            }
        }
    }

    private Department selectDepartment() {
        System.out.println("\n--- New Support Message ---\n--- Select Department ---");
        Department[] departments = Department.values();
        for (int i = 0; i < departments.length; i++) {
            System.out.println((i + 1) + ". " + departments[i]);
        }

        int index = toInt(prompt("Select department number (or 'back'): ")) - 1;
        if (index < 0 || index >= departments.length) {
            throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
        }
        return departments[index];
    }

    private String getMessageContent() {
        String content = prompt("Type your message (or 'back'): ");
        if (content.isBlank()) {
            throw new InvalidInputException("Message cannot be empty!");
        }
        return content;
    }

    private void removeMessages(RegularUser regularUser) {
        while (true) {
            ArrayList<Message> userMessages = FilterUtils.filter(
                    MessageRepository.getInstance().getAllMessages(),
                    msg -> msg.getSenderId().equals(regularUser.getId()) && msg.isActive()
            );

            if (userMessages.isEmpty()) {
                ErrorHandler.printError("No active messages found to remove.");
                return;
            }

            System.out.println("Your Messages:");
            for (int i = 0; i < userMessages.size(); i++) {
                System.out.println((i + 1) + ". " + userMessages.get(i).getContent());
            }

            try {
                String input = prompt("Enter the number of the message to delete (or 'back'): ");
                int choice = toInt(input);

                if (choice > 0 && choice <= userMessages.size()) {
                    MessageRepository.getInstance().removeMessage(userMessages.get(choice - 1));
                    System.out.println(ConsoleColors.GREEN + "Message successfully removed." + ConsoleColors.RESET);
                    return;
                } else {
                    throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
                }
            } catch (AccessDeniedException | AlreadyBorrowedException | AuthenticationException |
                     BlacklistedIdException | DataCorruptionException | DataNotFoundException |
                     DuplicateDataException | DuplicateReservationException | DuplicateUsernameException |
                     EmptyMessageException | InsufficientBalanceException | InvalidInputException  | InvalidSystemConfigurationException | OutstandingFineException |
                     ReservationLimitExceededException | UnauthorizedRequestAccessException |
                     UserNotFoundException  | WrongPasswordException e) {
                if (CANCELLED.equals(e.getMessage())){
                    return;
                }
                ErrorHandler.printError(e.getMessage());
            }
        }
    }

    private void displayMessageHistory(RegularUser regularUser) {
        System.out.println("\n--- Your Message History ---");

        ArrayList<Message> userMessages = FilterUtils.filter(
                MessageRepository.getInstance().getValidMessages(),
                msg -> msg.getSenderId().equals(regularUser.getId())
        );

        if (userMessages.isEmpty()) {
            throw new DataNotFoundException("You have not sent any messages yet.");
        }

        for (Message message : userMessages) {
            System.out.println(message);
        }
    }

    private void displayAnsweredMessages(RegularUser regularUser) {
        System.out.println("\n--- Answered Messages From Support ---");

        ArrayList<Message> answeredMessages = FilterUtils.filter(
                MessageRepository.getInstance().getAllMessages(),
                msg -> msg.getSenderId().equals(regularUser.getId()) && "ANSWERED".equals(msg.getStatus().toString())
        );

        if (answeredMessages.isEmpty()) {
            throw new DataNotFoundException("None of your messages have been answered yet.");
        }

        int count = 1;
        for (Message message : answeredMessages) {
            System.out.println(DASH_LINE_SEPARATOR);
            System.out.println("[" + count + "] Department: " + message.getDepartment() + " | Date: " + message.getDate());
            System.out.println("  Your Message: " + message.getContent());
            System.out.println(DASH_LINE_SEPARATOR);

            String replyText = (message.getReply() != null) ? message.getReply() : "No formal reply text found.";
            System.out.println("  Supporter Reply: " + ConsoleColors.GREEN + replyText + ConsoleColors.RESET);
            System.out.println(DASH_LINE_SEPARATOR + "\n");
            count++;
        }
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
}