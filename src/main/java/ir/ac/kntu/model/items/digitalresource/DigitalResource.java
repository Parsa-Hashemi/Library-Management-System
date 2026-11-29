package ir.ac.kntu.model.items.digitalresource;

import ir.ac.kntu.model.items.Category;
import ir.ac.kntu.model.items.Item;
import ir.ac.kntu.model.users.seller.Seller;

public abstract class DigitalResource extends Item {
    private double sizeInMB;
    private String downloadUrl;

    public DigitalResource(String id, int copiesAvailable, String title, int publicationYear, Category category, double sizeInMB, String downloadUrl, Seller seller) {
        super(id, copiesAvailable, title, publicationYear, category,seller,copiesAvailable);
        this.sizeInMB = sizeInMB;
        this.downloadUrl = downloadUrl;
    }

    @Override
    public boolean reduceCopiesAvailable(int count) {
        return true;
    }

    public double getSizeInMB() {
        return sizeInMB;
    }

    public void setSizeInMB(double size){
        this.sizeInMB=size;
    }

    public void setDown(String down){
        this.downloadUrl=down;
    }

    public String getDownloadUrl() {
        return downloadUrl;
    }

    @Override
    public boolean isAvailable() {
        return isActive();
    }
}
