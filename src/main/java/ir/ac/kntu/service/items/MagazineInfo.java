package ir.ac.kntu.service.items;

import ir.ac.kntu.model.items.Category;
import ir.ac.kntu.model.items.PublicationFrequency;

public class MagazineInfo {
    private String id, title, author, issn;
    private int copies, year, pages;
    private Category category;
    private PublicationFrequency frequency;

    public MagazineInfo(String id, int copies, String title, int year, Category category,
                        int pages, String author, String issn, PublicationFrequency frequency) {
        this.id = id;
        this.copies = copies;
        this.title = title;
        this.year = year;
        this.category = category;
        this.pages = pages;
        this.author = author;
        this.issn = issn;
        this.frequency = frequency;
    }

    public String getId() {
        return id;
    }

    public int getCopies() {
        return copies;
    }

    public String getTitle() {
        return title;
    }

    public int getYear() {
        return year;
    }

    public Category getCategory() {
        return category;
    }

    public int getPages() {
        return pages;
    }

    public String getAuthor() {
        return author;
    }

    public String getIssn() {
        return issn;
    }

    public PublicationFrequency getFrequency() {
        return frequency;
    }
}