package ir.ac.kntu.model.users.regular;

import ir.ac.kntu.model.finance.Wallet;

import java.time.LocalDate;
import java.util.HashMap;

public class Guest extends RegularUser{
    public Guest(String firstName, String lastName, String password, String email, String phoneNumber) {
        super(firstName, lastName, password, email, phoneNumber, 2);
    }
    public Guest(Wallet wallet, String id, String firstName, String lastName, String password, String email, String phoneNumber, HashMap<String, LocalDate> borrowedItemIds) {
        super(wallet,id,firstName, lastName, password, email, phoneNumber, 2,borrowedItemIds);
    }
    @Override
    public String getUserRole(){
        return "Guest";
    }
}
