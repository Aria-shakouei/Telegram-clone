package telegram.finalproject;

import java.io.Serializable;
import java.time.Instant;

public class ChatMessage implements Serializable {

    private final String senderUsername;
    private final String receiverUsername;
    private final String messageContent;
    private final Instant timestamp;

    public ChatMessage(String sender, String receiver, String content) {
        this.senderUsername = sender;
        this.receiverUsername = receiver;
        this.messageContent = content;
        this.timestamp = Instant.now();
    }

    // Getter methods
    public String getSenderUsername() { return senderUsername; }
    public String getReceiverUsername() { return receiverUsername; }
    public String getMessageContent() { return messageContent; }
    public Instant getTimestamp() { return timestamp; }
}