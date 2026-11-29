package ir.ac.kntu.model.items.digitalresource;

import ir.ac.kntu.api.Storable;
import ir.ac.kntu.model.items.Category;
import ir.ac.kntu.model.users.seller.Seller;
import ir.ac.kntu.service.search.SearchCriteria;
import ir.ac.kntu.service.system.UserService;

public class AudioBook extends DigitalResource implements Storable {
    private int durationInMinutes;
    private String narrator;
    private AudioBookFormat audioBookFormat;

    public AudioBook(String id, int copiesAvailable, String title, int publicationYear, Category category, double sizeInMB, String downloadUrl, int durationInMinutes, String narrator, AudioBookFormat audioBookFormat, Seller seller) {
        super(id, copiesAvailable, title, publicationYear, category, sizeInMB, downloadUrl,seller);
        this.durationInMinutes = durationInMinutes;
        this.narrator = narrator;
        this.audioBookFormat = audioBookFormat;
    }

    @Override
    public String toFileString() {
        return "AUDIOBOOK|" + getBaseFileString() + "|" + getSizeInMB()
                + "|" + getDownloadUrl() + "|" + durationInMinutes
                + "|" + narrator + "|" + audioBookFormat.name()
                + "|" + isActive();
    }

    @Override
    public void fromFileString(String data) {
        String[] input = data.split("\\|");
        parseBaseFields(input);
        this.setSeller(UserService.findSellerByIdRepository(input[7]));
        if (this.getSeller() != null) {
            this.getSeller().setActive(Boolean.parseBoolean(input[11]));
        }
        setSizeInMB(Double.parseDouble(input[12]));
        setDown(input[13]);
        this.durationInMinutes = Integer.parseInt(input[14]);
        this.narrator = input[15];
        this.audioBookFormat = AudioBookFormat.valueOf(input[16]);
        if (input.length > 17) {
            setActive(Boolean.parseBoolean(input[17]));
        }
    }

    public int getDurationInMinutes() {
        return durationInMinutes;
    }

    public AudioBookFormat getAudioBookFormat() {
        return audioBookFormat;
    }

    public String getNarrator() {
        return narrator;
    }

    @Override
    public String getItemType() {
        return "AUDIOBOOK";
    }



    @Override
    public boolean matches(SearchCriteria criteria) {
        boolean baseMatch = (criteria.getCategory() == null || this.getCategory().name().toLowerCase().contains(criteria.getCategory()))
                && (criteria.getMinYear() == -1 || this.getPublicationYear() >= criteria.getMinYear())
                && (criteria.getMaxYear() == -1 || this.getPublicationYear() <= criteria.getMaxYear());

        boolean durationMatch = (criteria.getMinPageOrDuration() == -1 || this.getDurationInMinutes() >= criteria.getMinPageOrDuration())
                && (criteria.getMaxPageOrDuration() == -1 || this.getDurationInMinutes() <= criteria.getMaxPageOrDuration());

        boolean formatMatch = (criteria.getFormat() == null || this.getAudioBookFormat().toString().toLowerCase().contains(criteria.getFormat()));

        boolean narratorMatch = (criteria.getNarrator() == null || this.getNarrator().toLowerCase().contains(criteria.getNarrator()));

        return baseMatch && durationMatch && formatMatch && narratorMatch;
    }

    @Override
    public String toString() {
        return "[AudioBook] " + getTitle() +
                " | Format: " + getAudioBookFormat() +
                " | Narrator: " + getNarrator() +
                " | Duration: " + getDurationInMinutes() + " mins" +
                " | Size: " + getSizeInMB() + " MB" +
                " | Category: " + getCategory() +
                " | Year: " + getPublicationYear() +
                " (ID: " + getId() + ")";
    }
}
