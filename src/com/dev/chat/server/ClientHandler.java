package com.dev.chat.server;

import com.dev.chat.shared.Protocol;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.List;

public class ClientHandler implements Runnable {
    private Socket socket;
    private List<ClientHandler> clients;
    private PrintWriter out;
    private BufferedReader in;
    private String clientName;

    public ClientHandler(Socket socket, List<ClientHandler> clients) {
        this.socket = socket;
        this.clients = clients;
    }

    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            out.println(Protocol.formatSystem("Welcome! Please enter your name:"));
            this.clientName = in.readLine();
            
            if (this.clientName == null || this.clientName.trim().isEmpty()) {
                this.clientName = "Anonymous_" + socket.getPort();
            }

            String joinMsg = Protocol.formatSystem(clientName + " has joined.");
            broadcastToAll(joinMsg);

            String input;
            while ((input = in.readLine()) != null) {
                if (input.equalsIgnoreCase(Protocol.CMD_EXIT)) {
                    break;
                }
                
                String formatted = Protocol.formatMessage(clientName, input, Protocol.BEIGE);
                broadcastToAll(formatted);
            }

        } catch (IOException e) {
            System.err.println("Connection error with " + clientName + ": " + e.getMessage());
        } finally {
            cleanup();
        }
    }

    public void sendMessage(String message) {
        if (out != null) {
            out.println(message);
        }
    }

    private void broadcastToAll(String message) {
        System.out.println(message); 
        for (ClientHandler client : clients) {
            client.sendMessage(message);
        }
    }

    private void cleanup() {
        try {
            clients.remove(this);
            String leaveMsg = Protocol.formatSystem(clientName + " has left the session.");
            broadcastToAll(leaveMsg);
            
            if (socket != null) socket.close();
            if (in != null) in.close();
            if (out != null) out.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}