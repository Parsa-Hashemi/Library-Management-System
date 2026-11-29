package ir.ac.kntu.repository;


import ir.ac.kntu.exception.BlacklistedIdException;
import ir.ac.kntu.exception.DataNotFoundException;
import ir.ac.kntu.exception.InvalidInputException;
import ir.ac.kntu.model.reservation.Reservation;

import ir.ac.kntu.model.items.*;
import ir.ac.kntu.model.items.digitalresource.AudioBook;
import ir.ac.kntu.model.items.digitalresource.Ebook;
import ir.ac.kntu.model.message.Department;
import ir.ac.kntu.model.message.Message;
import ir.ac.kntu.model.message.MessageStatus;

import ir.ac.kntu.model.users.regular.RegularUser;

import ir.ac.kntu.model.users.seller.Seller;
import ir.ac.kntu.model.users.staff.Manager;
import ir.ac.kntu.model.users.staff.Supporter;
import ir.ac.kntu.service.system.DayContainer;
import ir.ac.kntu.ui.utils.ErrorHandler;

import ir.ac.kntu.ui.utils.ConsoleColors;

import java.io.*;
import java.time.LocalDate;

import java.util.*;

public class FileRepository {

    private static final String REGULAR_USERS_FILE = "regularusers.txt";
    private static final String SUPPORTERS_FILE = "staff.txt";
    private static final String ITEMS_FILE = "items.txt";
    private static final String MESSAGES_FILE = "messages.txt";
    private static final String MANAGERS_FILE = "managers.txt";
    private static final String SELLERS_FILE = "sellers.txt";
    private static final String RESERVATIONS_FILE = "reservations.txt";
    private static final String DAY_FILE = "day.txt";
    private static final String SECTION = "\\|";

    public static void saveDay() {
        try (PrintWriter writer = new PrintWriter(
                new FileWriter(DAY_FILE)
        )) {
            writer.println(
                    DayContainer.getCurrentDay() + "|"
                            + DayContainer.getFirstDate()
            );
            System.out.println(
                    ConsoleColors.GREEN
                            + "[Database] Current day saved successfully."
                            + ConsoleColors.RESET
            );
        } catch (IOException exception) {
            System.out.println(
                    "[Error] saving current day: "
                            + exception.getMessage()
            );
        }
    }

    public static void loadDay() {
        File file = new File(DAY_FILE);
        if (!file.exists()) {
            return;
        }
        try (Scanner scanner = new Scanner(file)) {
            String[] data = scanner.nextLine().split(SECTION);
            DayContainer.restore(
                    Integer.parseInt(data[0]),
                    LocalDate.parse(data[1])
            );
            System.out.println(
                    ConsoleColors.GREEN
                            + "[Database] Current day loaded successfully."
                            + ConsoleColors.RESET
            );
        } catch (IOException | IllegalArgumentException
                 | NoSuchElementException
                 | IndexOutOfBoundsException exception) {
            System.out.println(
                    "[Error] loading current day: "
                            + exception.getMessage()
            );
        }
    }

