package telegram.finalproject.DB;

import telegram.finalproject.ChatMessage;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MessageDao {
    public static void saveMessage(ChatMessage message, UUID conversationId, UUID senderId) throws SQLException {
        String sql = "INSERT INTO messages (conversation_id, sender_id, content) VALUES (?, ?, ?)";
        try (PreparedStatement ps = Database.get().prepareStatement(sql)) {
            ps.setObject(1, conversationId);
            ps.setObject(2, senderId);
            ps.setString(3, message.getMessageContent());
            ps.executeUpdate();
        }
    }

    public static List<ChatMessage> getMessagesForConversation(UUID conversationId) throws SQLException {
        List<ChatMessage> messages = new ArrayList<>();
        String sql = """
            SELECT m.content, m.sent_at, u.username as sender_username
            FROM messages m
            JOIN users u ON m.sender_id = u.id
            WHERE m.conversation_id = ?
            ORDER BY m.sent_at ASC
        """;

        try (PreparedStatement ps = Database.get().prepareStatement(sql)) {
            ps.setObject(1, conversationId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                ChatMessage msg = new ChatMessage(
                        rs.getString("sender_username"),
                        null,
                        rs.getString("content")
                );
                messages.add(msg);
            }
        }
        return messages;
    }
}