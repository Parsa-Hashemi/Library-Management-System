package ir.ac.kntu.repository;


import ir.ac.kntu.exception.DuplicateDataException;
import ir.ac.kntu.model.message.Message;

import java.util.ArrayList;

public class MessageRepository {
    private final BaseRepository<Message> messageData = new BaseRepository<>("HELLO");
    private static final MessageRepository INSTANCE = new MessageRepository();

    private MessageRepository() {}

    public static MessageRepository getInstance() {
        return INSTANCE;
    }

    public void addMessage(Message message) throws DuplicateDataException {
        messageData.add(message);
    }

    public ArrayList<Message> getValidMessages(){
        return messageData.getValid();
    }

    public ArrayList<Message> getAllMessages() {
        return messageData.getAll();
    }

    public void removeMessage(Message message)  {
        messageData.remove(message);
    }
}