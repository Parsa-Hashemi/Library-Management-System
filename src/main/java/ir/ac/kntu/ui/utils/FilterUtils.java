package ir.ac.kntu.ui.utils;
import ir.ac.kntu.api.ItemFilter;
import ir.ac.kntu.model.users.User;
import ir.ac.kntu.repository.UserRepository;

import java.util.ArrayList;
import java.util.List;

public class FilterUtils {
    public static <T> ArrayList<T> filter(ArrayList<T> list, ItemFilter<T> filter) {
        ArrayList<T> result = new ArrayList<>();
        for (T item : list) {
            if (filter.check(item)) {
                result.add(item);
            }
        }
        return result;
    }

    public static List<User> getAllValidUsers() {
        UserRepository repo = UserRepository.getInstance();

        List<User> allUsers = new ArrayList<>();
        allUsers.addAll(repo.getValidRegularUsers());
        allUsers.addAll(repo.getValidSupporters());
        allUsers.addAll(repo.getValidSellers());

        return allUsers;
    }
}