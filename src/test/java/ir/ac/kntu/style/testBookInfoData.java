package ir.ac.kntu.style;

import ir.ac.kntu.service.items.BookInfo;

import static org.junit.jupiter.api.Assertions.*;
import ir.ac.kntu.model.items.Category;
import org.junit.jupiter.api.Test;

class BookInfoTest {

    @Test
    void testBookInfoData() {
        String id = "B100";
        int copies = 5;
        String title = "Java Fundamentals";
        int year = 2026;
        Category category = Category.COMPUTER;
        int pages = 300;
        String author = "John Doe";
        String isbn = "123-456";

        BookInfo bookInfo = new BookInfo(id, copies, title, year, category, pages, author, isbn);

        assertEquals(id, bookInfo.getId(), "ID mismatch");
        assertEquals(copies, bookInfo.getCopies(), "Copies mismatch");
        assertEquals(title, bookInfo.getTitle(), "Title mismatch");
        assertEquals(year, bookInfo.getYear(), "Year mismatch");
        assertEquals(category, bookInfo.getCategory(), "Category mismatch");
        assertEquals(pages, bookInfo.getPages(), "Pages mismatch");
        assertEquals(author, bookInfo.getAuthor(), "Author mismatch");
        assertEquals(isbn, bookInfo.getIsbn(), "ISBN mismatch");
    }
}