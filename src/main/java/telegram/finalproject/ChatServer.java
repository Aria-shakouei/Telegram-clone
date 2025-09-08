package telegram.finalproject;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ChatServer {

    private static final int PORT = 61000;
    private static Map<String, ClientHandler> clients = new ConcurrentHashMap<>();

    public static void main(String[] args) {
        System.out.println("Chat server is running on port " + PORT);
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("New client connected: " + clientSocket);

                ClientHandler clientHandler = new ClientHandler(clientSocket);
                new Thread(clientHandler).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void registerClient(String username, ClientHandler handler) {
        clients.put(username, handler);
        System.out.println("Client registered: " + username);
    }

    public static void routeMessage(ChatMessage message) {
        String receiver = message.getReceiverUsername();
        ClientHandler handler = clients.get(receiver);
        if (handler != null) {
            handler.sendMessage(message);
        } else {
            System.out.println("Receiver not found or not online: " + receiver);
        }
    }

    public static void removeClient(String username) {
        clients.remove(username);
        System.out.println("Client disconnected: " + username);
    }
}