package org.example;

import java.io.*;
import java.net.*;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class CnServer {

    private static final int PORT = 8080;
    private static final AtomicInteger clientCounter = new AtomicInteger(0);

    private static final Map<Socket, PrintWriter> connectedClients = new ConcurrentHashMap<>();

    public static void main(String[] args) throws IOException {
        ServerSocket serverSocket = new ServerSocket(PORT);
        System.out.println("Server listening on port " + PORT + " ...");

        while (true) {
            Socket clientSocket = serverSocket.accept();
            int clientNumber = clientCounter.incrementAndGet();
            System.out.println("Accepted connection from client nr." + clientNumber
                    + " (" + clientSocket.getInetAddress().getHostAddress()
                    + ":" + clientSocket.getPort() + ")");

            new Thread(() -> handleClient(clientSocket, clientNumber)).start();
        }
    }

    private static void handleClient(Socket socket, int clientNumber) {
        try (
                BufferedReader in  = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
        ) {
            connectedClients.put(socket, out);

            String message;
            while ((message = in.readLine()) != null) {

                String srcIp = socket.getInetAddress().getHostAddress();
                String dstIp = socket.getLocalAddress().getHostAddress();
                int srcPort = socket.getPort();
                int dstPort = socket.getLocalPort();

                String exactReceived = message
                        + " adresa ip sursa:" + srcIp
                        + " adresa ip destinatie:" + dstIp
                        + " port sursa:" + srcPort
                        + " port destinatie:" + dstPort;

                System.out.println("mesaj de la client nr." + clientNumber + ": " + exactReceived);

                String senderReply = "Raspuns server: " + message
                        + " adresa ip sursa:" + dstIp
                        + " adresa ip destinatie:" + srcIp
                        + " port sursa:" + dstPort
                        + " port destinatie:" + srcPort;

                for (Map.Entry<Socket, PrintWriter> entry : connectedClients.entrySet()) {
                    Socket recipientSocket = entry.getKey();
                    PrintWriter recipientOut = entry.getValue();

                    if (recipientSocket != socket) {
                        recipientOut.println("[Broadcast de la client nr." + clientNumber + "]: " + exactReceived);
                    } else {
                        recipientOut.println(senderReply);
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Client nr." + clientNumber + " disconnected.");
        } finally {
            connectedClients.remove(socket);
        }
    }
}