package ir.ac.kntu.api;

import ir.ac.kntu.model.users.staff.Manager;

public interface Manageable {
    String getId();

    boolean isActive();

    void setActive(boolean active);

    Manager getParent();
}
