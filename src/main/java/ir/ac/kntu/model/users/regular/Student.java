package ir.ac.kntu.model.users.regular;

import ir.ac.kntu.model.finance.Wallet;

import java.time.LocalDate;
import java.util.HashMap;

public class Student extends RegularUser {

    public Student(String firstName, String lastName, String password, String email, String phoneNumber) {
        super(firstName, lastName, password, email, phoneNumber, 10);
    }
    public Student(Wallet wallet, String id, String firstName, String lastName, String password, String email, String phoneNumber, HashMap<String, LocalDate> borrowedItemIds) {
        super(wallet,id,firstName, lastName, password, email, phoneNumber, 10,borrowedItemIds);
    }
    @Override
    public String getUserRole(){
        return "Student";
    }
}
