package ir.ac.kntu.style;
import ir.ac.kntu.model.items.Book;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import ir.ac.kntu.model.items.Category;

public class BookTest {
    @Test
    void testBookInitialization() {
        Book book = new Book(
                "BOK-12345678",
                5,
                "Effective Java",
                2025,
                Category.SCIENCE,
                400,
                "Zamanian",
                "9781234567890",
                null,
                10
        );

        assertEquals("Zamanian", book.getAuthor());
        assertEquals(400, book.getCountPage());
        assertEquals("9781234567890", book.getISBN());

        assertEquals("BOOK", book.getItemType());
        assertEquals(5, book.getCopiesAvailable());
        assertEquals("Effective Java", book.getTitle());
    }

    @Test
    void testBookAvailabilityState() {
        Book book = new Book("BOK-11111111", 0, "Test Book", 2020, Category.PHYSICS, 100, "Author", "9780000000000", null, 10);

        assertFalse(book.isAvailable());

        book.addCopiesAvailable(1);
        assertTrue(book.isAvailable());
    }
}
