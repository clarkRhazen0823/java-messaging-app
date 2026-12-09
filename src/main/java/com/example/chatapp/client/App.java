package com.example.chatapp.client;

import javax.swing.*;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                ClientGUI clientGUI = new ClientGUI("ClarkRhazen0823");
                clientGUI.setVisible(true);

            }
        });
    }
}
