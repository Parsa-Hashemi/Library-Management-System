package ir.ac.kntu.style;
import ir.ac.kntu.model.message.Department;
import ir.ac.kntu.model.message.Message;
import ir.ac.kntu.model.message.MessageStatus;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

public class MessageTest {

    @Test
    void testMessageInitialization() {
        Message message = new Message("User123", "Hello Project", Department.BOOK_REQUEST);

        assertEquals("User123", message.getSenderId());
        assertEquals("Hello Project", message.getContent());
        assertEquals(LocalDate.now(), message.getDate());
        assertEquals(MessageStatus.PENDING, message.getStatus());
        assertNull(message.getReply());
    }

    @Test
    void testMessageSettersAndStatus() {
        Message message = new Message("User123", "Hello",Department.FINANCIAL);

        message.setStatus(MessageStatus.ANSWERED);
        message.setReply("Hi there!");

        assertEquals(MessageStatus.ANSWERED, message.getStatus());
        assertEquals("Hi there!", message.getReply());
    }

    @Test
    void testFileStringConversion() {
        Message msg = new Message("U123", "Hello World", Department.RESERVATION);
        msg.setStatus(MessageStatus.PENDING);
        msg.setActive(true);
        String fileData = msg.toFileString();

        //Filling a new message using the a saved message
        Message restoredMsg = new Message("U123", "Hello World", Department.RESERVATION);
        restoredMsg.fromFileString(fileData);

        assertEquals(MessageStatus.PENDING, restoredMsg.getStatus());
        assertTrue(restoredMsg.isActive());
    }
}
