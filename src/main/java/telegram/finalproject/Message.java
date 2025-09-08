package telegram.finalproject;

import java.time.LocalDateTime;
import java.util.UUID;

public class Message {

    private final UUID messageId;
    private final UUID senderId;
    private final UUID receiverId;
    private String content;
    private final LocalDateTime timestamp;
    private MessageStatus status;

    public enum MessageStatus {
        SENT, DELIVERED, READ
    }

    // Constructor
    public Message(UUID senderId, UUID receiverId, String content) {
        this.messageId = UUID.randomUUID();
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.content = content;
        this.timestamp = LocalDateTime.now();
        this.status = MessageStatus.SENT;
    }

    // Getters and Setters
    public UUID getMessageId() {
        return messageId;
    }

    public UUID getSenderId() {
        return senderId;
    }

    public UUID getReceiverId() {
        return receiverId;
    }

    public String getContent() {
        return content;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public MessageStatus getStatus() {
        return status;
    }

    public void setStatus(MessageStatus status) {
        this.status = status;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
