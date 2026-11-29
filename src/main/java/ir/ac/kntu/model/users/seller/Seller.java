package ir.ac.kntu.model.users.seller;

import ir.ac.kntu.api.Storable;
import ir.ac.kntu.model.finance.Wallet;
import ir.ac.kntu.model.items.Book;
import ir.ac.kntu.model.items.Magazine;
import ir.ac.kntu.model.items.digitalresource.AudioBook;
import ir.ac.kntu.model.items.digitalresource.Ebook;
import ir.ac.kntu.model.users.User;
import ir.ac.kntu.service.items.ItemService;
import ir.ac.kntu.service.system.ReportService;

import java.util.ArrayList;

public class Seller extends User implements Storable {
    private String companyName;
    private Wallet wallet;
    private ArrayList<String> myItemIds;

    public Seller(String id, String password, String companyName) {
        super(id, companyName, companyName, password);
        this.companyName = companyName;
        this.wallet = new Wallet();
        this.myItemIds = new ArrayList<>();
    }

    @Override
    public String toFileString() {
        String itemsStr = myItemIds.isEmpty() ? "NONE" : String.join(":", myItemIds);
        String walletStr = wallet.toFileString();
        return getUserRole() + "|" + getId() + "|" + getPassword() + "|" +
                companyName + "|" + wallet.getBalance() + "|" +
                itemsStr + "|" + walletStr + "|" + isActive();
    }

    @Override
    public void fromFileString(String data) {
        String[] input = data.split("\\|");
        this.wallet.setBalance(Double.parseDouble(input[4]));
        this.myItemIds = new ArrayList<>();
        if (!"NONE".equals(input[5])) {
            String[] items = input[5].split(":");
            for (String itemId : items) {
                this.myItemIds.add(itemId);
            }
        }
        this.wallet.loadTransactions(input[6]);
        this.setActive(Boolean.parseBoolean(input[7]));
    }


    public String getCompanyName() {
        return companyName;
    }

    public Wallet getWallet() {
        return wallet;
    }

    public void addIncome(double amount) {
        this.wallet.deposit(amount);
    }

    public ArrayList<String> getMyItemIds() {
        return new ArrayList<>(myItemIds);
    }

    public void addItemId(String itemId) {
        if(ItemService.findItemById(itemId)instanceof Book){
            wallet.deposit(400_000);
        }
        if(ItemService.findItemById(itemId)instanceof Magazine){
            wallet.deposit(300_000);
        }
        if(ItemService.findItemById(itemId)instanceof Ebook){
            wallet.deposit(100_000);
        }
        if(ItemService.findItemById(itemId)instanceof AudioBook){
            wallet.deposit(200_000);
        }
        this.myItemIds.add(itemId);
    }

    @Override
    public String getUserRole(){
        return "Seller";
    }

    public void requestForReport(){
        ReportService.generateSellerReport(this);
    }

    public String getProfileDetails() {
        return String.format(
                "\n--- Personal & Company Profile ---\n" +
                        "Company Name: %s\n" +
                        "Username:     %s\n" +
                        "Total Items:  %d\n" +
                        "---------------------------------",
                this.companyName, getId(), this.myItemIds.size()
        );
    }

    public double getWalletBalance() {
        return this.wallet.getBalance();
    }


}
