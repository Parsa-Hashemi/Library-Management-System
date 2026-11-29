package ir.ac.kntu.service.system;

public class SystemSettings {
    private static SystemSettings instance = new SystemSettings();

    private int maxLoanDays = 14;
    private double lateFeePerDay = 5000.0;
    private int reservationValidityDays = 3;
    private int maxConcurrentReservations = 3;

    private SystemSettings() {}

    public static SystemSettings getInstance() {
        return instance;
    }

    public int getMaxLoanDays() {
        return maxLoanDays;
    }

    public void setMaxLoanDays(int days) {
        this.maxLoanDays = days;
    }

    public double getLateFeePerDay() {
        return lateFeePerDay;
    }

    public void setLateFeePerDay(double fee) {
        this.lateFeePerDay = fee;
    }

    public int getReservationValidityDays() {
        return reservationValidityDays;
    }

    public void setReservationValidityDays(int days) {
        this.reservationValidityDays = days;
    }

    public int getMaxConcurrentReservations() {
        return maxConcurrentReservations;
    }

    public void setMaxConcurrentReservations(int count) {
        this.maxConcurrentReservations = count;
    }

}
