package ir.ac.kntu.service.notification;

import ir.ac.kntu.model.items.Item;
import ir.ac.kntu.model.notification.Notification;
import ir.ac.kntu.model.notification.NotificationType;
import ir.ac.kntu.model.reservation.Reservation;
import ir.ac.kntu.model.users.regular.RegularUser;
import ir.ac.kntu.repository.NotificationRepository;
import ir.ac.kntu.repository.ReservationRepository;
import ir.ac.kntu.repository.UserRepository;
import ir.ac.kntu.service.items.ItemService;
import ir.ac.kntu.service.system.DayContainer;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Map;

public final class NotificationService {
    private NotificationService() {
    }

    public static void registerReservationAvailable(
            Reservation reservation
    ) {
        Notification notification = new Notification(
                reservation.getUserId(),
                NotificationType.RESERVATION_AVAILABLE,
                reservation.getItemId(),
                reservation.getPriorityStartDate(),
                DayContainer.getCurrentDate(),
                false
        );
        NotificationRepository.getInstance().addIfMissing(notification);
    }

    public static void checkUpcomingDueDates(RegularUser user) {
        LocalDate today = DayContainer.getCurrentDate();
        for (Map.Entry<String, LocalDate> loan
                : user.getBorrowedItems().entrySet()) {
            long daysRemaining = ChronoUnit.DAYS.between(
                    today, loan.getValue()
            );
            if (daysRemaining >= 0 && daysRemaining < 3) {
                registerDueDateReminder(
                        user, loan.getKey(), loan.getValue(), today
                );
            }
        }
    }

    public static void checkAllNotifications() {
        ReservationRepository.getInstance().refreshAllQueues();
        for (RegularUser user
                : UserRepository.getInstance().getValidRegularUsers()) {
            checkUpcomingDueDates(user);
        }
    }

    private static void registerDueDateReminder(
            RegularUser user, String itemId,
            LocalDate dueDate, LocalDate today
    ) {
        Notification notification = new Notification(
                user.getId(),
                NotificationType.DUE_DATE_REMINDER,
                itemId,
                dueDate,
                today,
                false
        );
        NotificationRepository.getInstance().addIfMissing(notification);
    }

    public static ArrayList<Notification> getNotifications(
            RegularUser user
    ) {
        return NotificationRepository.getInstance()
                .getByUserId(user.getId());
    }

    public static int getUnreadCount(RegularUser user) {
        return NotificationRepository.getInstance()
                .getUnreadCount(user.getId());
    }

    public static String getTitle(Notification notification) {
        if (notification.getType()
                == NotificationType.RESERVATION_AVAILABLE) {
            return "Reserved item available";
        }
        return "Return date is near";
    }

    public static String getMessage(Notification notification) {
        String itemName = getItemName(notification.getItemId());
        if (notification.getType()
                == NotificationType.RESERVATION_AVAILABLE) {
            return itemName + " is ready for pickup.";
        }
        return itemName + " is due on "
                + notification.getEventDate() + ".";
    }

    private static String getItemName(String itemId) {
        Item item = ItemService.findItemById(itemId);
        if (item == null) {
            return "Item " + itemId;
        }
        return item.getTitle();
    }
}
