package ir.ac.kntu.ui.handler;

import ir.ac.kntu.exception.AlreadyBorrowedException;
import ir.ac.kntu.exception.DataNotFoundException;
import ir.ac.kntu.exception.DuplicateDataException;
import ir.ac.kntu.exception.InvalidInputException;
import ir.ac.kntu.model.reservation.Reservation;
import ir.ac.kntu.model.items.Item;
import ir.ac.kntu.model.users.regular.RegularUser;
import ir.ac.kntu.repository.ItemRepository;
import ir.ac.kntu.repository.ReservationRepository;
import ir.ac.kntu.service.items.ItemService;
import ir.ac.kntu.service.system.DayContainer;
import ir.ac.kntu.ui.utils.ConsoleColors;
import ir.ac.kntu.ui.utils.ErrorHandler;
import ir.ac.kntu.ui.utils.UIArt;

import java.util.ArrayList;
import java.util.Scanner;

public class ReservationHandler {
    private final Scanner scanner;
    private static final String STR_BACK = "back";
    private static final String CHOOSE_OPTION = "Choose an option: ";
    private static final String CANCELLED="Cancelled";

    public ReservationHandler(Scanner scanner) {
        this.scanner = scanner;
    }

    public void executeReservationOptions(RegularUser regularUser) {
        while (true) {
            try {
                UIArt.printReservationMenu();
                String menuInput = prompt("Type \""+ STR_BACK + "\" to log out.\n" + CHOOSE_OPTION);

                int menuChoice = toInt(menuInput);

                switch (menuChoice) {
                    case 1:
                        handleAddingReserveProcess(regularUser);
                        break;
                    case 2:
                        handleViewReservesProcess(regularUser);
                        break;
                    case 3:
                        handleRemovingReserveProcess(regularUser);
                        break;
                    case 4:
                        return;
                    default:
                        throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
                }
            } catch (InvalidInputException |DataNotFoundException e) {
                if (e.getMessage().equals(CANCELLED)) {
                    return;
                }
                ErrorHandler.printError(e.getMessage());
            }
        }
    }
    ///////
    ///
    ///

    private void handleAddingReserveProcess(RegularUser regularUser) {
        ArrayList<Item> reservableItems =
                getReservableItems(regularUser);
        if (reservableItems.isEmpty()) {
            throw new DataNotFoundException("No items available for reservation at the moment.");
        }

        displayAvailableReservations(reservableItems);

        try {
            String choice = prompt("Enter the number of the item you want to reserve: ");
            processReservation(choice, reservableItems, regularUser);
        } catch (InvalidInputException | DuplicateDataException | AlreadyBorrowedException | DataNotFoundException e) {
            if (CANCELLED.equals(e.getMessage())){
                return;
            }
            ErrorHandler.printError(e.getMessage());
        }
    }

    private ArrayList<Item> getReservableItems(RegularUser user) {
        ArrayList<Item> reservableItems = new ArrayList<>();
        for (Item item : ItemRepository.getInstance().getAllItems()) {
            boolean canReserve = ReservationRepository.getInstance()
                    .canUserReserve(item.getId(), user.getId());
            if (canReserve) {
                reservableItems.add(item);
            }
        }
        return reservableItems;
    }

    private void displayAvailableReservations(ArrayList<Item> items) {
        System.out.println("--- Items Available for Reservation ---");
        for (int i = 0; i < items.size(); i++) {
            System.out.println(ConsoleColors.YELLOW + (i + 1) + ". " + items.get(i).getTitle() + ConsoleColors.RESET);
        }
    }

    private void processReservation(String choice, ArrayList<Item> items, RegularUser user) {
        int index = toInt(choice) - 1;

        if (index < 0 || index >= items.size()) {
            throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
        }

        Item selectedItem = items.get(index);
        if (user.getBorrowedItems().containsKey(selectedItem.getId())) {
            throw new AlreadyBorrowedException("You already have this item on loan!");
        }

        Reservation newReservation = new Reservation(
                selectedItem.getId(), user.getId(),
                DayContainer.getCurrentDate(), true, null
        );
        ReservationRepository.getInstance().addReservation(newReservation);

        System.out.println(ConsoleColors.GREEN + "Reservation successful!" + ConsoleColors.RESET);
    }




//    private void handleAddingReserveProcess(RegularUser regularUser) {
//        ArrayList<Item> unavailableItems = ItemRepository.getInstance().getUnavailableItems();
//        if (unavailableItems.isEmpty()) {
//            throw new DataNotFoundException("No items available for reservation at the moment.");
//        }
//        System.out.println("--- Items Available for Reservation ---");
//        for (int i = 0; i < unavailableItems.size(); i++) {
//            System.out.println(ConsoleColors.YELLOW + (i + 1) + ". " + unavailableItems.get(i).getTitle() + ConsoleColors.RESET);
//        }
//
//        try {
//            String choice = prompt("Enter the number of the item you want to reserve: ");
//            int index = toInt(choice) - 1;
//
//            if (index < 0 || index >= unavailableItems.size()) {
//                throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
//            }
//
//            Item selectedItem = unavailableItems.get(index);
//            if (regularUser.getBorrowedItems().containsKey(selectedItem.getId())) {
//                throw new AlreadyBorrowedException("You already have this item on loan!");
//            }
//
//            Reservation newReservation = new Reservation(
//                    selectedItem.getId(), regularUser.getId(),
//                    DayContainer.getCurrentDate(), true);
//            ReservationRepository.getInstance().addReservation(newReservation);
//
//            System.out.println(ConsoleColors.GREEN + "Reservation successful!" + ConsoleColors.RESET);
//
//        } catch (InvalidInputException | DuplicateDataException |AlreadyBorrowedException|DataNotFoundException e) {
//            if (e.getMessage().equals(CANCELLED)){
//                return;
//            }
//            ErrorHandler.printError(e.getMessage());
//        }
//    }

