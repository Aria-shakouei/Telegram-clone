package telegram.finalproject;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


public abstract class Chat {

    protected final UUID chatId;
    protected List<Message> messageHistory;

    public Chat() {
        this.chatId = UUID.randomUUID();
        this.messageHistory = new ArrayList<>();
    }

    public UUID getChatId() {
        return chatId;
    }

    public List<Message> getMessageHistory() {
        return messageHistory;
    }

    public void addMessage(Message message) {
        this.messageHistory.add(message);
    }
}
