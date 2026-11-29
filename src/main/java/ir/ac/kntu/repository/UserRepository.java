package ir.ac.kntu.repository;

import ir.ac.kntu.exception.DataNotFoundException;
import ir.ac.kntu.model.users.User;
import ir.ac.kntu.model.users.regular.RegularUser;
import ir.ac.kntu.model.users.seller.Seller;
import ir.ac.kntu.model.users.staff.Manager;
import ir.ac.kntu.model.users.staff.Supporter;

import java.util.*;

public class UserRepository {


    private static final String HELLO="HELLO";
    private final BaseRepository<Supporter> supporters = new BaseRepository<>(HELLO);
    private final BaseRepository<RegularUser> regularUsers = new BaseRepository<>(HELLO);
    private final BaseRepository<Seller> sellers = new BaseRepository<>(HELLO);
    private final BaseRepository<Manager> managers = new BaseRepository<>(HELLO);
    private Set<User> blacklistedUsers = new HashSet<>();

    private static final UserRepository INSTANCE = new UserRepository();

    private UserRepository() {
    }

    public static UserRepository getInstance() {
        return INSTANCE;
    }

    public boolean isIdBlacklisted(String id) {
        for (User u : getAllUsers()) {
            if (u.getId().equals(id)){
                return true;
            }
        }
        for (User u : blacklistedUsers) {
            if (u.getId().equals(id)){
                return true;
            }
        }
        return false;
    }

    public void addToBlacklist(User user) {
        blacklistedUsers.add(user);
    }

    public void removeFromBlacklist(User user) {
        blacklistedUsers.remove(user);
    }

    public Set<User> getBlacklistedUsers() {
        return blacklistedUsers;
    }

    public ArrayList<User> getAllUsers() {
        ArrayList<User> allUsers = new ArrayList<>();
        allUsers.addAll(regularUsers.getAll());
        allUsers.addAll(sellers.getAll());
        allUsers.addAll(supporters.getAll());
        allUsers.addAll(managers.getAll());
        return allUsers;
    }

    public void addSupporter(Supporter supporter) {
        supporters.add(supporter);
    }

    public void addRegularUser(RegularUser regularUser) {
        regularUsers.add(regularUser);
    }

    public void addSeller(Seller seller) {
        sellers.add(seller);
    }

    public void addManager(Manager manager) {
        managers.add(manager);
    }

    public void replaceRegularUser(
            RegularUser currentUser, RegularUser newUser
    ) {
        regularUsers.replace(currentUser, newUser);
        boolean wasBlacklisted = blacklistedUsers.remove(currentUser);
        if (wasBlacklisted || !newUser.isActive()) {
            blacklistedUsers.add(newUser);
        }
    }

    public ArrayList<Supporter> getSupporters() {
        return supporters.getAll();
    }

    public ArrayList<RegularUser> getRegularUsers() {
        return regularUsers.getAll();
    }

    public ArrayList<Seller> getSellers() {
        return sellers.getAll();
    }

    public ArrayList<Manager> getManagers() {
        return managers.getAll();
    }

    public ArrayList<Supporter> getValidSupporters() {
        return supporters.getValid();
    }

    public ArrayList<RegularUser> getValidRegularUsers() {
        return regularUsers.getValid();
    }

    public ArrayList<Seller> getValidSellers() {
        return sellers.getValid();
    }

    public ArrayList<Manager> getValidManagers() {
        return managers.getValid();
    }

    public void removeSupporter(Supporter supporter) throws DataNotFoundException {

        supporter.setActive(false);

        if (!blacklistedUsers.contains(supporter)) {
            blacklistedUsers.add(supporter);
        }
        //supporters.remove(supporter);
    }

    public void removeRegularUser(RegularUser regularUser) throws DataNotFoundException {
        regularUser.setActive(false);

        if (!blacklistedUsers.contains(regularUser)) {
            blacklistedUsers.add(regularUser);
        }
        //regularUsers.remove(regularUser);
    }

    public void removeManager(Manager manager) throws DataNotFoundException {
        manager.setActive(false);

        if (!blacklistedUsers.contains(manager)) {
            blacklistedUsers.add(manager);
        }
        //managers.remove(manager);
    }

    public void removeSeller(Seller seller) throws DataNotFoundException {
        seller.setActive(false);

        if (!blacklistedUsers.contains(seller)) {
            blacklistedUsers.add(seller);
        }

        //sellers.remove(seller);
    }

    public void removeUser(User user) {
        if (user instanceof RegularUser regular) {
            removeRegularUser(regular);
        } else if (user instanceof Supporter supporter) {
            removeSupporter(supporter);
        } else if (user instanceof Seller seller) {
            removeSeller(seller);
        } else {
            throw new DataNotFoundException("User type not supported for removal.");
        }
    }
}
