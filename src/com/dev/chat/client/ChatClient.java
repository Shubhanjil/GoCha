package com.dev.chat.client;

import com.dev.chat.shared.Protocol;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class ChatClient {
    private static final String SERVER_ADDRESS = "localhost"; // change to your device ipv4 address
    private static final int SERVER_PORT = 5000;

    public static void main(String[] args) {
        try (Socket socket = new Socket(SERVER_ADDRESS, SERVER_PORT);
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            Scanner scanner = new Scanner(System.in);) {

            ServerListener listener = new ServerListener(socket);
            new Thread(listener).start();

            while (true) {
                if (scanner.hasNextLine()) {
                    String userInput = scanner.nextLine();
                    out.println(userInput);

                    if (userInput.equalsIgnoreCase(Protocol.CMD_EXIT)) {
                        System.out.println(Protocol.formatSystem("Exiting chat..."));
                        break;
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Could not connect to server: " + e.getMessage());
        }
    }
}