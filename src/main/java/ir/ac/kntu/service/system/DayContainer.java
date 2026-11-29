package ir.ac.kntu.service.system;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public final class DayContainer {
    private static LocalDate firstDate = LocalDate.now();
    private static int currentDay = 1;

    private DayContainer() {
    }

    public static int getCurrentDay() {
        return currentDay;
    }

    public static LocalDate getCurrentDate() {
        return firstDate.plusDays(currentDay - 1);
    }

    public static LocalDateTime getCurrentDateTime() {
        return getCurrentDate().atTime(LocalTime.now());
    }

    public static void nextDay() {
        currentDay++;
    }

    public static LocalDate getFirstDate() {
        return firstDate;
    }

    public static void restore(int savedDay, LocalDate savedFirstDate) {
        if (savedDay < 1 || savedFirstDate == null) {
            throw new IllegalArgumentException("Invalid saved day data.");
        }
        currentDay = savedDay;
        firstDate = savedFirstDate;
    }
}
