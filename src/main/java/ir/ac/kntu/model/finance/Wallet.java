package ir.ac.kntu.model.finance;

import ir.ac.kntu.exception.DataNotFoundException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;

public class Wallet {
    private double balance;
    private ArrayList<Transaction> transactions;

    // Making a wallet just one time for each person, at first, the balance should be 0, and a list of transactions!
    public Wallet() {
        this.balance = 0.0;
        this.transactions = new ArrayList<>();
        transactions.add(new Transaction(TransactionType.DEPOSIT, 0.0, "Wallet Created", "Initial wallet initialization."));
    }
    public Wallet(String again) {
        if(again.equals("again")) {
            this.balance = 0.0;
            this.transactions = new ArrayList<>();
        }
    }



    public void loadTransactions(String txStr) {
        this.transactions.clear();
        if (txStr == null || "NONE".equals(txStr) || txStr.isEmpty()) {
            return;
        }
        String[] txArray = txStr.split(";");
        for (String t : txArray) {
            String[] txData = t.split(":");
            if (txData.length >= 5) {
                TransactionType type = TransactionType.valueOf(txData[0]);
                double amount = Double.parseDouble(txData[1]);
                String shortMessage = txData[2];
                String reason = String.join(
                        ":",
                        Arrays.copyOfRange(
                                txData, 3, txData.length - 1
                        )
                );
                LocalDateTime timeDate = LocalDate.parse(
                        txData[txData.length - 1]
                ).atTime(12, 0, 0);
                this.transactions.add(new Transaction(type, amount, shortMessage, reason, timeDate));
            }
        }
    }

    public String toFileString() {
        if (transactions.isEmpty()){
            return "NONE";
        }
        StringBuilder sb = new StringBuilder();
        for (Transaction tx : transactions) {
            sb.append(tx.getType()).append(":")
                    .append(tx.getAmount()).append(":")
                    .append(tx.getShortMessage()).append(":")
                    .append(tx.getReason()).append(":")
                    .append(tx.getTimeDate().toLocalDate()).append(";");
        }
        return sb.toString();
    }

    // To get the balance!
    public double getBalance() {
        return balance;
    }

    // When there is a deposition for charging the balance!
    public boolean deposit(double amount) {
        if (amount > 0) {
            this.balance += amount;
            String shortMessage = "Account Top-up";
            String reason = "User manually deposited " + amount + " Tomans to top up the wallet balance.";
            transactions.add(new Transaction(TransactionType.DEPOSIT, amount, shortMessage, reason));
            return true;
        }
        return false;
    }

    // When there is a deduction for buying a book or paying debt!
    public boolean deduct(double amount, String shortMessage, String reason) {
        if (amount > 0 && this.balance >= amount) {
            this.balance -= amount;
            transactions.add(new Transaction(TransactionType.DEDUCTION, amount, shortMessage, reason));
            return true;
        }
        return false;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    // When we want to print the transaction list for not very detailed information!
    public void printHistory() {
        if (transactions.isEmpty()) {
            System.out.println("No transactions recorded.");
            return;
        }
        System.out.println("=== Transaction History Summary ===");
        for (int i = 0; i < transactions.size(); i++) {
            System.out.println((i + 1) + ". " + transactions.get(i).toShortString());
        }
        System.out.println("===================================");
    }

    public boolean payFine(double payAmount, String itemId) {
        String massage = "Overdue Fine Paid";
        String reason = "Penalty fee settled for late return of item ID: " + itemId;
        return deduct(payAmount, massage, reason);
    }

    public void printHistoryFiltered(LocalDateTime start, LocalDateTime end) {
        System.out.println("=== Filtered Transaction History ===");
        int count = 1;
        for (Transaction t : transactions) {
            if (!t.getTimeDate().isBefore(start) && !t.getTimeDate().isAfter(end)) {
                System.out.println(count + ". " + t.toShortString());
                count++;
            }
        }
        if (count == 1) {
            throw new DataNotFoundException("No transactions found in this date range.");
        }
        System.out.println("====================================");
    }

    // When we want to print a specific transaction with detailed information!
    public void printDetailedTransaction(int index) {
        int realIndex = index - 1;
        if (realIndex < 0 || realIndex >= transactions.size()) {
            System.out.println("Invalid transaction number!");
            return;
        }
        transactions.get(realIndex).printDetails();
    }

    public void addTransaction(Transaction transaction){
        transactions.add(transaction);
    }

    public ArrayList<Transaction> getTransactions(){
        return new ArrayList<>(transactions);
    }
}
