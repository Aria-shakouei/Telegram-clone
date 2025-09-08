package telegram.finalproject;

import javafx.application.Platform;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.function.Consumer;

public class NetworkService {
    private static final NetworkService instance = new NetworkService();
    private Socket socket;
    private ObjectOutputStream oos;
    private ObjectInputStream ois;

    private Consumer<ChatMessage> onMessageReceived;

    private NetworkService() {}

    public static NetworkService getInstance() {
        return instance;
    }

    public void connect(User user) {
        try {
            socket = new Socket("localhost", 61000);
            oos = new ObjectOutputStream(socket.getOutputStream());
            ois = new ObjectInputStream(socket.getInputStream());

            oos.writeObject(user.getUsername());
            oos.flush();

            new Thread(this::listenForMessages).start();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void listenForMessages() {
        try {
            while (true) {
                ChatMessage message = (ChatMessage) ois.readObject();
                if (onMessageReceived != null) {
                    Platform.runLater(() -> onMessageReceived.accept(message));
                }
            }
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Disconnected from server.");
        }
    }

    public void sendMessage(ChatMessage message) {
        try {
            oos.writeObject(message);
            oos.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void setOnMessageReceived(Consumer<ChatMessage> listener) {
        this.onMessageReceived = listener;
    }
}