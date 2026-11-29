package ir.ac.kntu.service.items;

import ir.ac.kntu.model.items.Category;
import ir.ac.kntu.model.items.digitalresource.EbookFormat;

public class EbookInfo {
    private String id, title, url;
    private int year, pages;
    private double size;
    private Category category;
    private EbookFormat format;

    public EbookInfo(String id, String title, int year, Category category, double size,
                     String url, int pages, EbookFormat format) {
        this.id = id;
        this.title = title;
        this.year = year;
        this.category = category;
        this.size = size;
        this.url = url;
        this.pages = pages;
        this.format = format;
    }

    public String getId() {
        return id;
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

    public double getSize() {
        return size;
    }

    public String getUrl() {
        return url;
    }

    public int getPages() {
        return pages;
    }

    public EbookFormat getFormat() {
        return format;
    }
}
