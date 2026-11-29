package ir.ac.kntu.style;
import ir.ac.kntu.model.items.Book;
import ir.ac.kntu.model.items.Category;
import ir.ac.kntu.model.items.Item;
import ir.ac.kntu.repository.ItemRepository;
import ir.ac.kntu.service.items.ItemService;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ItemServiceTest {
    @Test
    void testFindItemById() {
        Book book = new Book("B-123", 5, "Clean Code", 2026, Category.SCIENCE, 300, "Author", "ISBN123", null, 5);
        ItemRepository.getInstance().addItem(book);

        Item foundItem = ItemService.findItemById("B-123");
        assertNotNull(foundItem);
        assertEquals("B-123", foundItem.getId());
        assertEquals("Clean Code", ((Book) foundItem).getTitle());

        Item missingItem = ItemService.findItemById("INVALID-ID");
        assertNull(missingItem);
    }
}
