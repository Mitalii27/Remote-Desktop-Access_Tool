package src.server;

import src.common.Message;

import java.util.ArrayList;
import java.util.List;

public class ChatManager {
    private List<Message> messages;
    
    public ChatManager() {
        messages = new ArrayList<>();
    }
    
    public void addMessage(Message message) {
        messages.add(message);
    }
    
    public List<Message> getMessages() {
        return messages;
    }
}