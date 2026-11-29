package ir.ac.kntu.model.users.staff;

import ir.ac.kntu.api.Storable;
import ir.ac.kntu.model.items.Book;
import ir.ac.kntu.model.items.Magazine;
import ir.ac.kntu.model.items.digitalresource.AudioBook;
import ir.ac.kntu.model.items.digitalresource.Ebook;
import ir.ac.kntu.model.message.Department;
import ir.ac.kntu.model.message.Message;
import ir.ac.kntu.model.users.User;
import ir.ac.kntu.model.users.regular.RegularUser;
import ir.ac.kntu.model.users.seller.Seller;
import ir.ac.kntu.repository.ItemRepository;
import ir.ac.kntu.repository.UserRepository;
import ir.ac.kntu.service.items.AudioBookInfo;
import ir.ac.kntu.service.items.BookInfo;
import ir.ac.kntu.service.items.EbookInfo;
import ir.ac.kntu.service.items.MagazineInfo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class Supporter extends User implements Storable {
    private Set<Department> managedDepartments;

    public Supporter(String id, String firstName, String lastName, String password) {
        super(id, firstName, lastName, password);
        this.managedDepartments = new HashSet<>();
    }

    @Override
    public String toFileString() {
        StringBuilder depts = new StringBuilder();
        int count = 0;
        for (Department dept : managedDepartments) {
            depts.append(dept.name());
            if (count < managedDepartments.size() - 1) {
                depts.append("|");
            }
            count++;
        }
        return getId() + "|" + getFirstName() + "|" + getLastName() + "|" +
                getPassword() + "|" + isActive() + "|" + depts.toString();
    }

    @Override
    public void fromFileString(String data) {
        String[] parts = data.split("\\|");
        this.setFirstName(parts[1]);
        this.setLastName(parts[2]);
        this.setPassword(parts[3]);
        this.setActive(Boolean.parseBoolean(parts[4]));
        this.managedDepartments = new HashSet<>();
        for (int i = 5; i < parts.length; i++) {
            if (!parts[i].isEmpty()) {
                this.managedDepartments.add(Department.valueOf(parts[i]));
            }
        }
    }

    public void setManagedDepartments(Set<Department> departments) {
        this.managedDepartments = departments;
    }

    public boolean canManage(Department dept) {
        return managedDepartments.contains(dept);
    }

    public Set<Department> getManagedDepartments() {
        return new HashSet<>(managedDepartments);
    }

    public ArrayList<String> viewRecentLoansHistory() {
        ArrayList<String> itemIds = new ArrayList<>();
        ArrayList<String> userIds = new ArrayList<>();
        ArrayList<LocalDate> dueDates = new ArrayList<>();

        extractLoansData(itemIds, userIds, dueDates);

        if (dueDates.isEmpty()) {
            return new ArrayList<>();
        }

        int numberDueDates = dueDates.size();
        for (int i = 0; i < numberDueDates; i++) {
            for (int j = i; j < numberDueDates; j++) {
                if (dueDates.get(i).isBefore(dueDates.get(j))) {
                    swapElements(dueDates, i, j);
                    swapStrings(itemIds, i, j);
                    swapStrings(userIds, i, j);
                }
            }
        }

        ArrayList<String> formattedLoans = new ArrayList<>();
        int limit = Math.min(10, dueDates.size());
        for (int i = 0; i < limit; i++) {
            formattedLoans.add(itemIds.get(i) + "," + userIds.get(i) + "," + dueDates.get(i));
        }
        return formattedLoans;
    }

    private void extractLoansData(ArrayList<String> itemIds, ArrayList<String> userIds, ArrayList<LocalDate> dueDates) {
        ArrayList<RegularUser> users = UserRepository.getInstance().getRegularUsers();
        for (RegularUser user : users) {
            if (user.getBorrowedItems() != null) {
                for (Map.Entry<String, LocalDate> entry : user.getBorrowedItems().entrySet()) {
                    itemIds.add(entry.getKey());
                    userIds.add(user.getId());
                    dueDates.add(entry.getValue());
                }
            }
        }
    }

    private void swapElements(ArrayList<LocalDate> list, int indexI, int indexJ) {
        LocalDate temp = list.get(indexJ);
        list.set(indexJ, list.get(indexI));
        list.set(indexI, temp);
    }

    private void swapStrings(ArrayList<String> list, int indexI, int indexJ) {
        String temp = list.get(indexJ);
        list.set(indexJ, list.get(indexI));
        list.set(indexI, temp);
    }

    public void addBook(BookInfo bookInfo, Seller seller, int money) {
        Book book = new Book(bookInfo.getId(), bookInfo.getCopies(), bookInfo.getTitle(), bookInfo.getYear(), bookInfo.getCategory(), bookInfo.getPages(), bookInfo.getAuthor(), bookInfo.getIsbn(), seller, bookInfo.getCopies());
        seller.addIncome(money);
        ItemRepository.getInstance().addItem(book);
    }

    public void addMagazine(MagazineInfo magazineInfo, Seller seller, int money) {
        Magazine magazine = new Magazine(magazineInfo.getId(), magazineInfo.getCopies(), magazineInfo.getTitle(), magazineInfo.getYear(), magazineInfo.getCategory(), magazineInfo.getPages(), magazineInfo.getAuthor(), magazineInfo.getIssn(), magazineInfo.getFrequency(),seller, magazineInfo.getCopies());
        seller.addIncome(money);
        ItemRepository.getInstance().addItem(magazine);
    }

    public void addEbook(EbookInfo ebookInfo, Seller seller, int money) {
        Ebook ebook = new Ebook(ebookInfo.getId(), 1, ebookInfo.getTitle(), ebookInfo.getYear(), ebookInfo.getCategory(), ebookInfo.getSize(), ebookInfo.getUrl(), ebookInfo.getPages(), ebookInfo.getFormat(),seller);
        seller.addIncome(money);
        ItemRepository.getInstance().addItem(ebook);
    }

    public void addAudioBook(AudioBookInfo audioBookInfo, Seller seller, int money) {
        AudioBook audioBook = new AudioBook(audioBookInfo.getId(), 1, audioBookInfo.getTitle(), audioBookInfo.getYear(),audioBookInfo.getCategory(), audioBookInfo.getSize(), audioBookInfo.getUrl(), audioBookInfo.getDuration(), audioBookInfo.getNarrator(), audioBookInfo.getFormat(),seller);
        seller.addIncome(money);
        ItemRepository.getInstance().addItem(audioBook);
    }

    public static Supporter createFromRepository(String id, String firstName, String lastName, String password) {
        return new Supporter(id, firstName, lastName, password);
    }

    public boolean replyToMessage(Message message, String content) {
        if (message == null) {
            return false;
        }

        if (content == null || content.trim().isEmpty()) {
            System.out.println("[ERROR] Reply content cannot be empty.");
            return false;
        }

        message.answer(content.trim());

        //System.out.println("\n[SUCCESS] Your reply has been successfully linked to this message.");
        return true;
    }

    @Override
    public String getUserRole(){
        return "Supporter";
    }

}
