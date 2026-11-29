package ir.ac.kntu.api;

public interface Authenticatable {
    String getUsername();

    String getPassword();

    void setPassword(String newPassword);

}
