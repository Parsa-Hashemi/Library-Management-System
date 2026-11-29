package ir.ac.kntu.model.items;

import ir.ac.kntu.api.Storable;
import ir.ac.kntu.model.users.seller.Seller;
import ir.ac.kntu.service.search.SearchCriteria;
import ir.ac.kntu.service.system.UserService;

public class Magazine extends Item implements Storable {
    private int countPage;
    private String author;
    private PublicationFrequency publicationFrequency;
    private String issn;

    public Magazine(String id, int copiesAvailable, String title, int publicationYear, Category category, int countPage, String author, String issn, PublicationFrequency publicationFrequency, Seller seller,int totalCopies) {
        super(id, copiesAvailable, title, publicationYear, category,seller,totalCopies);
        this.countPage = countPage;
        this.author = author;
        this.issn = issn;
        this.publicationFrequency=publicationFrequency;
    }

    @Override
    public String toFileString() {
        return "MAGAZINE|" + getBaseFileString() + "|" + countPage
                + "|" + author + "|" + issn + "|"
                + publicationFrequency + "|" + isActive();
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
        this.issn = input[14];
        this.publicationFrequency = PublicationFrequency.valueOf(input[15]);
        if (input.length > 16) {
            setActive(Boolean.parseBoolean(input[16]));
        }
    }

    public int getCountPage() {
        return countPage;
    }

    public String getAuthor() {
        return author;
    }

    public PublicationFrequency getPublicationFrequency() {
        return publicationFrequency;
    }

    public String getISSN() {
        return issn;
    }

    @Override
    public String getItemType() {
        return "MAGAZINE";
    }

    @Override
    public boolean matches(SearchCriteria criteria) {
        boolean baseMatch = (criteria.getCategory() == null || this.getCategory().name().toLowerCase().contains(criteria.getCategory()))
                && (criteria.getMinYear() == -1 || this.getPublicationYear() >= criteria.getMinYear())
                && (criteria.getMaxYear() == -1 || this.getPublicationYear() <= criteria.getMaxYear());

        boolean pageMatch = (criteria.getMinPageOrDuration() == -1 || this.getCountPage() >= criteria.getMinPageOrDuration())
                && (criteria.getMaxPageOrDuration() == -1 || this.getCountPage() <= criteria.getMaxPageOrDuration());

        boolean authorMatch = (criteria.getAuthor() == null || this.getAuthor().toLowerCase().contains(criteria.getAuthor()));

        boolean frequencyMatch = (criteria.getFrequency() == null || this.getPublicationFrequency().toString().toLowerCase().contains(criteria.getFrequency()));

        return baseMatch && pageMatch && authorMatch && frequencyMatch;
    }

    @Override
    public String toString() {
        return "[Magazine] " + getTitle() + " | Author: " + getAuthor() +
                " | Pages: " + getCountPage() + " | Frequency: " + getPublicationFrequency() +
                " | Category: " + getCategory() + " | Year: " + getPublicationYear() +
                " (ID: " + getId() + ")";
    }
}
