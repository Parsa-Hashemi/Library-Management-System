package ir.ac.kntu.model.items;

import ir.ac.kntu.api.Storable;
import ir.ac.kntu.model.users.seller.Seller;
import ir.ac.kntu.service.search.SearchCriteria;
import ir.ac.kntu.service.system.UserService;

public class Book extends Item implements Storable {
    private int countPage;
    private String author;
    private String isbn;

    public Book(String id, int copiesAvailable, String title, int publicationYear, Category category, int countPage, String author, String isbn,Seller seller,int totalCopies) {
        super(id, copiesAvailable, title, publicationYear, category,seller,totalCopies);
        this.countPage = countPage;
        this.author = author;
        this.isbn = isbn;
    }

    @Override
    public String toFileString() {
        return "BOOK|" + getBaseFileString() + "|" + countPage
                + "|" + author + "|" + isbn + "|" + isActive();
    }

    @Override
    public void fromFileString(String data) {
        String[] input = data.split("\\|");
        parseBaseFields(input);
        this.setSeller(UserService.findSellerByIdRepository(input[7]));
        if (this.getSeller() != null) {
            this.getSeller().setActive(Boolean.parseBoolean(input[11]));
        }
        this.countPage = Integer.parseInt(input[12]);
        this.author = input[13];
        this.isbn = input[14];
        if (input.length > 15) {
            setActive(Boolean.parseBoolean(input[15]));
        }

    }

    public int getCountPage() {
        return countPage;
    }

    public String getAuthor() {
        return author;
    }

    public String getISBN() {
        return isbn;
    }

    @Override
    public String getItemType() {
        return "BOOK";
    }

    @Override
    public boolean matches(SearchCriteria criteria) {
        boolean baseMatch = (criteria.getCategory() == null || this.getCategory().name().toLowerCase().contains(criteria.getCategory()))
                && (criteria.getMinYear() == -1 || this.getPublicationYear() >= criteria.getMinYear())
                && (criteria.getMaxYear() == -1 || this.getPublicationYear() <= criteria.getMaxYear());

        boolean pageMatch = (criteria.getMinPageOrDuration() == -1 || this.getCountPage() >= criteria.getMinPageOrDuration())
                && (criteria.getMaxPageOrDuration() == -1 || this.getCountPage() <= criteria.getMaxPageOrDuration());

        boolean authorMatch = (criteria.getAuthor() == null || this.getAuthor().toLowerCase().contains(criteria.getAuthor()));

        return baseMatch && pageMatch && authorMatch;
    }

    @Override
    public String toString() {
        return "[Book] " + getTitle() +
                " | Author: " + getAuthor() +
                " | Pages: " + getCountPage() +
                " | Category: " + getCategory() +
                " | Year: " + getPublicationYear() +
                " (ID: " + getId() + ")";
    }
}
