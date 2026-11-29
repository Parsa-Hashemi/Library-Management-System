package ir.ac.kntu.service.items;

import ir.ac.kntu.model.items.Category;
import ir.ac.kntu.model.items.digitalresource.AudioBookFormat;

public class AudioBookInfo {
    private String id, title, url, narrator;
    private int year, duration;
    private double size;
    private Category category;
    private AudioBookFormat format;

    public AudioBookInfo(String id, String title, int year, Category category, double size,
                         String url, int duration, String narrator, AudioBookFormat format) {
        this.id = id;
        this.title = title;
        this.year = year;
        this.category = category;
        this.size = size;
        this.url = url;
        this.duration = duration;
        this.narrator = narrator;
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

    public int getDuration() {
        return duration;
    }

    public String getNarrator() {
        return narrator;
    }

    public AudioBookFormat getFormat() {
        return format;
    }
}