package ir.ac.kntu.repository;

import ir.ac.kntu.exception.DataNotFoundException;
import ir.ac.kntu.exception.DuplicateDataException;
import ir.ac.kntu.model.items.Item;
import ir.ac.kntu.model.reservation.Reservation;
import ir.ac.kntu.service.items.ItemService;
import ir.ac.kntu.service.notification.NotificationService;
import ir.ac.kntu.service.system.DayContainer;
import ir.ac.kntu.service.system.SystemSettings;
import ir.ac.kntu.ui.utils.ConsoleColors;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;

public class ReservationRepository {
    private static final ReservationRepository INSTANCE = new ReservationRepository();

    private BaseRepository<Reservation> archivedReservations = new BaseRepository<>("HELLO");

    private ReservationRepository() {}

    public static ReservationRepository getInstance() {
        return INSTANCE;
    }

    public ArrayList<Reservation> getActiveReservations() {
        refreshAllQueues();
        return archivedReservations.getValid();
    }

    public void addReservation(
            Reservation reservation
    ) throws DuplicateDataException {
        refreshAllQueues();
        for (Reservation res : archivedReservations.getValid()) {
            if (res.getUserId().equals(reservation.getUserId()) &&
                    res.getItemId().equals(reservation.getItemId())) {
                throw new DuplicateDataException(
                        ConsoleColors.RED
                                + "[Error]You have already reserved this item!"
                                + ConsoleColors.RESET
                );
            }
        }
        ArrayList<Reservation> userReservations =
                getReservationsByUserId(reservation.getUserId());
        int limit = SystemSettings.getInstance()
                .getMaxConcurrentReservations();
        if (userReservations.size() >= limit) {
            throw new DuplicateDataException(
                    ConsoleColors.RED + "[Error]Limit reached! "
                            + "You cannot have more than " + limit
                            + " active reservations."
                            + ConsoleColors.RESET
            );
        }
        archivedReservations.add(reservation);
        refreshQueue(reservation.getItemId());
    }

    public void removeReservation(
            Reservation reservation
    ) throws DataNotFoundException {
        archivedReservations.remove(reservation);
        refreshQueue(reservation.getItemId());
    }

    public ArrayList<Reservation> getReservationsByUserId(String userId) {
        refreshAllQueues();
        ArrayList<Reservation> userRes = new ArrayList<>();
        for (Reservation res : archivedReservations.getValid()) {
            if (res.getUserId().equals(userId)) {
                userRes.add(res);
            }
        }
        return userRes;
    }

    public boolean canUserBorrow(String itemId, String userId) {
        Item item = ItemService.findItemById(itemId);
        if (item == null || !item.isAvailable()) {
            return false;
        }
        Reservation priority = getPriorityReservation(itemId);
        return priority == null || priority.getUserId().equals(userId);
    }

    public boolean canUserReserve(String itemId, String userId) {
        Item item = ItemService.findItemById(itemId);
        if (item == null || !item.isActive()) {
            return false;
        }

        refreshQueue(itemId);
        ArrayList<Reservation> queue = getQueue(itemId);
        for (Reservation reservation : queue) {
            if (reservation.getUserId().equals(userId)) {
                return false;
            }
        }
        return !item.isAvailable() || !queue.isEmpty();
    }

    public Reservation getPriorityReservation(String itemId) {
        refreshQueue(itemId);
        for (Reservation reservation : getQueue(itemId)) {
            if (reservation.getPriorityStartDate() != null
                    && !reservation.isExpired()) {
                return reservation;
            }
        }
        return null;
    }

    public void completeReservation(String itemId, String userId) {
        for (Reservation reservation : getQueue(itemId)) {
            if (reservation.getUserId().equals(userId)) {
                reservation.setActive(false);
                break;
            }
        }
        refreshQueue(itemId);
    }

    public void refreshQueue(String itemId) {
        Item item = ItemService.findItemById(itemId);
        if (item == null || !item.isAvailable()) {
            return;
        }

        LocalDate nextStart = DayContainer.getCurrentDate();
        for (Reservation reservation : getQueue(itemId)) {
            boolean newlyActivated =
                    reservation.getPriorityStartDate() == null;
            reservation.startPriority(nextStart);
            if (!reservation.isExpired()) {
                if (newlyActivated) {
                    NotificationService.registerReservationAvailable(
                            reservation
                    );
                }
                return;
            }
            nextStart = reservation.getExpiryDate().plusDays(1);
            reservation.setActive(false);
        }
    }

    private ArrayList<Reservation> getQueue(String itemId) {
        ArrayList<Reservation> queue = new ArrayList<>();
        for (Reservation reservation : archivedReservations.getValid()) {
            if (reservation.getItemId().equals(itemId)) {
                queue.add(reservation);
            }
        }
        queue.sort(Comparator.comparing(
                reservation -> reservation.getReservationDate()
        ));
        return queue;
    }

    public void refreshAllQueues() {
        Set<String> itemIds = new HashSet<>();
        for (Reservation reservation : archivedReservations.getValid()) {
            itemIds.add(reservation.getItemId());
        }
        for (String itemId : itemIds) {
            refreshQueue(itemId);
        }
    }
}
