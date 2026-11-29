package ir.ac.kntu.model.items.digitalresource;

import ir.ac.kntu.api.Storable;
import ir.ac.kntu.model.items.Category;
import ir.ac.kntu.model.users.seller.Seller;
import ir.ac.kntu.service.search.SearchCriteria;
import ir.ac.kntu.service.system.UserService;

public class Ebook extends DigitalResource implements Storable {
    private int countPage;
    private EbookFormat ebookFormat;

    public Ebook(String id, int copiesAvailable, String title, int publicationYear, Category category, double sizeInMB, String downloadUrl, int countPage, EbookFormat ebookFormat, Seller seller) {
        super(id, copiesAvailable, title, publicationYear, category, sizeInMB, downloadUrl,seller);
        this.countPage = countPage;
        this.ebookFormat=ebookFormat;
    }

    @Override
    public String toFileString() {
        return "EBOOK|" + getBaseFileString() + "|" + getSizeInMB()
                + "|" + getDownloadUrl() + "|" + countPage
                + "|" + ebookFormat.name() + "|" + isActive();
    }

    @Override
    public void fromFileString(String data) {
        String[] input = data.split("\\|");
        parseBaseFields(input);
        this.setSeller(UserService.findSellerByIdRepository(input[7]));
        if (this.getSeller() != null) {
            this.getSeller().setActive(Boolean.parseBoolean(input[11]));
        }
        this.setSizeInMB( Double.parseDouble(input[12]));
        this.setDown(input[13]);
        this.countPage = Integer.parseInt(input[14]);
        this.ebookFormat = EbookFormat.valueOf(input[15]);
        if (input.length > 16) {
            setActive(Boolean.parseBoolean(input[16]));
        }
    }

    public int getCountPage() {
        return countPage;
    }

    public EbookFormat getEbookFormat() {
        return ebookFormat;
    }

    @Override
    public String getItemType() {
        return "EBOOK";
    }

    @Override
    public boolean matches(SearchCriteria criteria) {
        boolean baseMatch = (criteria.getCategory() == null || this.getCategory().name().toLowerCase().contains(criteria.getCategory()))
                && (criteria.getMinYear() == -1 || this.getPublicationYear() >= criteria.getMinYear())
                && (criteria.getMaxYear() == -1 || this.getPublicationYear() <= criteria.getMaxYear());

        boolean pageMatch = (criteria.getMinPageOrDuration() == -1 || this.getCountPage() >= criteria.getMinPageOrDuration())
                && (criteria.getMaxPageOrDuration() == -1 || this.getCountPage() <= criteria.getMaxPageOrDuration());

        boolean formatMatch = (criteria.getFormat() == null || this.getEbookFormat().toString().toLowerCase().contains(criteria.getFormat()));
        return baseMatch && pageMatch && formatMatch;
    }

    @Override
    public String toString() {
        return "[E-Book] " + getTitle() +
                " | Format: " + getEbookFormat() +
                " | Pages: " + getCountPage() +
                " | Size: " + getSizeInMB() + " MB" +
                " | Category: " + getCategory() +
                " | Year: " + getPublicationYear() +
                " (ID: " + getId() + ")";
    }
}
