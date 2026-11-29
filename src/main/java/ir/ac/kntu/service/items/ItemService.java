package ir.ac.kntu.service.items;

import ir.ac.kntu.model.items.Item;
import ir.ac.kntu.repository.ItemRepository;

public class ItemService {

    private ItemService(){

    }

    public static Item findItemById(String id){
        for(Item item: ItemRepository.getInstance().getAllItems()){
            if(item.getId().equals(id)){
                return item;
            }
        }
        return null;
    }
}
