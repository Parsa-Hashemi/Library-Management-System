package ir.ac.kntu.repository;

import ir.ac.kntu.model.items.Category;
import ir.ac.kntu.model.items.Item;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class ItemRepository {
    private Map<Category, BaseRepository<Item>> itemsByCategory = new HashMap<>();

    private static final ItemRepository INSTANCE = new ItemRepository();
    private ItemRepository() {}
    public static ItemRepository getInstance() {
        return INSTANCE;
    }

    public void addItem(Item item) {
        itemsByCategory.putIfAbsent(item.getCategory(), new BaseRepository<>("HELLO"));
        itemsByCategory.get(item.getCategory()).add(item);
    }

    public ArrayList<Item> getAllItems() {
        ArrayList<Item> allItems = new ArrayList<>();
        for (BaseRepository<Item> repo : itemsByCategory.values()) {
            allItems.addAll(repo.getAll());
        }
        return allItems;
    }

    public ArrayList<Item> getItemsByCategory(Category category) {
        if (itemsByCategory.containsKey(category)) {
            return itemsByCategory.get(category).getAll();
        }
        return new ArrayList<>();
    }

    public ArrayList<Item> getUnavailableItems(){
        ArrayList<Item> allUnavailableItems = new ArrayList<>();
        for (BaseRepository<Item> repo : itemsByCategory.values()) {
            allUnavailableItems.addAll(repo.getUnavailableData());
        }
        return allUnavailableItems;
    }

    public boolean existsById(String id) {
        for (BaseRepository<Item> repo : itemsByCategory.values()) {
            ArrayList<Item> items = repo.getAll();
            for (Item item : items) {
                if (item.getId().equals(id)) {
                    return true;
                }
            }
        }
        return false;
    }
}
