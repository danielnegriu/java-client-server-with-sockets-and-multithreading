package org.example;

import java.io.*;
import java.net.*;

public class CnClient {

    public static void main(String[] args) throws IOException {
        String host = (args.length >= 1) ? args[0] : "localhost";
        int    port = (args.length >= 2) ? Integer.parseInt(args[1]) : 8080;

        System.out.println("=== Client program ===");

        try (
                Socket socket = new Socket(host, port);
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                BufferedReader stdin  = new BufferedReader(new InputStreamReader(System.in))
        ) {
            System.out.println("Connected to " + host + ":" + port);
            System.out.println("Type a message and press Enter (empty line to quit):");

            Thread listenerThread = new Thread(() -> {
                try {
                    String serverMessage;
                    while ((serverMessage = in.readLine()) != null) {
                        System.out.println("\n" + serverMessage);
                        System.out.print("> ");
                    }
                } catch (IOException e) {
                    System.out.println("\nConnection closed by server.");
                }
            });
            listenerThread.start();

            String message;
            while (true) {
                System.out.print("> ");
                message = stdin.readLine();

                if (message == null || message.isEmpty()) break;

                out.println(message);
            }
        }

        System.out.println("Disconnected.");
    }
}