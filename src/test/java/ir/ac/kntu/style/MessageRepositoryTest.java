package ir.ac.kntu.style;
import ir.ac.kntu.repository.MessageRepository;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import ir.ac.kntu.model.message.Message;
import ir.ac.kntu.model.message.Department;

class MessageRepositoryTest {

    @Test
    void testMessageRepositoryOperations() throws Exception {
        MessageRepository repo = MessageRepository.getInstance();
        Message msg = new Message("U1", "Hello", Department.RESERVATION);

        // 1. Test adding a message
        repo.addMessage(msg);
        assertTrue(repo.getAllMessages().contains(msg), "The repository should contain the added message");

        // 2. Test getting valid messages (should be 1 because it's active by default)
        assertEquals(1, repo.getValidMessages().size(), "There should be one valid message");

        // 3. Test removing a message
        repo.removeMessage(msg);
        assertEquals(0, repo.getValidMessages().size(), "The valid message list should be empty after removal");
        assertEquals(1, repo.getAllMessages().size(), "The total message count should remain 1 because of soft delete");
    }
}