package ir.ac.kntu.model.users.regular;

import ir.ac.kntu.exception.*;
import ir.ac.kntu.api.Storable;
import ir.ac.kntu.model.finance.Wallet;
import ir.ac.kntu.model.items.Item;
import ir.ac.kntu.model.message.Department;
import ir.ac.kntu.model.message.Message;
import ir.ac.kntu.model.users.User;
import ir.ac.kntu.repository.MessageRepository;
import ir.ac.kntu.repository.ReservationRepository;
import ir.ac.kntu.service.items.ItemService;
import ir.ac.kntu.service.loan.LoanService;
import ir.ac.kntu.service.search.AdvancedSearchService;
import ir.ac.kntu.service.search.SearchCriteria;
import ir.ac.kntu.service.search.SimpleSearchService;
import ir.ac.kntu.service.system.DayContainer;
import ir.ac.kntu.service.system.SystemSettings;
import ir.ac.kntu.service.system.UserService;
import ir.ac.kntu.ui.utils.Validator;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public abstract class RegularUser extends User implements Storable, Comparable<RegularUser> {

    private String email;
    private String phoneNumber;
    private Wallet wallet;
    private final int maxBorrowLimit;
    private Map<String, LocalDate> borrowedItemIds;
    private final PenaltyCalculator penaltyCalculator;

    public RegularUser(String firstName, String lastName, String password,
                       String email, String phoneNumber, int maxBorrowLimit) {
        super(generateMemberId(getPrefix(maxBorrowLimit)), firstName, lastName, password);
        setEmail(email);
        setPhoneNumber(phoneNumber);
        this.maxBorrowLimit = maxBorrowLimit;
        this.wallet = new Wallet();
        this.borrowedItemIds = new HashMap<>();
        penaltyCalculator = new PenaltyCalculator("HELLO");
    }

    public RegularUser(Wallet wallet, String id, String firstName, String lastName, String password,
                       String email, String phoneNumber, int maxBorrowLimit, HashMap<String, LocalDate> borrowedItemIds) {
        super(id, firstName, lastName, password);
        setEmail(email);
        setPhoneNumber(phoneNumber);
        this.maxBorrowLimit = maxBorrowLimit;
        this.wallet = wallet;
        this.borrowedItemIds = borrowedItemIds;
        penaltyCalculator = new PenaltyCalculator("HELLO");
    }

    @Override
    public int compareTo(RegularUser other) {
        return Double.compare(other.calculateTotalFine(), this.calculateTotalFine());
    }

    @Override
    public String toFileString() {
        StringBuilder loansStr = new StringBuilder();
        if (borrowedItemIds.isEmpty()) {
            loansStr.append("NONE");
        } else {
            for (Map.Entry<String, LocalDate> entry : borrowedItemIds.entrySet()) {
                loansStr.append(entry.getKey()).append(":").append(entry.getValue()).append(";");
            }
        }
        String txStr = wallet.toFileString();
        return getUserRole() + "|" + getId() + "|" + getFirstName() + "|" + getLastName() + "|" +
                getPassword() + "|" + email + "|" + phoneNumber + "|" + maxBorrowLimit + "|" +
                wallet.getBalance() + "|" + loansStr.toString() + "|" +
                txStr + "|" + isActive();
    }

    @Override
    public void fromFileString(String data) {
        String[] input = data.split("\\|");
        this.setFirstName(input[2]);
        this.setLastName(input[3]);
        this.setPassword(input[4]);
        this.email = input[5];
        this.phoneNumber = input[6];
        this.wallet.setBalance(Double.parseDouble(input[8]));
        this.borrowedItemIds = parseLoansInternal(input[9]);
        this.wallet.loadTransactions(input[10]);
        this.setActive(Boolean.parseBoolean(input[11]));
    }

    public static RegularUser createEmptyUser(String type, String id) {
        switch (type) {
            case "Student":
                return new Student(new Wallet(), id, "", "", "", "", "", new HashMap<>());
            case "Faculty":
                return new Faculty(new Wallet(), id, "", "", "", "", "", new HashMap<>());
            case "Guest":
                return new Guest(new Wallet(), id, "", "", "", "", "", new HashMap<>());
            default:
                return null;
        }
    }

    private HashMap<String, LocalDate> parseLoansInternal(String loansStr) {
        HashMap<String, LocalDate> map = new HashMap<>();
        if (loansStr == null || "NONE".equals(loansStr)) {
            return map;
        }
        String[] items = loansStr.split(";");
        for (String item : items) {
            String[] parts = item.split(":");
            if (parts.length == 2) {
                map.put(parts[0], LocalDate.parse(parts[1]));
            }
        }
        return map;
    }


    private static String getPrefix(int limit) {
        if (limit == 10) {
            return "STU";
        }
        if (limit == 15) {
            return "FAC";
        }
        return "GST";
    }

    @Override
    public void setFirstName(String newFirstName) {
        String cleanName = newFirstName.replaceAll("\\s+", " ");
        if (Validator.isValidName(cleanName)) {
            super.setFirstName(cleanName);
        }
    }

    @Override
    public void setLastName(String newLastName) {
        String cleanName = newLastName.replaceAll("\\s+", " ");
        if (Validator.isValidName(cleanName)) {
            super.setLastName(cleanName);
        }
    }

    public String getEmail() {
        return email;
    }

    public boolean setEmail(String newEmail) {
        boolean isValid = Validator.isValidEmail(newEmail);
        if (isValid) {
            this.email = newEmail;
        }
        return isValid;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public boolean setPhoneNumber(String newPhone) {
        boolean isValid = Validator.isValidPhone(newPhone);
        if (isValid) {
            this.phoneNumber = newPhone;
        }
        return isValid;
    }

    public Wallet getWallet() {
        return wallet;
    }

    public int getMaxBorrowLimit() {
        return maxBorrowLimit;
    }

    public Map<String, LocalDate> getBorrowedItems() {
        return new HashMap<>(borrowedItemIds);
    }

    public ArrayList<String> getBorrowedItemIds() {
        return new ArrayList<>(borrowedItemIds.keySet());
    }

    public void addBorrowedItemId(String id) {
        borrowedItemIds.put(
                id,
                DayContainer.getCurrentDate().plusDays(
                        SystemSettings.getInstance().getMaxLoanDays()
                )
        );
    }

    public void printBorrowedItems() {
        if (borrowedItemIds.isEmpty()) {
            throw new DataNotFoundException("You have not borrowed any items.");
        }
        int count = 1;
        System.out.println("=== Borrowed Items List ===");
        for (String itemID : borrowedItemIds.keySet()) {
            System.out.println(count + ". Item ID: " + itemID);
            count++;
        }
        System.out.println("===========================");
    }

    public int getBorrowedCount() {
        return borrowedItemIds.size();
    }

    public boolean canBorrowMore() {
        return getBorrowedCount() < maxBorrowLimit;
    }

    public void printProfileSettings() {
        System.out.println("=== Account Settings and Profile ===");
        System.out.println("Member ID: " + getId());
        System.out.println("First Name: " + getFirstName());
        System.out.println("Last Name: " + getLastName());
        System.out.println("Email: " + email);
        System.out.println("Phone Number: " + phoneNumber);
        System.out.println("Max Borrow Limit: " + maxBorrowLimit);
        System.out.println("Wallet Balance: " + wallet.getBalance() + " Tomans");
        System.out.println("==================================");
    }

    private static String generateMemberId(String prefix) {
        Random random = new Random();
        int digit = random.nextInt(100_000, 999_999);
        return prefix + "-" + digit;
    }

    // Simple Search
    public ArrayList<String> simpleSearch(String keyword) {
        return SimpleSearchService.perform(keyword);
    }

    // Advanced Search
    public ArrayList<String> advancedSearch(SearchCriteria criteria) {
        return AdvancedSearchService.performAdvancedSearch(criteria);
    }

    // Loan an item
    public void loanItem(String itemId) {
        LoanService.loanItem(this, itemId);
    }

    // Return a borrowed item
    public void returnItem(String itemId) {
        if (!borrowedItemIds.containsKey(itemId)) {
            throw new DataNotFoundException("You have not borrowed an item with this ID.");
        }
        double fine = calculateFineForItem(itemId);
        if (fine > 0) {
            throw new OutstandingFineException(fine);
        }

        if (!returnItemToLibrary(itemId)) {
            throw new DataNotFoundException("Item with ID " + itemId + " was not found in the library database.");
        }
        borrowedItemIds.remove(itemId);
    }

    //POLYMORPHISM
    private boolean returnItemToLibrary(String id) {
        Item item = ItemService.findItemById(id);
        if (item != null) {
            item.addCopiesAvailable(1);
            ReservationRepository.getInstance().refreshQueue(id);
            return true;
        }
        return false;
    }

//    private boolean tryReturnBook(ItemRepository itemRepository, String id) {
//        for (Item item : itemRepository.getAllItems()) {
//            if (item instanceof Book) {
//                Book book = (Book) item;
//                if (book.getId().equals(id)) {
//                    book.addCopiesAvailable(1);
//                    return true;
//                }
//            }
//        }
//        return false;
//    }
//
//    private boolean tryReturnMagazine(ItemRepository itemRepository, String id) {
//        for (Item item : itemRepository.getAllItems()) {
//            if (item instanceof Magazine) {
//                Magazine magazine = (Magazine) item;
//                if (magazine.getId().equals(id)) {
//                    magazine.addCopiesAvailable(1);
//                    return true;
//                }
//            }
//        }
//        return false;
//    }
//
//    private boolean tryReturnEbook(ItemRepository itemRepository, String id) {
//        for (Item item : itemRepository.getAllItems()) {
//            if (item instanceof Ebook) {
//                Ebook ebook = (Ebook) item;
//                if (ebook.getId().equals(id)) {
//                    ebook.addCopiesAvailable(1);
//                    return true;
//                }
//            }
//        }
//        return false;
//    }
//
//    private boolean tryReturnAudioBook(ItemRepository itemRepository, String id) {
//        for (Item item : itemRepository.getAllItems()) {
//            if (item instanceof AudioBook) {
//                AudioBook audioBook = (AudioBook) item;
//                if (audioBook.getId().equals(id)) {
//                    audioBook.addCopiesAvailable(1);
//                    return true;
//                }
//            }
//        }
//        return false;
//    }

    public double calculateTotalFine() {
        return penaltyCalculator.calculateTotalFine(this);
//        double sum = 0;
//        for (String itemId : getBorrowedItemIds()) {
//            sum += calculateFineForItem(itemId);
//        }
//        return sum;
    }

    public double calculateFineForItem(String itemId) {
        return penaltyCalculator.calculateFineForItem(itemId, this);
//        LocalDate dueDate = borrowedItemIds.get(itemId);
//        if (dueDate == null) {
//            return 0.0;
//        }
//
//        long totalDaysKept = java.time.temporal.ChronoUnit.DAYS.between(
//                dueDate, DayContainer.getCurrentDate());
//        if (totalDaysKept > SystemSettings.getInstance().getMaxLoanDays()) {
//            return (totalDaysKept - SystemSettings.getInstance().getMaxLoanDays()) * SystemSettings.getInstance().getLateFeePerDay();
//        }
//        return 0.0;
    }

    public void paySingleItemFine(String itemId, double fineAmount) throws InsufficientBalanceException {
        if (this.wallet.getBalance() < fineAmount) {
            throw new InsufficientBalanceException("Not enough wallet balance! Required: " + fineAmount);
        }
        this.wallet.payFine(fineAmount, itemId);
        this.borrowedItemIds.put(
                itemId,
                DayContainer.getCurrentDate().plusDays(
                        SystemSettings.getInstance().getMaxLoanDays()
                )
        );
    }

    public void renewItemExpiry(String itemId) {
        double fine = calculateFineForItem(itemId);
        if (fine > 0) {
            throw new OutstandingFineException(fine);
        }
        LocalDate currentDueDate = borrowedItemIds.get(itemId);

        if (currentDueDate == null) {
            throw new DataNotFoundException("This item is not in your borrowed list.");
        }
        LocalDate newDueDate = currentDueDate.plusDays(SystemSettings.getInstance().getMaxLoanDays());
        borrowedItemIds.put(itemId, newDueDate);
        System.out.println("The item has been renewed.");
    }

    public void sendSupportMessage(String content, Department department) {
        if (content == null || content.trim().isEmpty()) {
            throw new EmptyMessageException("Support message content cannot be empty.");
        }

        Message newMessage = new Message(this.getId(), content, department);
        UserService.addSupportMessage(newMessage);
        MessageRepository.getInstance().addMessage(newMessage);
    }

    public void changePassword(String currentPassword, String newPassword) {
        if (!getPassword().equals(currentPassword)) {
            throw new WrongPasswordException("Wrong current password!");
        }
        if (newPassword == null || !Validator.isValidPassword(newPassword)) {
            throw new WeakPasswordException("Password is weak or empty!");
        }

        setPassword(newPassword);
    }

    public void updatePhoneNumber(String newPhone) {
        if (!Validator.isValidPhone(newPhone)) {
            throw new InvalidPhoneNumberException("Phone number format is wrong or empty!");
        }

        this.phoneNumber = newPhone;
    }

    public Map<String, Double> getFinesMap() {
        return penaltyCalculator.getFinesMap(this);

//        Map<String, Double> fines = new HashMap<>();
//        for (String itemId : this.getBorrowedItemIds()) {
//            double fine = this.calculateFineForItem(itemId);
//            if (fine > 0) {
//                fines.put(itemId, fine);
//            }
//        }
//        return fines;
    }

    public Map<String, LocalDate> getBorrowedItemsMap() {
        return this.borrowedItemIds;
    }
}
