package ir.ac.kntu.service.auth;

import ir.ac.kntu.model.finance.Wallet;

import java.time.LocalDate;
import java.util.HashMap;

public class UserRegistrationData {
    private final int maxLimit;
    private final Wallet wallet;
    private final String id, fName, lName, pass, email, phone;
    private final HashMap<String, LocalDate> loans;

    public UserRegistrationData(int maxLimit, Wallet wallet, String id, String fName,
                                String lName, String pass, String email, String phone,
                                HashMap<String, LocalDate> loans) {
        this.maxLimit = maxLimit;
        this.wallet = wallet;
        this.id = id;
        this.fName = fName;
        this.lName = lName;
        this.pass = pass;
        this.email = email;
        this.phone = phone;
        this.loans = loans;
    }

    public int getMaxLimit() {
        return maxLimit;
    }

    public Wallet getWallet() {
        return wallet;
    }

    public String getId() {
        return id;
    }

    public String getfName() {
        return fName;
    }

    public String getlName() {
        return lName;
    }

    public String getPass() {
        return pass;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public HashMap<String, LocalDate> getLoans() {
        return loans;
    }
}