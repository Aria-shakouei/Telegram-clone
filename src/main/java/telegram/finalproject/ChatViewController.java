package telegram.finalproject;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import telegram.finalproject.DB.ConversationDao;
import telegram.finalproject.DB.MessageDao;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;


public class ChatViewController {
    @FXML private Circle profileImageView;
    @FXML private Label usernameLabel;
    @FXML private Label statusLabel;
    @FXML private VBox messageContainer;
    @FXML private TextField messageTextField;

    private User chatPartner;
    private User currentUser = AppSession.getCurrentUser();
    private UUID conversationId;


    public void init(User chatPartner) {
        this.chatPartner = chatPartner;
        usernameLabel.setText(chatPartner.getUsername());

        try {
            this.conversationId = ConversationDao.getOrCreateConversation(currentUser.getUserId(), chatPartner.getUserId());

            messageContainer.getChildren().clear();
            List<ChatMessage> history = MessageDao.getMessagesForConversation(this.conversationId);

            System.out.println("number of message in history: " + history.size());

            for (ChatMessage msg : history) {
                displayMessage(msg);

            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        NetworkService.getInstance().setOnMessageReceived(this::displayMessage);
    }


    @FXML
    void handleSendMessage() {
        String content = messageTextField.getText().trim();
        if (!content.isEmpty()) {
            ChatMessage message = new ChatMessage(currentUser.getUsername(), chatPartner.getUsername(), content);
            NetworkService.getInstance().sendMessage(message);
            displayMessage(message);

            try {
                MessageDao.saveMessage(message, this.conversationId, currentUser.getUserId());
            } catch (SQLException e) {
                e.printStackTrace();
            }

            messageTextField.clear();
        }
    }

    private void displayMessage(ChatMessage message) {
        if (message.getSenderUsername().equals(chatPartner.getUsername()) || message.getSenderUsername().equals(currentUser.getUsername())) {

            HBox hbox = new HBox();
            Label messageLabel = new Label(message.getMessageContent());
            messageLabel.setWrapText(true);

            if (message.getSenderUsername().equals(currentUser.getUsername())) {
                messageLabel.setStyle("-fx-background-color: #dcf8c6; -fx-padding: 8; -fx-background-radius: 10;");
                hbox.setAlignment(Pos.CENTER_RIGHT);
            } else {
                messageLabel.setStyle("-fx-background-color: #ffffff; -fx-padding: 8; -fx-background-radius: 10;");
                hbox.setAlignment(Pos.CENTER_LEFT);
            }

            hbox.getChildren().add(messageLabel);
            messageContainer.getChildren().add(hbox);
        }
    }
}