package com.example.chatapp.client;

import javax.swing.*;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.Scanner;
import java.util.concurrent.ExecutionException;

public class App {
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 8080;
    private static final int CONNECTION_TIMEOUT_MS = 2000;

    public static void main(String[] args) {
        if (!isServerRunning()) {
            System.err.println("Server is not running on " + SERVER_HOST + ":" + SERVER_PORT + ". Please start the server first.");
            return;
        }

        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter Username (Max: 16 Characters): ");
        String username = scanner.nextLine().trim();


        if (username.isEmpty() || username.length() > 16) {
            System.err.println("Invalid Username");
            return;
        }

        System.out.println("Opening GUI...");

        SwingUtilities.invokeLater(() -> {
            ClientGUI clientGUI;
            try {
                clientGUI = new ClientGUI(username);
            } catch (ExecutionException | InterruptedException e) {
                throw new RuntimeException(e);
            }
            clientGUI.setVisible(true);
        });
    }

    private static boolean isServerRunning() {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(SERVER_HOST, SERVER_PORT), CONNECTION_TIMEOUT_MS);
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}
