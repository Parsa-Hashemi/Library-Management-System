package ir.ac.kntu.style;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import ir.ac.kntu.model.message.*;
import ir.ac.kntu.model.users.staff.Supporter;
import java.util.Set;

class SupporterTest {

    @Test
    void testSupporterCapabilities() {
        // 1. Initialize Supporter (assuming constructor is accessible)
        Supporter supporter = new Supporter("S1", "John", "Doe", "pass123");

        // 2. Test Department Management
        supporter.setManagedDepartments(Set.of(Department.TECHNICAL_ISSUE));
        assertTrue(supporter.canManage(Department.TECHNICAL_ISSUE), "Supporter should manage the ADMIN department");
        assertFalse(supporter.canManage(Department.BOOK_REQUEST), "Supporter should not manage SUPPORT department");

        // 3. Test Reply to Message
        Message message = new Message("U1", "Problem with login", Department.TECHNICAL_ISSUE);
        boolean result = supporter.replyToMessage(message, "Please reset your password.");

        assertTrue(result, "Reply should be successful");
        assertEquals("Please reset your password.", message.getReply(), "Message reply content mismatch");
        assertEquals(MessageStatus.ANSWERED, message.getStatus(), "Message status should be ANSWERED");
    }
}
