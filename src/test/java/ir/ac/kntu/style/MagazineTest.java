package ir.ac.kntu.style;
import ir.ac.kntu.model.items.Category;
import ir.ac.kntu.model.items.Magazine;
import ir.ac.kntu.model.items.PublicationFrequency;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class MagazineTest {
    @Test
    void testMagazineCreation() {
        Magazine magazine = new Magazine(
                "MAG-12345678",
                10,
                "Science Today",
                2026,
                Category.SCIENCE,
                50,
                "Dr. Smith",
                "1234-567X",
                PublicationFrequency.MONTHLY,
                null,
                20
        );

        assertEquals("Dr. Smith", magazine.getAuthor());
        assertEquals(50, magazine.getCountPage());
        assertEquals("1234-567X", magazine.getISSN());
        assertEquals(PublicationFrequency.MONTHLY, magazine.getPublicationFrequency());

        assertEquals("MAGAZINE", magazine.getItemType());
        assertEquals(10, magazine.getCopiesAvailable());
    }

    @Test
    void testMagazineCopiesLogic() {
        Magazine magazine = new Magazine(
                "MAG-12345678", 5, "Tech Weekly", 2026, Category.TECHNOLOGY, 30, "Author", "1111-2222", PublicationFrequency.WEEKLY, null, 10
        );

        magazine.addCopiesAvailable(5);
        assertEquals(10, magazine.getCopiesAvailable());

        magazine.reduceCopiesAvailable(2);
        assertEquals(8, magazine.getCopiesAvailable());
    }
}
