package telegram.finalproject;

import java.util.UUID;

public class Conversation {
    private final UUID conversationId;
    private final User chatPartner;

    public Conversation(UUID conversationId, User chatPartner) {
        this.conversationId = conversationId;
        this.chatPartner = chatPartner;
    }

    // Getters
    public UUID getConversationId() {
        return conversationId;
    }

    public User getChatPartner() {
        return chatPartner;
    }
}