package ir.ac.kntu.style;
import ir.ac.kntu.model.items.Book;
import ir.ac.kntu.model.items.Category;
import ir.ac.kntu.repository.ItemRepository;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import ir.ac.kntu.model.items.*;

class ItemRepositoryTest {

    @Test
    void testItemCategorization() {
        ItemRepository repo = ItemRepository.getInstance();

        Book book = new Book("BOK-1234", 100, "Java Programming", 2003, Category.COMPUTER, 150, "Mehdi", "9781234567899", null, 100);
        // 3. Add item to repository
        repo.addItem(book);

        // 4. Verify item is correctly categorized
        assertTrue(repo.getItemsByCategory(Category.COMPUTER).contains(book),
                "Item should be found in the correct category list");

        // 5. Verify global retrieval
        assertEquals(1, repo.getAllItems().size(), "Total items count should be 1");
    }
}