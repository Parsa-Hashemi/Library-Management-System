package ir.ac.kntu.service.system;

import ir.ac.kntu.model.message.Message;
import ir.ac.kntu.model.users.User;
import ir.ac.kntu.model.users.regular.Faculty;
import ir.ac.kntu.model.users.regular.Guest;
import ir.ac.kntu.model.users.regular.RegularUser;
import ir.ac.kntu.model.users.regular.Student;
import ir.ac.kntu.model.users.seller.Seller;
import ir.ac.kntu.model.users.staff.Manager;
import ir.ac.kntu.model.users.staff.Supporter;
import ir.ac.kntu.repository.UserRepository;
import ir.ac.kntu.service.auth.UserRegistrationData;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

public class UserService {
    //GENERICS

    private static ArrayList<Message> messages = new ArrayList<>();

    private UserService() {

    }

    public static <T extends User> T login(ArrayList<T> users, String id, String password) {
        for (T user : users) {
            if (user.getId().equals(id) && user.getPassword().equals(password)) {
                return user;
            }
        }
        return null;
    }

    public static <T extends Comparable<T>> ArrayList<T> sortList(ArrayList<T> list) {
        ArrayList<T> sortedList = new ArrayList<>(list);
        java.util.Collections.sort(sortedList);
        return sortedList;
    }

    public static <T extends User> T findById(ArrayList<T> list, String id) {
        for (T user : list) {
            if (user.getId().equals(id)) {
                return user;
            }
        }
        return null;
    }

    public static boolean existsById(String id) {
        return findById(UserRepository.getInstance().getAllUsers(), id) != null;
    }

    public static void toggleUserStatus(User user) {
        user.setActive(!user.isActive());
        if (user.isActive()) {
            UserRepository.getInstance().removeFromBlacklist(user);
        } else {
            UserRepository.getInstance().addToBlacklist(user);
        }
    }

    public static void changeRegularUserId(
            RegularUser user, String newId
    ) {
        if (roleMatchesId(user, newId)) {
            user.setId(newId);
            return;
        }

        RegularUser newUser = createUserForId(user, newId);
        newUser.setActive(user.isActive());
        UserRepository.getInstance().replaceRegularUser(user, newUser);
    }

    private static boolean roleMatchesId(RegularUser user, String id) {
        return (id.startsWith("STU-") && user instanceof Student)
                || (id.startsWith("FAC-") && user instanceof Faculty)
                || (id.startsWith("GST-") && user instanceof Guest);
    }

    private static RegularUser createUserForId(
            RegularUser user, String id
    ) {
        HashMap<String, LocalDate> loans =
                new HashMap<>(user.getBorrowedItemsMap());

        if (id.startsWith("STU-")) {
            return new Student(
                    user.getWallet(), id, user.getFirstName(),
                    user.getLastName(), user.getPassword(), user.getEmail(),
                    user.getPhoneNumber(), loans
            );
        }
        if (id.startsWith("FAC-")) {
            return new Faculty(
                    user.getWallet(), id, user.getFirstName(),
                    user.getLastName(), user.getPassword(), user.getEmail(),
                    user.getPhoneNumber(), loans
            );
        }
        return new Guest(
                user.getWallet(), id, user.getFirstName(),
                user.getLastName(), user.getPassword(), user.getEmail(),
                user.getPhoneNumber(), loans
        );
    }

