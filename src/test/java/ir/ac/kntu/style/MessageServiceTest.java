//package ir.ac.kntu.style;
//import ir.ac.kntu.service.message.MessageService;
//import org.junit.jupiter.api.Test;
//import static org.junit.jupiter.api.Assertions.*;
//import ir.ac.kntu.model.message.*;
//import ir.ac.kntu.repository.MessageRepository;
//
//import java.util.ArrayList;
//
//class MessageServiceTest {
//
//    @Test
//    void testMessageFiltering()  {
//        MessageRepository repo = MessageRepository.getInstance();
//        Message msg1 = new Message("U1", "Question about book", Department.RESERVATION);
//        msg1.setStatus(MessageStatus.PENDING);
//
//        Message msg2 = new Message("U2", "Money issue", Department.FINANCIAL);
//        msg2.setStatus(MessageStatus.ANSWERED);
//
//        repo.addMessage(msg1);
//        repo.addMessage(msg2);
//
//        ArrayList<Message> adminMessages = MessageService.filterByDepartment(Department.RESERVATION);
//        assertEquals(1, adminMessages.size(), "Should find 1 message for ADMIN department");
//        assertEquals("U1", adminMessages.get(0).getSenderId());
//
//        ArrayList<Message> pendingMessages = MessageService.filterByStatus(MessageStatus.PENDING);
//        assertEquals(1, pendingMessages.size(), "Should find 1 pending message");
//        assertEquals(MessageStatus.PENDING, pendingMessages.get(0).getStatus());
//    }
//}