package ir.ac.kntu.service.message;

import ir.ac.kntu.model.message.Department;
import ir.ac.kntu.model.message.Message;
import ir.ac.kntu.model.message.MessageStatus;
import ir.ac.kntu.repository.MessageRepository;

import java.util.ArrayList;

public class MessageService {


    private MessageService(){

    }

    public static ArrayList<Message> filterByDepartment(Department department) {
        ArrayList<Message> filtered = new ArrayList<>();
        ArrayList<Message> allMessages = MessageRepository.getInstance().getAllMessages();
        for (Message msg : allMessages) {
            if (msg.getDepartment() == department) {
                filtered.add(msg);
            }
        }
        return filtered;
    }

    public static ArrayList<Message> filterByStatus(MessageStatus status) {
        ArrayList<Message> filtered = new ArrayList<>();
        for (Message message : MessageRepository.getInstance().getAllMessages()) {
            if (message.getStatus() == status) {
                filtered.add(message);
            }
        }
        return filtered;
    }
//    public static ArrayList<Message> filterBySection(String section) {
//        ArrayList<Message> filtered = new ArrayList<>();
//        ArrayList<Message> all = MessageRepository.getInstance().getAllMessages();
//
//        if (section == null) {
//            return filtered;
//        }
//
//        for (Message message : all) {
//            String contentLower = message.getContent().toLowerCase();
//            if (section.equalsIgnoreCase("BOOK") && isBookContent(contentLower)) {
//                filtered.add(message);
//            } else if (section.equalsIgnoreCase("WALLET") && isWalletContent(contentLower)) {
//                filtered.add(message);
//            }
//        }
//        return filtered;
//    }
//
//    private static boolean isBookContent(String content) {
//        return content.contains("book") || content.contains("magazine") || content.contains("loan");
//    }
//
//    private static boolean isWalletContent(String content) {
//        return content.contains("wallet") || content.contains("money") || content.contains("penalty") || content.contains("fee");
//    }
}
