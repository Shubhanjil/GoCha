package com.dev.chat.shared;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class Protocol {

    public static final String RESET = "\u001B[0m";
    public static final String BEIGE = "\u001B[38;5;223m";
    public static final String GREY  = "\u001B[38;5;244m"; 
    public static final String CYAN  = "\u001B[38;5;117m";
    public static final String PINK  = "\u001B[38;5;211m";

    public static final String CMD_CONNECT = "/JOIN ";
    public static final String CMD_MESSAGE = "/MSG ";
    public static final String CMD_EXIT    = "/QUIT";

    private static final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

    public static String formatMessage(String user, String message, String userColor) {
        String timestamp = LocalTime.now().format(timeFormatter);
        return String.format("%s[%s] %s%s: %s%s", 
            GREY, timestamp, userColor, user, RESET, message);
    }

    public static String formatSystem(String message) {
        return String.format("%s[SYSTEM] %s%s", CYAN, message, RESET);
    }
}

// compile : javac -d bin --source-path src src/com/dev/chat/server/*.java src/com/dev/chat/client/*.java src/com/dev/chat/shared/*.java
// run 1 for server : java -cp bin com.dev.chat.server.ChatServer
// run 2 for client : java -cp bin com.dev.chat.client.ChatClient