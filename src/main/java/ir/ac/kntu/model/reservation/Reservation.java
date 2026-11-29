package ir.ac.kntu.model.reservation;

import ir.ac.kntu.api.SoftDeletable;
import ir.ac.kntu.api.Storable;
import ir.ac.kntu.service.items.ItemService;
import ir.ac.kntu.service.system.DayContainer;
import ir.ac.kntu.service.system.SystemSettings;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Reservation implements SoftDeletable, Storable {
    private String itemId;
    private String userId;
    private LocalDate reservationDate;
    private LocalDate priorityStartDate;
    private boolean isActive = true;

    public Reservation(
            String itemId, String userId,
            LocalDate reservationDate, boolean isActive
    ) {
        this(
                itemId, userId, reservationDate,
                isActive, reservationDate
        );
    }

    public Reservation(
            String itemId, String userId, LocalDate reservationDate,
            boolean isActive, LocalDate priorityStartDate
    ) {
        this.itemId = itemId;
        this.userId = userId;
        this.reservationDate = reservationDate;
        this.isActive = isActive;
        this.priorityStartDate = priorityStartDate;
    }

    @Override
    public String toFileString() {
        String priorityDate = priorityStartDate == null
                ? "WAITING" : priorityStartDate.toString();
        return itemId + "|" + userId + "|" + reservationDate
                + "|" + isActive + "|" + priorityDate;
    }

    @Override
    public void fromFileString(String data) {
        String[] input = data.split("\\|");
        this.reservationDate = LocalDate.parse(input[2]);
        this.setActive(Boolean.parseBoolean(input[3]));
        this.priorityStartDate = parsePriorityDate(input);
    }

    private LocalDate parsePriorityDate(String[] input) {
        if (input.length < 5 || "WAITING".equals(input[4])) {
            return null;
        }
        return LocalDate.parse(input[4]);
    }

    public boolean isExpired() {
        if (priorityStartDate == null) {
            return false;
        }
        return DayContainer.getCurrentDate().isAfter(getExpiryDate());
    }

    public String getStatus() {
        if (!isActive) {
            return "Cancelled";
        }
        if (isExpired()) {
            return "Expired";
        }
        if (priorityStartDate == null) {
            return "In Queue";
        }
        if (ItemService.findItemById(itemId) != null
                && ItemService.findItemById(itemId).isAvailable()) {
            return "Ready for Pickup";
        }
        return "In Queue";
    }

    public long getRemainingDays() {
        if (priorityStartDate == null) {
            return 0;
        }
        long remaining = ChronoUnit.DAYS.between(
                DayContainer.getCurrentDate(), getExpiryDate()
        );
        return Math.max(0, remaining);
    }

    @Override
    public boolean isActive() {
        return isActive;
    }

    @Override
    public void setActive(boolean active) {
        this.isActive = active;
    }


    public String getItemId() {
        return itemId;
    }

    public String getUserId() {
        return userId;
    }

    public LocalDate getReservationDate() {
        return reservationDate;
    }

    public LocalDate getPriorityStartDate() {
        return priorityStartDate;
    }

    public void startPriority(LocalDate startDate) {
        if (priorityStartDate == null) {
            priorityStartDate = startDate;
        }
    }

    public LocalDate getExpiryDate() {
        if (priorityStartDate == null) {
            return null;
        }
        int validityDays = SystemSettings.getInstance()
                .getReservationValidityDays();
        return priorityStartDate.plusDays(validityDays);
    }

    @Override
    public String toString() {
        String status = "Active";
        if (!isActive) {
            status = "Cancelled";
        } else if (isExpired()) {
            status = "Expired";
        }
        return "Item ID: " + itemId +
                " | Date: " + reservationDate +
                " | Status: " + status;
    }
}
