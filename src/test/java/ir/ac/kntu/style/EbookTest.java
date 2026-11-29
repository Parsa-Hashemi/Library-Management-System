package ir.ac.kntu.style;
import ir.ac.kntu.model.items.Category;
import ir.ac.kntu.model.items.digitalresource.Ebook;
import ir.ac.kntu.model.items.digitalresource.EbookFormat;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class EbookTest {
    @Test
    void testEbookFields() {
        Ebook ebook = new Ebook(
                "EBK-001",
                5,
                "Java Guide",
                2026,
                Category.SCIENCE,
                2.5,
                "https://example.com/ebook",
                300,
                EbookFormat.PDF,
                null
        );

        assertEquals("EBK-001", ebook.getId());
        assertEquals(5, ebook.getCopiesAvailable());
        assertEquals("EBOOK", ebook.getItemType());
        assertEquals(300, ebook.getCountPage());
        assertEquals(EbookFormat.PDF, ebook.getEbookFormat());
        assertEquals(2.5, ebook.getSizeInMB());
    }
}
