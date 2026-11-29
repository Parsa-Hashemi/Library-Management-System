package ir.ac.kntu.repository;

import ir.ac.kntu.model.notification.Notification;

import java.util.ArrayList;
import java.util.Comparator;

public final class NotificationRepository {
    private static final NotificationRepository INSTANCE =
            new NotificationRepository();

    private final ArrayList<Notification> notifications = new ArrayList<>();

    private NotificationRepository() {
    }

    public static NotificationRepository getInstance() {
        return INSTANCE;
    }

    public synchronized void addIfMissing(Notification notification) {
        for (Notification savedNotification : notifications) {
            if (savedNotification.isSameEvent(notification)) {
                return;
            }
        }
        notifications.add(notification);
    }

    public synchronized ArrayList<Notification> getByUserId(String userId) {
        ArrayList<Notification> userNotifications = new ArrayList<>();
        for (int index = notifications.size() - 1; index >= 0; index--) {
            Notification notification = notifications.get(index);
            if (notification.getUserId().equals(userId)) {
                userNotifications.add(notification);
            }
        }
        userNotifications.sort(
                Comparator.comparing(
                        (Notification notification) ->
                                notification.getCreatedDate()
                ).reversed()
        );
        return userNotifications;
    }

    public synchronized ArrayList<Notification> getAllNotifications() {
        return new ArrayList<>(notifications);
    }

    public synchronized int getUnreadCount(String userId) {
        int unreadCount = 0;
        for (Notification notification : notifications) {
            if (notification.getUserId().equals(userId)
                    && !notification.isRead()) {
                unreadCount++;
            }
        }
        return unreadCount;
    }
}
