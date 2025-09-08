package telegram.finalproject;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private ObjectOutputStream oos;
    private ObjectInputStream ois;
    private String username;

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try {
            oos = new ObjectOutputStream(socket.getOutputStream());
            ois = new ObjectInputStream(socket.getInputStream());

            this.username = (String) ois.readObject();
            ChatServer.registerClient(this.username, this);

            while (true) {
                ChatMessage message = (ChatMessage) ois.readObject();
                System.out.println("Received message from " + message.getSenderUsername() + " to " + message.getReceiverUsername());
                ChatServer.routeMessage(message);
            }
        } catch (IOException | ClassNotFoundException e) {
            ChatServer.removeClient(this.username);
        } finally {
            try {
                socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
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
}