    private void handleViewReservesProcess(RegularUser regularUser) {
        ArrayList<Reservation> allRes = ReservationRepository.getInstance().getReservationsByUserId(regularUser.getId());

        if (allRes.isEmpty()) {
            throw new DataNotFoundException("No reservation history found.");
        }
        System.out.println("--- Your Reservation History ---");
        for (int i = 0; i < allRes.size(); i++) {
            Reservation res = allRes.get(i);
            Item item = ItemService.findItemById(res.getItemId());
            if (item == null) {
                System.out.println(ConsoleColors.RED + (i + 1) + ". [Error: Item Not Found]" + ConsoleColors.RESET);
                continue;
            }
            String status = getReservationStatus(res, item);
            System.out.println(ConsoleColors.YELLOW + (i + 1) + ". " + item.getTitle() +
                    " | Date: " + res.getReservationDate() +
                    " | Status: " + status + ConsoleColors.RESET);
        }
    }

    private String getReservationStatus(Reservation res, Item item) {
        if (res.isExpired()) {
            return ConsoleColors.RED + "[Expired]" + ConsoleColors.RESET;
        }
        if (!res.isActive()) {
            return ConsoleColors.RED + "[Canceled]" + ConsoleColors.RESET;
        }
        if (item.getCopiesAvailable() > 0 && isUserFirstInQueue(res)) {
            return ConsoleColors.GREEN + "[Ready for Pickup]" + ConsoleColors.RESET;
        }
        return "[In Queue]";
    }

    private boolean isUserFirstInQueue(Reservation reservation) {
        ArrayList<Reservation> allActive = ReservationRepository.getInstance().getActiveReservations();
        for (Reservation res : allActive) {
            if (res.getItemId().equals(reservation.getItemId())) {
                return res.getUserId().equals(reservation.getUserId());
            }
        }
        return false;
    }

    ////////////////////////////////////
    ///

    private void handleRemovingReserveProcess(RegularUser regularUser) {
        ArrayList<Reservation> activeReservations = getActiveReservations(regularUser);
        if (activeReservations.isEmpty()) {
            throw new DataNotFoundException("No active reservations found to cancel.");
        }

        displayReservations(activeReservations);

        try {
            String choice = prompt("Enter the number of the reservation to cancel: ");
            processCancellation(choice, activeReservations);
        } catch (InvalidInputException|DataNotFoundException e) {
            if (CANCELLED.equals(e.getMessage())){
                return;
            }
            ErrorHandler.printError(e.getMessage());
        }
    }

    private ArrayList<Reservation> getActiveReservations(RegularUser user) {
        ArrayList<Reservation> all = ReservationRepository.getInstance().getReservationsByUserId(user.getId());
        ArrayList<Reservation> active = new ArrayList<>();
        for (Reservation reservation : all) {
            if (reservation.isActive()){
                active.add(reservation);
            }
        }
        return active;
    }

    private void displayReservations(ArrayList<Reservation> active) {
        System.out.println("--- Your Active Reservations ---");
        for (int i = 0; i < active.size(); i++) {
            System.out.println(ConsoleColors.YELLOW + (i + 1) + ". " + active.get(i).toString() + ConsoleColors.RESET);
        }
    }

    private void processCancellation(String choice, ArrayList<Reservation> active) {
        int index = toInt(choice) - 1;
        if (index < 0 || index >= active.size()) {
            throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
        }

        Reservation resToCancel = active.get(index);
        ReservationRepository.getInstance().removeReservation(resToCancel);
        System.out.println(ConsoleColors.GREEN + "Reservation successfully cancelled." + ConsoleColors.RESET);
    }











//    private void handleRemovingReserveProcess(RegularUser regularUser) {
//        ArrayList<Reservation> userReservations = ReservationRepository.getInstance().getReservationsByUserId(regularUser.getId());
//        ArrayList<Reservation> activeReservations = new ArrayList<>();
//        for (Reservation r : userReservations) {
//            if (r.isActive()){
//                activeReservations.add(r);
//            }
//        }
//        if (activeReservations.isEmpty()) {
//            throw new DataNotFoundException("No active reservations found to cancel.");
//        }
//
//        System.out.println("--- Your Active Reservations ---");
//        for (int i = 0; i < activeReservations.size(); i++) {
//            System.out.println(ConsoleColors.YELLOW + (i + 1) + ". " + activeReservations.get(i).toString() + ConsoleColors.RESET);
//        }
//        try {
//            String choice = prompt("Enter the number of the reservation to cancel: ");
//            int index = toInt(choice) - 1;
//
//            if (index < 0 || index >= activeReservations.size()) {
//                throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
//            }
//
//            Reservation resToCancel = activeReservations.get(index);
//            ReservationRepository.getInstance().removeReservation(resToCancel);
//
//            System.out.println(ConsoleColors.GREEN + "Reservation successfully cancelled." + ConsoleColors.RESET);
//
//        } catch (InvalidInputException | DataNotFoundException e) {
//            if (e.getMessage().equals(CANCELLED)){
//                return;
//            }
//            ErrorHandler.printError(e.getMessage());
//        }
//    }

    private int toInt(String input) {
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            throw new InvalidInputException(ErrorHandler.INVALID_INPUT);
        }
    }

    private String prompt(String message) {
        System.out.print(message);
        String input = scanner.nextLine().trim();
        if (input.equalsIgnoreCase(STR_BACK)){
            throw new InvalidInputException(CANCELLED);
        }
        return input;
    }
}
