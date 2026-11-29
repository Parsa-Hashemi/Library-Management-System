package ir.ac.kntu.model.finance;

import ir.ac.kntu.service.system.DayContainer;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transaction {
    // We don't want them to change, the transaction is always the same, it's not going to change!
    private final TransactionType type;
    private final double amount;
    private final String shortMessage;
    private final String reason;
    private final LocalDateTime timeDate;

    // The class is packageAccess because we only want it to be used in Wallet!
    Transaction(TransactionType type, double amount, String shortMessage, String reason) {
        this.type = type;
        this.amount = amount;
        this.shortMessage = shortMessage;
        this.reason = reason;
        this.timeDate = DayContainer.getCurrentDateTime();
    }
    // The class is public because we want it to be used in FileRepository!
    public Transaction(TransactionType type, double amount, String shortMessage, String reason, LocalDateTime timeDate) {
        this.type = type;
        this.amount = amount;
        this.shortMessage = shortMessage;
        this.reason = reason;
        this.timeDate = timeDate;
    }

    public String getReason() {
        return reason;
    }

    public String getShortMessage() {
        return shortMessage;
    }

    public TransactionType getType(){
        return type;
    }

    public double getAmount(){
        return amount;
    }

    public LocalDateTime getTimeDate(){
        return timeDate;
    }

    // Making a short message: sign for the transaction, and adding the message to it!
    public String toShortString() {
        String sign ="";
        if(type==TransactionType.DEPOSIT) {
            sign = "+";
        } else {
            sign = "-";
        }
        return shortMessage + ": " + sign + amount;
    }

    // Making a long message: all the details!
    public void printDetails() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        System.out.println("=== Transaction Details ===");
        System.out.println("Type: " + type);
        System.out.println("Amount: " + amount);
        System.out.println("Summary: " + shortMessage);
        System.out.println("Description: " + reason);
        System.out.println("Date/Time: " + timeDate.format(formatter));
        System.out.println("===========================");
    }
}
