package ir.ac.kntu.model.notification;

import java.time.LocalDate;

public class Notification {
    private final String userId;
    private final NotificationType type;
    private final String itemId;
    private final LocalDate eventDate;
    private final LocalDate createdDate;
    private boolean read;

    public Notification(
            String userId, NotificationType type, String itemId,
            LocalDate eventDate, LocalDate createdDate, boolean read
    ) {
        this.userId = userId;
        this.type = type;
        this.itemId = itemId;
        this.eventDate = eventDate;
        this.createdDate = createdDate;
        this.read = read;
    }

    public String toFileString() {
        return userId + "|" + type + "|" + itemId + "|"
                + eventDate + "|" + createdDate + "|" + read;
    }

    public static Notification fromFileString(String line) {
        String[] parts = line.split("\\|");
        if (parts.length != 6) {
            throw new IllegalArgumentException(
                    "Invalid notification data."
            );
        }
        return new Notification(
                parts[0],
                NotificationType.valueOf(parts[1]),
                parts[2],
                LocalDate.parse(parts[3]),
                LocalDate.parse(parts[4]),
                Boolean.parseBoolean(parts[5])
        );
    }

    public boolean isSameEvent(Notification other) {
        return userId.equals(other.userId)
                && type == other.type
                && itemId.equals(other.itemId)
                && eventDate.equals(other.eventDate);
    }

    public String getUserId() {
        return userId;
    }

    public NotificationType getType() {
        return type;
    }

    public String getItemId() {
        return itemId;
    }

    public LocalDate getEventDate() {
        return eventDate;
    }

    public LocalDate getCreatedDate() {
        return createdDate;
    }

    public boolean isRead() {
        return read;
    }

    public void markAsRead() {
        read = true;
    }
}
