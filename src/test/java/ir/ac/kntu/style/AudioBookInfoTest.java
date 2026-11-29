package ir.ac.kntu.style;
import ir.ac.kntu.service.items.AudioBookInfo;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import ir.ac.kntu.model.items.Category;
import ir.ac.kntu.model.items.digitalresource.AudioBookFormat;

class AudioBookInfoTest {

    @Test
    void testAudioBookInfoGetters() {
       
        String id = "A-101";
        String title = "Audio Masterpiece";
        int year = 2026;
        Category category = Category.COMPUTER;
        double size = 150.5;
        String url = "http://dl.audio.com/1";
        int duration = 3600;
        String narrator = "Narrator Name";
        AudioBookFormat format = AudioBookFormat.MP;

        AudioBookInfo audioBookInfo = new AudioBookInfo(id, title, year, category, size, url, duration, narrator, format);

        assertEquals(id, audioBookInfo.getId(), "ID mismatch");
        assertEquals(title, audioBookInfo.getTitle(), "Title mismatch");
        assertEquals(year, audioBookInfo.getYear(), "Year mismatch");
        assertEquals(category, audioBookInfo.getCategory(), "Category mismatch");
        assertEquals(size, audioBookInfo.getSize(), 0.001, "Size mismatch");
        assertEquals(url, audioBookInfo.getUrl(), "URL mismatch");
        assertEquals(duration, audioBookInfo.getDuration(), "Duration mismatch");
        assertEquals(narrator, audioBookInfo.getNarrator(), "Narrator mismatch");
        assertEquals(format, audioBookInfo.getFormat(), "Format mismatch");
    }
}