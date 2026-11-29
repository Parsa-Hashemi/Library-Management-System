package ir.ac.kntu.service.search;

public class SearchCriteria {
    private int typeChoice;
    private String keyword;
    private String category, author, frequency, format, narrator;
    private int minYear, maxYear, minPageOrDuration, maxPageOrDuration;

    public SearchCriteria(int typeChoice, String category, int minYear, int maxYear,
                          int minPageOrDuration, int maxPageOrDuration, String author,
                          String frequency, String format, String narrator) {
        this.typeChoice = typeChoice;
        this.keyword = "";
        this.category = category;
        this.minYear=minYear;
        this.maxYear=maxYear;
        this.minPageOrDuration=minPageOrDuration;
        this.maxPageOrDuration=maxPageOrDuration;
        this.author=author;
        this.frequency=frequency;
        this.format=format;
        this.narrator=narrator;
    }

    public int getTypeChoice() {
        return typeChoice;
    }

    public String getKeyword() {
        return keyword;
    }

    public String getCategory() {
        return category;
    }

    public String getAuthor() {
        return author;
    }

    public String getFrequency() {
        return frequency;
    }

    public String getFormat() {
        return format;
    }

    public String getNarrator() {
        return narrator;
    }

    public int getMinYear() {
        return minYear;
    }

    public int getMaxYear() {
        return maxYear;
    }

    public int getMinPageOrDuration() {
        return minPageOrDuration;
    }

    public int getMaxPageOrDuration() {
        return maxPageOrDuration;
    }

    public void setTypeChoice(int typeChoice) {
        this.typeChoice = typeChoice;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public void setFrequency(String frequency) {
        this.frequency = frequency;
    }

    public void setFormat(String format) {
        this.format = format;
    }

    public void setNarrator(String narrator) {
        this.narrator = narrator;
    }

    public void setMinYear(int minYear) {
        this.minYear = minYear;
    }

    public void setMaxYear(int maxYear) {
        this.maxYear = maxYear;
    }

    public void setMinPageOrDuration(int minPageOrDuration) {
        this.minPageOrDuration = minPageOrDuration;
    }

    public void setMaxPageOrDuration(int maxPageOrDuration) {
        this.maxPageOrDuration = maxPageOrDuration;
    }
}
