package ir.ac.kntu.service.items;

import ir.ac.kntu.model.items.Category;

public class BookInfo {
    private String id, title, author, isbn;
    private int copies, year, pages;
    private Category category;

    public BookInfo(String id, int copies, String title, int year, Category category, int pages, String author, String isbn) {
        this.id = id;
        this.copies = copies;
        this.title = title;
        this.year = year;
        this.category = category;
        this.pages = pages;
        this.author = author;
        this.isbn = isbn;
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

    public String getIsbn() {
        return isbn;
    }
}