    public static void saveRegularUsers(ArrayList<RegularUser> users) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(REGULAR_USERS_FILE))) {
            for (RegularUser user : users) {
                writer.println(user.toFileString());
            }
            System.out.println(ConsoleColors.GREEN + "[Database] Regular users saved successfully." + ConsoleColors.RESET);
        } catch (IOException e) {
            System.out.println(ConsoleColors.RED + "[Error] saving users: " + e.getMessage() + ConsoleColors.RESET);
        }
    }

    public static void loadRegularUsers() {
        File file = new File(REGULAR_USERS_FILE);
        if (!file.exists()) {
            return;
        }
        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                if (line.isBlank()) {
                    continue;
                }
                String type = line.split(SECTION)[0];
                RegularUser user = RegularUser.createEmptyUser(type, line.split(SECTION)[1]);
                user.fromFileString(line);

                if (!user.isActive()) {
                    UserRepository.getInstance().addToBlacklist(user);
                }
                UserRepository.getInstance().addRegularUser(user);
            }
            System.out.println(ConsoleColors.GREEN + "[Database] All Regular Users loaded successfully." + ConsoleColors.RESET);
        } catch (DataNotFoundException | InvalidInputException | BlacklistedIdException | FileNotFoundException e) {
            System.out.println("[Error] loading users: " + e.getMessage());
        }
    }


    //-------------------------------------------------------------------------------------------------------------------
    public static void saveSupporters(ArrayList<Supporter> supporters) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(SUPPORTERS_FILE))) {
            for (Supporter supporter : supporters) {
                writer.println(supporter.toFileString());
            }
            System.out.println(ConsoleColors.GREEN + "[Database] Supporters saved successfully." + ConsoleColors.RESET);
        } catch (IOException e) {
            System.out.println("[Error] saving supporters: " + e.getMessage());
        }

    }

    public static void loadSupporters() {
        File file = new File(SUPPORTERS_FILE);
        if (!file.exists()) {
            return;
        }

        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                if (line.isBlank()) {
                    continue;
                }
                String id = line.split(SECTION)[0];
                Supporter supporter = Supporter.createFromRepository(id, "", "", "");
                supporter.fromFileString(line);

                if (!supporter.isActive()) {
                    UserRepository.getInstance().addToBlacklist(supporter);
                }
                UserRepository.getInstance().addSupporter(supporter);
            }
            System.out.println(ConsoleColors.GREEN + "[Database] All supporters loaded successfully." + ConsoleColors.RESET);
        } catch (DataNotFoundException | InvalidInputException | BlacklistedIdException | FileNotFoundException e) {
            System.out.println("[Error] loading supporters: " + e.getMessage());
        }
    }

    //--------------------------------------------------------------------------------------------------------------------
    public static void saveItems(ArrayList<Item> items) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(ITEMS_FILE))) {
            for (Item item : items) {
                writer.println(item.toFileString());
            }
            System.out.println(ConsoleColors.GREEN + "[Database] All items saved." + ConsoleColors.RESET);
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public static void loadItems() {
        File file = new File(ITEMS_FILE);
        if (!file.exists()) {
            return;
        }
        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                if (line.isBlank()) {
                    continue;
                }
                processItemLine(line);
            }
            System.out.println(ConsoleColors.GREEN + "[Database] All items loaded successfully into their categories." + ConsoleColors.RESET);
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("[Error] loading items: " + e.getMessage());
        }
    }

    private static void processItemLine(String line) {
        String[] data = line.split(SECTION);
        String type = data[0];
        Item item = null;
        switch (type) {
            case "BOOK":
                item = new Book(null, 0, null, 0, null, 0, null, null, null, 0);
                break;
            case "MAGAZINE":
                item = new Magazine(null, 0, null, 0, null, 0, null, null, null, null, 0);
                break;
            case "EBOOK":
                item = new Ebook(null, 0, null, 0, null, 0, null, 0, null, null);
                break;
            case "AUDIOBOOK":
                item = new AudioBook(null, 0, null, 0, null, 0, null, 0, null, null, null);
                break;
            default:
                System.out.println("[Error] Unknown item type: " + type);
                return;
        }

        if (item != null) {
            item.fromFileString(line);
            ItemRepository.getInstance().addItem(item);
            if (item.getSeller() != null && !item.getSeller().getMyItemIds().contains(item.getId())) {
                item.getSeller().addItemId(item.getId());

            }
        }
    }

    //--------------------------------------------------------------------------------------------------------------------------------
    public static void saveMessages(ArrayList<Message> messages) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(MESSAGES_FILE))) {
            for (Message msg : messages) {
                writer.println(msg.toFileString());
            }
            System.out.println(ConsoleColors.GREEN + "[Database] Messages saved successfully." + ConsoleColors.RESET);
        } catch (IOException e) {
            ErrorHandler.printError("[Error] saving messages: " + e.getMessage());
        }
    }

    public static void loadMessages() {
        File file = new File(MESSAGES_FILE);
        if (!file.exists()) {
            return;
        }
        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                if (line.isBlank()) {
                    continue;
                }
                String[] input = line.split(SECTION);
                String reply = input[3].equals("NO_REPLY") ? null : input[3];
                LocalDate resolvedDate = null;
                if (input.length > 7 && !input[7].equals("NO_DATE")) {
                    resolvedDate = LocalDate.parse(input[7]);
                }
                Message msg = new Message(input[0], input[1], LocalDate.parse(input[2]),
                        reply, MessageStatus.valueOf(input[4]),
                        Department.valueOf(input[6]));
                msg.setResolvedDate(resolvedDate);
                msg.setActive(Boolean.parseBoolean(input[5]));
                MessageRepository.getInstance().addMessage(msg);
            }
            System.out.println(ConsoleColors.GREEN + "[Database] All messages loaded successfully." + ConsoleColors.RESET);
        } catch (DataNotFoundException | InvalidInputException | BlacklistedIdException | FileNotFoundException e) {
            ErrorHandler.printError("[Error] loading messages: " + e.getMessage());
        }
    }

    //------------------------------------------------------------------------------------------------------------------
    public static void saveSellers(ArrayList<Seller> sellers) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(SELLERS_FILE))) {
            for (Seller seller : sellers) {
                writer.println(seller.toFileString());
            }
            System.out.println(ConsoleColors.GREEN + "[Database] Sellers saved successfully." + ConsoleColors.RESET);
        } catch (IOException e) {
            System.out.println("[Error] saving sellers: " + e.getMessage());
        }
    }

    public static void loadSellers() {
        File file = new File(SELLERS_FILE);
        if (!file.exists()) {
            return;
        }
        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                if (line.isBlank()) {
                    continue;
                }
                String[] input = line.split(SECTION);
                Seller seller = new Seller(input[1], input[2], input[3]);
                seller.fromFileString(line);
                UserRepository.getInstance().addSeller(seller);
                if (!seller.isActive()) {
                    UserRepository.getInstance().addToBlacklist(seller);
                }
            }
            System.out.println(ConsoleColors.GREEN + "[Database] All sellers loaded successfully." + ConsoleColors.RESET);
        } catch (DataNotFoundException | InvalidInputException | BlacklistedIdException | FileNotFoundException e) {
            System.out.println("Error loading sellers: " + e.getMessage());
        }
    }

    //-----------------------------------------------------------------------------------------------------------------------

    public static void saveManagers(ArrayList<Manager> managers) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(MANAGERS_FILE))) {
            for (Manager m : managers) {
                writer.println(m.toFileString());
            }
            System.out.println(ConsoleColors.GREEN + "[Database] Managers saved successfully." + ConsoleColors.RESET);
        } catch (IOException e) {
            System.out.println("[Error] saving managers: " + e.getMessage());
        }
    }

    public static void loadManagers() {
        File file = new File(MANAGERS_FILE);
        if (!file.exists()) {
            return;
        }

        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                if (line.isBlank()) {
                    continue;
                }
                String id = line.split(SECTION)[0];
                Manager newManager = new Manager(id, "", "", "", null, true);
                newManager.fromFileString(line);
                if (!newManager.isActive()) {
                    UserRepository.getInstance().addToBlacklist(newManager);
                }
                UserRepository.getInstance().addManager(newManager);
            }
            System.out.println(ConsoleColors.GREEN + "[Database] All managers loaded successfully." + ConsoleColors.RESET);
        } catch (IOException e) {
            System.out.println("[Error] loading managers: " + e.getMessage());
        }
    }
    //-----------------------------------------------------------------------------------------------------------------

    public static void saveReservations(ArrayList<Reservation> reservations) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(RESERVATIONS_FILE))) {
            for (Reservation res : reservations) {
                writer.println(res.toFileString());
            }
            System.out.println(ConsoleColors.GREEN + "[Database] Reservations saved successfully." + ConsoleColors.RESET);
        } catch (IOException e) {
            ErrorHandler.printError("[Error] saving reservations: " + e.getMessage());
        }
    }

    public static void loadReservations() {
        File file = new File(RESERVATIONS_FILE);
        if (!file.exists()) {
            return;
        }
        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                if (line.isBlank()) {
                    continue;
                }
                String[] input = line.split(SECTION);
                LocalDate priorityStart = null;
                if (input.length >= 5 && !"WAITING".equals(input[4])) {
                    priorityStart = LocalDate.parse(input[4]);
                }
                Reservation res = new Reservation(
                        input[0], input[1], LocalDate.parse(input[2]),
                        Boolean.parseBoolean(input[3]), priorityStart
                );
                ReservationRepository.getInstance().addReservation(res);
            }
            System.out.println(ConsoleColors.GREEN + "[Database] All reservations loaded successfully." + ConsoleColors.RESET);
        } catch (DataNotFoundException | InvalidInputException | BlacklistedIdException | FileNotFoundException e) {
            ErrorHandler.printError("[Error] loading reservations: " + e.getMessage());
        }
    }

}
