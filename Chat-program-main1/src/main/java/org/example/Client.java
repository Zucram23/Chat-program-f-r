package org.example;
import java.io.*;
import java.net.*;
import java.util.Scanner;
import java.util.*;

public class Client {
    public static void main(String[] args) {
        String hostname = "localhost";
        int port = 5001;

        try {
            Socket socket = new Socket(hostname, port);
            Scanner scanner = new Scanner(System.in);
            BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);

            String clientId = "c" + socket.getLocalPort();
            System.out.println("Connected to " + hostname + ":" + port);
            System.out.println("Your client ID: " + clientId);
            System.out.println("Commands:");
            System.out.println("  /login <username> [password] - Login with protocol");
            System.out.println("  /join <room> - Join room with protocol");
            System.out.println("  /pm <user> <message> - Private message with protocol");
            System.out.println("  :emoji: - Send emoji");
            System.out.println("  filename.ext - Send as file transfer");
            System.out.println("  Or use traditional /commands");

            Thread receiveThread = new Thread(() -> {
                try {
                    String message;
                    while ((message = reader.readLine()) != null) {
                        System.out.println(message);
                    }
                } catch (SocketException e) {
                    System.err.println("Connection lost");
                } catch (IOException e) {
                    System.err.println("I/O error: " + e.getMessage());
                }
            });
            receiveThread.start();

            boolean watingForUsername = true;

            String input;
            while ((input = scanner.nextLine()) != null) {
                if (input.trim().isEmpty()) continue;

                if (watingForUsername) {
                    writer.println(input);
                    watingForUsername = false;
                    continue;
                }

                // Protocol command handling
                if (input.startsWith("/login ")) {
                    String[] parts = input.split("\\s+", 3);
                    String username = parts.length > 1 ? parts[1] : "";
                    String password = parts.length > 2 ? parts[2] : "";

                    Message loginMsg;
                    if (!password.isEmpty()) {
                        loginMsg = Message.of(clientId, MessageType.LOGIN,
                                String.valueOf(List.of(username, password)));
                    } else {
                        loginMsg = Message.of(clientId, MessageType.LOGIN, username);
                    }
                    writer.println(loginMsg.toLine());

                } else if (input.startsWith("/join ")) {
                    String roomName = input.substring(6).trim();
                    Message joinMsg = Message.of(clientId, MessageType.JOIN_ROOM, roomName);
                    writer.println(joinMsg.toLine());

                } else if (input.startsWith("/pm ")) {
                    String[] parts = input.split("\\s+", 3);
                    if (parts.length >= 3) {
                        String recipient = parts[1];
                        String message = parts[2];
                        Message privateMsg = Message.of(clientId, MessageType.PRIVATE,
                                recipient+ "|"+  message);
                        writer.println(privateMsg.toLine());
                    } else {
                        System.out.println("Usage: /pm <username> <message>");
                    }

                } else if (input.startsWith(":") && input.endsWith(":")) {
                    // Emoji message
                    Message emojiMsg = Message.of(clientId, MessageType.EMOJI, input);
                    writer.println(emojiMsg.toLine());

                } else if (isFileMessage(input)) {
                    // File transfer message
                    Message fileMsg = Message.of(clientId, MessageType.FILE_TRANSFER,
                            String.valueOf(List.of(input, "0"))); // 0 size for demo
                    writer.println(fileMsg.toLine());

                } else if (input.startsWith("/")) {
                    // Traditional commands - send as is
                    writer.println(input);

                } else {
                    // Regular text message
                    Message textMsg = Message.of(clientId, MessageType.TEXT, input);
                    writer.println(textMsg.toLine());
                }
            }

        } catch (UnknownHostException e) {
            System.err.println("Can't find server at " + hostname);
        } catch (ConnectException e) {
            System.err.println("Can't connect to " + hostname + ":" + port);
        } catch (IOException e) {
            System.err.println("I/O error: " + e.getMessage());
        }
    }

    private static boolean isFileMessage(String text) {
        String[] fileExtensions = {".pdf", ".jpg", ".png", ".gif", ".txt", ".doc", ".docx", ".zip", ".mp3", ".mp4"};
        String lowerText = text.toLowerCase();
        for (String ext : fileExtensions) {
            if (lowerText.endsWith(ext)) {
                return true;
            }
        }
        return false;
    }
}