    public static boolean isEmailUsedByAnotherUser(
            String email, RegularUser currentUser
    ) {
        for (RegularUser user
                : UserRepository.getInstance().getRegularUsers()) {
            boolean isAnotherUser = !user.getId().equals(currentUser.getId());
            String savedEmail = user.getEmail();
            if (isAnotherUser && savedEmail != null
                    && savedEmail.equalsIgnoreCase(email)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isPhoneUsedByAnotherUser(
            String phone, RegularUser currentUser
    ) {
        String normalizedPhone = normalizePhone(phone);
        for (RegularUser user
                : UserRepository.getInstance().getRegularUsers()) {
            boolean isAnotherUser = !user.getId().equals(currentUser.getId());
            String savedPhone = normalizePhone(user.getPhoneNumber());
            if (isAnotherUser && savedPhone.equals(normalizedPhone)) {
                return true;
            }
        }
        return false;
    }

    private static String normalizePhone(String phone) {
        if (phone == null) {
            return "";
        }
        String digits = phone.replace("+", "");
        if (digits.length() <= 10) {
            return digits;
        }
        return digits.substring(digits.length() - 10);
    }

    public static RegularUser loginRegularUserWithEmail(String email, String password) {
        for (RegularUser regularUser : UserRepository.getInstance().getValidRegularUsers()) {
            if (regularUser.getEmail().equals(email) && regularUser.getPassword().equals(password)) {
                return regularUser;
            }
        }
        return null;
    }

    public static RegularUser loginRegularUserWithPhone(String phone, String password) {
        for (RegularUser regularUser : UserRepository.getInstance().getValidRegularUsers()) {
            if (regularUser.getPhoneNumber().equals(phone) && regularUser.getPassword().equals(password)) {
                return regularUser;
            }
        }
        return null;
    }

    public static Supporter loginSupporterWithId(String id, String password) {
        return login(UserRepository.getInstance().getValidSupporters(), id, password);
    }

    public static Manager loginManager(String id, String password) {
        return login(UserRepository.getInstance().getValidManagers(), id, password);
    }

    public static Seller loginSellerWithId(String id, String password) {
        return login(UserRepository.getInstance().getValidSellers(), id, password);
    }

    public static RegularUser signUpRegularUser(UserRegistrationData userRegistrationData, int type) {
        for (RegularUser regularUser : UserRepository.getInstance().getRegularUsers()) {
            if (regularUser.getEmail().equals(userRegistrationData.getEmail()) || regularUser.getPhoneNumber().equals(userRegistrationData.getPhone())) {
                return null;
            }
        }
        if (type == 1) {
            return new Student(userRegistrationData.getfName(), userRegistrationData.getlName(), userRegistrationData.getPass(), userRegistrationData.getEmail(), userRegistrationData.getPhone());
        } else if (type == 2) {
            return new Faculty(userRegistrationData.getfName(), userRegistrationData.getlName(), userRegistrationData.getPass(), userRegistrationData.getEmail(), userRegistrationData.getPhone());
        } else {
            return new Guest(userRegistrationData.getfName(), userRegistrationData.getlName(), userRegistrationData.getPass(), userRegistrationData.getEmail(), userRegistrationData.getPhone());
        }
    }

    // Streams

    public static ArrayList<RegularUser> getUsersSortedByFine() {
        return UserRepository.getInstance().getRegularUsers().stream()
                .sorted()
                .collect(Collectors.toCollection(
                        () -> new ArrayList<>()
                ));
    }

    public static List<RegularUser> getUsersWithOutstandingFines(
            LocalDate startDate,
            LocalDate endDate,
            boolean lowestDebtFirst
    ) {
        Comparator<RegularUser> debtOrder = Comparator.comparingDouble(
                user -> user.calculateTotalFine()
        );
        if (!lowestDebtFirst) {
            debtOrder = debtOrder.reversed();
        }

        return UserRepository.getInstance().getRegularUsers().stream()
                .filter(user -> user.calculateTotalFine() > 0)
                .filter(user -> hasFineInPeriod(
                        user, startDate, endDate
                ))
                .sorted(debtOrder)
                .toList();
    }

    private static boolean hasFineInPeriod(
            RegularUser user,
            LocalDate startDate,
            LocalDate endDate
    ) {
        return user.getBorrowedItems().entrySet().stream()
                .filter(entry -> user.calculateFineForItem(
                        entry.getKey()
                ) > 0)
                .map(entry -> entry.getValue())
                .anyMatch(date -> !date.isBefore(startDate)
                        && !date.isAfter(endDate));
    }

    public static LocalDate getOldestFineDate(
            RegularUser user,
            LocalDate startDate,
            LocalDate endDate
    ) {
        return user.getBorrowedItems().entrySet().stream()
                .filter(entry -> user.calculateFineForItem(
                        entry.getKey()
                ) > 0)
                .map(entry -> entry.getValue())
                .filter(date -> !date.isBefore(startDate)
                        && !date.isAfter(endDate))
                .min((firstDate, secondDate) ->
                        firstDate.compareTo(secondDate))
                .orElse(null);
    }

    public static Seller findSellerByName(String name) {
        for (Seller seller : UserRepository.getInstance().getValidSellers()) {
            if (seller.getCompanyName().equals(name)) {
                return seller;
            }
        }
        return null;
    }

    public static Seller findSellerById(String id) {
        return findById(UserRepository.getInstance().getValidSellers(), id);
    }

    public static Seller findSellerByIdRepository(String id) {
        return findById(UserRepository.getInstance().getSellers(), id);
    }

    public static Manager findManagerById(String id) {
        return findById(UserRepository.getInstance().getValidManagers(), id);
    }

    public static void addSupportMessage(Message message) {
        messages.add(message);
    }

    //    public static ArrayList<Message> getMessages(){
//        return messages;
//    }
    public static List<User> findUsers(String name, String lastName, String id, String role) {
        List<User> filteredList = new ArrayList<>();
        List<User> allUsers = UserRepository.getInstance().getAllUsers();

        UserCriteria criteria = new UserCriteria(name, lastName, id, role);
        for (User user : allUsers) {
            if (isMatch(user, criteria)) {
                filteredList.add(user);
            }
        }
        return filteredList;
    }

    private static boolean isMatch(User user, UserCriteria criteria) {
        if (criteria.name != null && !user.getFirstName().equalsIgnoreCase(criteria.name)) {
            return false;
        }
        if (criteria.lastName != null && !user.getLastName().equalsIgnoreCase(criteria.lastName)) {
            return false;
        }
        if (criteria.id != null && !user.getId().equalsIgnoreCase(criteria.id)) {
            return false;
        }
        return criteria.role == null || user.getUserRole().equalsIgnoreCase(criteria.role);
    }

    private static class UserCriteria {
        private final String name, lastName, id, role;

        public UserCriteria(String name, String lastName, String id, String role) {
            this.name = name;
            this.lastName = lastName;
            this.id = id;
            this.role = role;
        }
    }

}
