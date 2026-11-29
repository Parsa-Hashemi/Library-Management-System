package ir.ac.kntu.style;
import ir.ac.kntu.model.items.Category;
import ir.ac.kntu.model.items.digitalresource.AudioBook;
import ir.ac.kntu.model.items.digitalresource.AudioBookFormat;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class AudioBookTest {
    @Test
    void testAudioBookInitialization() {
        AudioBook audioBook = new AudioBook(
                "AUD-12345678",
                5,
                "Story of Java",
                2026,
                Category.SCIENCE,
                150.5,
                "https://example.com/audio",
                120,
                "Nasihatkon",
                AudioBookFormat.AAC,
                null
        );
        assertEquals(120, audioBook.getDurationInMinutes());
        assertEquals("Nasihatkon", audioBook.getNarrator());
        assertEquals(AudioBookFormat.AAC, audioBook.getAudioBookFormat());

        assertEquals("AUDIOBOOK", audioBook.getItemType());
        assertEquals("https://example.com/audio", audioBook.getDownloadUrl());
        assertEquals(150.5, audioBook.getSizeInMB());
    }

    @Test
    void testAudioBookFields() {
        AudioBook audioBook = new AudioBook("AUD-001", 10, "Title", 2026,
                Category.SCIENCE, 100.0, "https://link.com", 60, "Narrator",
                AudioBookFormat.AAC, null);

        assertEquals("AUD-001", audioBook.getId());
        assertEquals(10, audioBook.getCopiesAvailable());
        assertEquals(60, audioBook.getDurationInMinutes());
        assertEquals("Narrator", audioBook.getNarrator());
    }
}
