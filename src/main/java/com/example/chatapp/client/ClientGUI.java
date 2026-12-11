package com.example.chatapp.client;

import com.example.chatapp.Message;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

public class ClientGUI extends JFrame implements MessageListener {
    private JPanel connectedUsersPanel, messagePanel;
    private MyStompClient myStompClient;
    private String username;
    private JScrollPane messagePanelScrollPane;
    private JTextArea inputField;

    public ClientGUI(String username) throws ExecutionException, InterruptedException {
        super("User: " + username);
        this.username = username;

        setSize(1218, 685);
        setMinimumSize(new Dimension(640, 420));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int option = JOptionPane.showConfirmDialog(
                        ClientGUI.this,
                        "Exit the app?",
                        "Exit",
                        JOptionPane.YES_NO_OPTION
                );

                if (option == JOptionPane.YES_OPTION) {
                    CompletableFuture.runAsync(() -> myStompClient.disconnectUser(username));
                    ClientGUI.this.dispose();
                }
            }
        });

        getContentPane().setBackground(Utilities.BG_CHATPANEL_COLOR);
        addGuiComponents();
        myStompClient = new MyStompClient(this, username);
    }

    private void addGuiComponents() {
        addConnectedUsersComponents();
        addChatComponents();
    }

    private void addConnectedUsersComponents() {
        connectedUsersPanel = new JPanel();
        connectedUsersPanel.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 0, 1, Utilities.BORDER_COLOR),
                Utilities.addPadding(16, 16, 16, 16)
        ));
        connectedUsersPanel.setLayout(new BoxLayout(connectedUsersPanel, BoxLayout.Y_AXIS));
        connectedUsersPanel.setBackground(Utilities.BG_SIDEPANEL_COLOR);
        connectedUsersPanel.setPreferredSize(new Dimension(220, getHeight()));

        JLabel connectedUsersLabel = Utilities.createLabel(
                "Connected Users",
                Font.BOLD,
                16,
                Utilities.TEXT_COLOR
        );
        connectedUsersLabel.setBorder(Utilities.addPadding(0, 0, 12, 0));
        connectedUsersLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        connectedUsersPanel.add(connectedUsersLabel);

        add(connectedUsersPanel, BorderLayout.WEST);
    }

    public void addChatComponents() {
        JPanel chatPanel = new JPanel(new BorderLayout());
        chatPanel.setBackground(Utilities.TRANSPARENT_COLOR);

        messagePanel = new JPanel();
        messagePanel.setLayout(new BoxLayout(messagePanel, BoxLayout.Y_AXIS));
        messagePanel.setBackground(Utilities.BG_CHATPANEL_COLOR);
        messagePanel.setBorder(Utilities.addPadding(12, 16, 12, 16));
        messagePanel.add(Box.createVerticalGlue());

        messagePanelScrollPane = new JScrollPane(messagePanel);
        messagePanelScrollPane.setBorder(null);
        messagePanelScrollPane.setBackground(Utilities.BG_CHATPANEL_COLOR);
        messagePanelScrollPane.getViewport().setBackground(Utilities.BG_CHATPANEL_COLOR);
        messagePanelScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        messagePanelScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        messagePanelScrollPane.getVerticalScrollBar().setUnitIncrement(16);
        chatPanel.add(messagePanelScrollPane, BorderLayout.CENTER);

        JPanel inputPanel = new JPanel(new BorderLayout());
        inputPanel.setBorder(new CompoundBorder(
                new MatteBorder(1, 0, 0, 0, Utilities.BORDER_COLOR),
                Utilities.addPadding(12, 16, 12, 16)
        ));
        inputPanel.setBackground(Utilities.BG_SIDEPANEL_COLOR);

        JPanel inputBox = new JPanel(new BorderLayout(8, 0));
        inputBox.setBackground(Utilities.BG_INPUT_COLOR);
        inputBox.setBorder(Utilities.createInputBorder(4, 10, 4, 6));

        inputField = new JTextArea(2, 20);
        inputField.setBackground(Utilities.BG_INPUT_COLOR);
        inputField.setForeground(Utilities.TEXT_COLOR);
        inputField.setCaretColor(Utilities.TEXT_COLOR);
        inputField.setFont(Utilities.createFont(Font.PLAIN, 14));
        inputField.setLineWrap(true);
        inputField.setWrapStyleWord(true);
        inputField.setBorder(Utilities.addPadding(6, 4, 6, 4));

        // Enter sends the message; Shift+Enter inserts a newline
        InputMap inputMap = inputField.getInputMap(JComponent.WHEN_FOCUSED);
        ActionMap actionMap = inputField.getActionMap();
        inputMap.put(KeyStroke.getKeyStroke("ENTER"), "send-message");
        actionMap.put("send-message", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                sendCurrentMessage();
            }
        });
        inputMap.put(KeyStroke.getKeyStroke("shift ENTER"), "insert-newline");
        actionMap.put("insert-newline", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                inputField.insert("\n", inputField.getCaretPosition());
            }
        });

        JScrollPane inputScrollPane = new JScrollPane(inputField);
        inputScrollPane.setBorder(null);
        inputScrollPane.setBackground(Utilities.BG_INPUT_COLOR);
        inputScrollPane.getViewport().setBackground(Utilities.BG_INPUT_COLOR);
        inputScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        inputScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        inputScrollPane.setPreferredSize(new Dimension(0, 56));

        JButton sendButton = Utilities.createCircleSendButton();
        sendButton.addActionListener(e -> sendCurrentMessage());

        JPanel sendButtonWrapper = new JPanel(new BorderLayout());
        sendButtonWrapper.setOpaque(false);
        sendButtonWrapper.setBorder(Utilities.addPadding(0, 0, 2, 2));
        sendButtonWrapper.add(sendButton, BorderLayout.SOUTH);

        inputBox.add(inputScrollPane, BorderLayout.CENTER);
        inputBox.add(sendButtonWrapper, BorderLayout.EAST);

        inputPanel.add(inputBox, BorderLayout.CENTER);
        chatPanel.add(inputPanel, BorderLayout.SOUTH);

        add(chatPanel, BorderLayout.CENTER);
    }

    private void sendCurrentMessage() {
        String rawInput = inputField.getText();
        if (rawInput == null || rawInput.trim().isEmpty()) {
            return;
        }

        String messageText = rawInput.trim();
        inputField.setText("");
        inputField.requestFocusInWindow();

        CompletableFuture.runAsync(() -> myStompClient.sendMessage(new Message(username, messageText)));
    }

    private JPanel createChatMessageComponent(Message message) {
        boolean isSelf = username != null && username.equals(message.getUser());

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(Utilities.TRANSPARENT_COLOR);
        wrapper.setOpaque(false);
        wrapper.setBorder(Utilities.addPadding(4, 0, 4, 0));
        wrapper.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel bubble = new JPanel(new BorderLayout(0, 4));
        bubble.setBackground(isSelf ? Utilities.BG_MESSAGE_SELF_COLOR : Utilities.BG_MESSAGE_OTHER_COLOR);
        bubble.setBorder(Utilities.createInputBorder(10, 14, 10, 14));

        JPanel headerPanel = new JPanel(new BorderLayout(8, 0));
        headerPanel.setOpaque(false);

        String displayUser = isSelf ? message.getUser() + " (you)" : message.getUser();
        JLabel usernameLabel = Utilities.createLabel(
                displayUser,
                Font.BOLD,
                12,
                isSelf ? Utilities.ACCENT_COLOR : Utilities.TEXT_USER_COLOR
        );
        JLabel timeLabel = Utilities.createLabel(
                Utilities.getCurrentTimestamp(),
                Font.PLAIN,
                11,
                Utilities.TEXT_MUTED_COLOR
        );

        headerPanel.add(usernameLabel, BorderLayout.WEST);
        headerPanel.add(timeLabel, BorderLayout.EAST);

        JTextArea messageArea = Utilities.createWrappingMessageArea(message.getMessage());
        int maxBubbleWidth = 420;
        messageArea.setSize(new Dimension(maxBubbleWidth, Short.MAX_VALUE));
        Dimension textPref = messageArea.getPreferredSize();
        messageArea.setPreferredSize(new Dimension(Math.min(textPref.width, maxBubbleWidth), textPref.height));

        bubble.add(headerPanel, BorderLayout.NORTH);
        bubble.add(messageArea, BorderLayout.CENTER);

        wrapper.add(bubble, isSelf ? BorderLayout.EAST : BorderLayout.WEST);
        // Prevent BoxLayout from stretching message cards vertically or overlapping
        wrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, wrapper.getPreferredSize().height));
        return wrapper;
    }

    @Override
    public void onMessageRecieve(Message message) {
        SwingUtilities.invokeLater(() -> {
            messagePanel.add(createChatMessageComponent(message));
            messagePanel.revalidate();
            messagePanel.repaint();

            SwingUtilities.invokeLater(() -> {
                JScrollBar verticalBar = messagePanelScrollPane.getVerticalScrollBar();
                verticalBar.setValue(verticalBar.getMaximum());
            });
        });
    }

    @Override
    public void onActiveUsersUpdated(ArrayList<String> users) {
        SwingUtilities.invokeLater(() -> {
            if (connectedUsersPanel.getComponents().length >= 2) {
                connectedUsersPanel.remove(1);
            }

            JPanel userListPanel = new JPanel();
            userListPanel.setBackground(Utilities.TRANSPARENT_COLOR);
            userListPanel.setLayout(new BoxLayout(userListPanel, BoxLayout.Y_AXIS));
            userListPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

            for (String user : users) {
                boolean isSelf = username != null && username.equals(user);

                JPanel userRow = new JPanel(new BorderLayout(8, 0));
                userRow.setOpaque(false);
                userRow.setBorder(Utilities.addPadding(4, 0, 4, 0));
                userRow.setAlignmentX(Component.LEFT_ALIGNMENT);
                userRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

                JPanel leftGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
                leftGroup.setOpaque(false);

                JLabel statusDot = Utilities.createLabel("●", Font.PLAIN, 10, Utilities.ONLINE_DOT_COLOR);
                JLabel usernameLabel = Utilities.createLabel(
                        user,
                        isSelf ? Font.BOLD : Font.PLAIN,
                        14,
                        Utilities.TEXT_COLOR
                );

                leftGroup.add(statusDot);
                leftGroup.add(usernameLabel);
                userRow.add(leftGroup, BorderLayout.WEST);

                if (isSelf) {
                    JLabel youBadge = Utilities.createBadge("YOU", Utilities.ACCENT_COLOR, Utilities.TEXT_COLOR);
                    userRow.add(youBadge, BorderLayout.EAST);
                }

                userListPanel.add(userRow);
            }

            connectedUsersPanel.add(userListPanel);
            connectedUsersPanel.revalidate();
            connectedUsersPanel.repaint();
        });
    }
}
