package ir.ac.kntu.model.items;

import ir.ac.kntu.api.Storable;
import ir.ac.kntu.api.SoftDeletable;
import ir.ac.kntu.model.users.seller.Seller;
import ir.ac.kntu.service.search.SearchCriteria;

public abstract class Item implements Storable, SoftDeletable {
    private String id;
    private int copiesAvailable=0;
    private String title;
    private int publicationYear;
    private Category category;
    private Seller seller;
    private int totalBorrows;
    private int totalCopies;
    private boolean active = true;

    public Item(String id, int copiesAvailable, String title, int publicationYear,Category category,Seller seller,int totalCopies) {
        this.id = id;
        this.copiesAvailable = copiesAvailable;
        this.title = title;
        this.publicationYear = publicationYear;
        this.category=category;
        this.seller=seller;
        this.totalBorrows=0;
        this.totalCopies=totalCopies;
    }

    public abstract String getItemType();

    protected String getBaseFileString() {
        return getId() + "|" + getCopiesAvailable() + "|" + getTitle() + "|" +
                getPublicationYear() + "|" + getCategory().name() + "|" +
                seller.getCompanyName() + "|" + seller.getId() + "|" +
                seller.getPassword() + "|" + getTotalBorrows() + "|" +
                getTotalCopies() + "|" + seller.isActive();
    }

    protected void parseBaseFields(String[] input) {
        this.id = input[1];
        this.copiesAvailable = Integer.parseInt(input[2]);
        this.title = input[3];
        this.publicationYear = Integer.parseInt(input[4]);
        this.category = Category.valueOf(input[5]);
        this.totalBorrows = Integer.parseInt(input[9]);
        this.totalCopies = Integer.parseInt(input[10]);
    }

    public boolean addCopiesAvailable(int count) {
        if(count>=0) {
            this.copiesAvailable = copiesAvailable + count;
            return true;
        }else {
            return false;
        }
    }

    public void setSeller(Seller seller) {
        this.seller = seller;
    }


    public void addTotalBorrows(int count){
        totalBorrows+=count;
    }

    public int getTotalBorrows() {
        return totalBorrows;
    }

    public Seller getSeller() {
        return seller;
    }

    public boolean reduceCopiesAvailable(int count) {
        if(count>=0) {
            this.copiesAvailable = copiesAvailable - count;
            return true;
        }else {
            return false;
        }
    }

    public String getId() {
        return id;
    }

    public Category getCategory() {
        return category;
    }

    public int getCopiesAvailable() {
        return copiesAvailable;
    }

    public void increaseCopies(int count) {
        if (count > 0) {
            copiesAvailable += count;
            totalCopies += count;
        }
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getPublicationYear() {
        return publicationYear;
    }

    public void setPublicationYear(int publicationYear) {
        this.publicationYear = publicationYear;
    }

    public int getTotalCopies() {
        return totalCopies;
    }

    public boolean isAvailable() {
        return active && this.copiesAvailable > 0;
    }

    @Override
    public boolean isActive() {
        return active;
    }

    @Override
    public void setActive(boolean active) {
        this.active = active;
    }

    public abstract boolean matches(SearchCriteria criteria);

    public boolean containsKeyword(String keyword) {
        if (keyword == null || keyword.isEmpty()) {
            return true;
        }
        return this.getTitle().toLowerCase().contains(keyword.toLowerCase());
    }

}
