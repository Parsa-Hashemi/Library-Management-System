package ir.ac.kntu.api;

public interface SoftDeletable {
    boolean isActive();

    void setActive(boolean active);
}
