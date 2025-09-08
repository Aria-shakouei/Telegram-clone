package telegram.finalproject.DB;

import telegram.finalproject.Conversation;
import telegram.finalproject.User;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class ConversationDao {


    public static UUID getOrCreateConversation(UUID user1Id, UUID user2Id) throws SQLException {
        Optional<UUID> existingConversation = findConversationBetweenUsers(user1Id, user2Id);
        if (existingConversation.isPresent()) {
            return existingConversation.get();
        } else {
            return createNewConversation(user1Id, user2Id);
        }
    }

    private static UUID createNewConversation(UUID user1Id, UUID user2Id) throws SQLException {
        String createConvSql = "INSERT INTO conversations DEFAULT VALUES RETURNING conversation_id";
        UUID conversationId;
        try (PreparedStatement ps = Database.get().prepareStatement(createConvSql)) {
            ResultSet rs = ps.executeQuery();
            rs.next();
            conversationId = (UUID) rs.getObject("conversation_id");
        }

        String addParticipantsSql = "INSERT INTO conversation_participants (conversation_id, user_id) VALUES (?, ?), (?, ?)";
        try (PreparedStatement ps = Database.get().prepareStatement(addParticipantsSql)) {
            ps.setObject(1, conversationId);
            ps.setObject(2, user1Id);
            ps.setObject(3, conversationId);
            ps.setObject(4, user2Id);
            ps.executeUpdate();
        }
        return conversationId;
    }

    private static Optional<UUID> findConversationBetweenUsers(UUID user1Id, UUID user2Id) throws SQLException {
        String sql = """
        SELECT conversation_id
        FROM conversation_participants
        WHERE user_id IN (?, ?)
        GROUP BY conversation_id
        HAVING COUNT(DISTINCT user_id) = 2
    """;

        try (PreparedStatement ps = Database.get().prepareStatement(sql)) {
            ps.setObject(1, user1Id);
            ps.setObject(2, user2Id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return Optional.of((UUID) rs.getObject("conversation_id"));
            }
        }
        return Optional.empty();
    }

    public static List<Conversation> getUserConversations(UUID userId) throws SQLException {
        List<Conversation> conversations = new ArrayList<>();
        String sql = """
        SELECT
            c.conversation_id,
            partner.id AS partner_id,
            partner.username,
            partner.first_name,
            partner.last_name,
            partner.profile_picture_path
        FROM
            conversations c
        JOIN
            conversation_participants cp1 ON c.conversation_id = cp1.conversation_id
        JOIN
            conversation_participants cp2 ON c.conversation_id = cp2.conversation_id
        JOIN
            users partner ON cp2.user_id = partner.id
        WHERE
            cp1.user_id = ? AND cp2.user_id != ?
    """;

        try (PreparedStatement ps = Database.get().prepareStatement(sql)) {
            ps.setObject(1, userId);
            ps.setObject(2, userId);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                UUID conversationId = (UUID) rs.getObject("conversation_id");
                UUID partnerId = (UUID) rs.getObject("partner_id");
                String partnerUsername = rs.getString("username");

                System.out.println("DAO: conversation " + conversationId + " with user " + partnerUsername + " (ID: " + partnerId + "found");

                if (partnerId == null) {
                    System.err.println("null id. check query.");
                    continue;
                }

                User chatPartner = new User();
                chatPartner.setUserId(partnerId);
                chatPartner.setUsername(partnerUsername);
                chatPartner.setFirstName(rs.getString("first_name"));
                chatPartner.setLastName(rs.getString("last_name"));
                chatPartner.setProfilePicturePath(rs.getString("profile_picture_path"));

                conversations.add(new Conversation(conversationId, chatPartner));
            }
        }
        return conversations;
    }
}