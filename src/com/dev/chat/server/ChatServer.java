package com.dev.chat.server;

import com.dev.chat.shared.Protocol;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ChatServer {
    private static final int PORT = 5000;
    
    private static final List<ClientHandler> clients = new CopyOnWriteArrayList<>();
    
    private static final ExecutorService pool = Executors.newCachedThreadPool();

    public static void main(String[] args) {
        System.out.println(Protocol.formatSystem("Server starting on port " + PORT + "..."));

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println(Protocol.formatSystem("New connection established."));

                ClientHandler handler = new ClientHandler(clientSocket, clients);
                clients.add(handler);

                pool.execute(handler);
            }
        } catch (IOException e) {
            System.err.println(Protocol.formatSystem("Server Error: " + e.getMessage()));
        } finally {
            pool.shutdown();
        }
    }

    public static void broadcast(String message, ClientHandler sender) {
        for (ClientHandler client : clients) {
            if (client != sender) {
                client.sendMessage(message);
            }
        }
    }

    public static void removeClient(ClientHandler handler) {
        clients.remove(handler);
        System.out.println(Protocol.formatSystem("A user has disconnected. Remaining: " + clients.size()));
    }
}