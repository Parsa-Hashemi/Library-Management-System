package ir.ac.kntu.model.users;


import ir.ac.kntu.api.Authenticatable;
import ir.ac.kntu.api.SoftDeletable;
import ir.ac.kntu.ui.utils.Validator;

public abstract class User implements SoftDeletable, Authenticatable {
    private String id;
    private boolean isActive = true;
    private String firstName;
    private String lastName;
    private String password;

    public User(String id, String firstName, String lastName, String password) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        setPassword(password);
    }

    @Override
    public String getUsername() {
        return id;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public void setPassword(String newPassword) {
        if (Validator.isValidPassword(newPassword)) {
            this.password = newPassword;
        }
    }

    public abstract String getUserRole();

    @Override
    public boolean isActive() {
        return isActive;
    }

    @Override
    public void setActive(boolean active) {
        this.isActive = active;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

}