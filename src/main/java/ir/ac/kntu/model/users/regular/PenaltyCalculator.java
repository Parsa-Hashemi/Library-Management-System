package ir.ac.kntu.model.users.regular;
import ir.ac.kntu.service.system.DayContainer;
import ir.ac.kntu.service.system.SystemSettings;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import java.util.HashMap;
import java.util.Map;

public class PenaltyCalculator {
    private String hello;

    public PenaltyCalculator(String hello) {
        this.hello=hello;
    }

    public double calculateTotalFine(RegularUser user) {
        double sum = 0;
        for (String itemId : user.getBorrowedItemIds()) {
            sum += user.calculateFineForItem(itemId);
        }
        return sum;
    }

    public double calculateFineForItem(String itemId,RegularUser user) {
        LocalDate dueDate = user.getBorrowedItemsMap().get(itemId);
        if (dueDate == null) {
            return 0.0;
        }

        long overdueDays = ChronoUnit.DAYS.between(
                dueDate, DayContainer.getCurrentDate()
        );
        return Math.max(0, overdueDays)
                * SystemSettings.getInstance().getLateFeePerDay();
    }

    public Map<String, Double> getFinesMap(RegularUser user) {
        Map<String, Double> fines = new HashMap<>();
        for (String itemId : user.getBorrowedItemIds()) {
            double fine = calculateFineForItem(itemId,user);
            if (fine > 0) {
                fines.put(itemId, fine);
            }
        }
        return fines;
    }

    public String getHello() {
        return hello;
    }
}
