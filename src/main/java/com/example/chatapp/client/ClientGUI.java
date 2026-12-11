package com.example.chatapp.client;

import com.example.chatapp.Message;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.concurrent.*;

public class ClientGUI extends JFrame implements MessageListener {
    private JPanel connectedUsersPanel, messagePanel, inputPanel;
    private MyStompClient myStompClient;
    private String username;
    private JScrollPane messagePanelScrollPane, inputScrollPane;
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
        messagePanelScrollPane.getViewport().addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                updateResponsiveLayout();
            }
        });
        chatPanel.add(messagePanelScrollPane, BorderLayout.CENTER);

        inputPanel = new JPanel(new BorderLayout());
        inputPanel.setBorder(Utilities.addPadding(12, 16, 12, 16));
        inputPanel.setBackground(Utilities.BG_CHATPANEL_COLOR);

        JPanel inputBox = new JPanel(new BorderLayout(8, 0));
        inputBox.setBackground(Utilities.BG_INPUT_COLOR);
        inputBox.setBorder(Utilities.createInputBorder(4, 10, 4, 6));

        inputField = new JTextArea(1, 20);
        inputField.setBackground(Utilities.BG_INPUT_COLOR);
        inputField.setForeground(Utilities.TEXT_INPUT_COLOR);
        inputField.setCaretColor(Utilities.TEXT_INPUT_COLOR);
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

        inputScrollPane = new JScrollPane(inputField);
        inputScrollPane.setBorder(null);
        inputScrollPane.setBackground(Utilities.BG_INPUT_COLOR);
        inputScrollPane.getViewport().setBackground(Utilities.BG_INPUT_COLOR);
        inputScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        inputScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        inputField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                SwingUtilities.invokeLater(ClientGUI.this::updateInputHeight);
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                SwingUtilities.invokeLater(ClientGUI.this::updateInputHeight);
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                SwingUtilities.invokeLater(ClientGUI.this::updateInputHeight);
            }
        });
        updateInputHeight();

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

        bubble.add(headerPanel, BorderLayout.NORTH);
        bubble.add(messageArea, BorderLayout.CENTER);

        wrapper.add(bubble, isSelf ? BorderLayout.EAST : BorderLayout.WEST);
        wrapper.putClientProperty("messageArea", messageArea);
        layoutMessageBubble(wrapper, messageArea, getMaxBubbleWidth());
        return wrapper;
    }

    private int getHorizontalChatPadding() {
        int extraMargin = getWidth() > 800 ? Math.min(120, (getWidth() - 800) / 4) : 0;
        return 16 + extraMargin;
    }

    private int getMaxBubbleWidth() {
        int viewportWidth = messagePanelScrollPane != null
                ? messagePanelScrollPane.getViewport().getWidth()
                : 0;
        if (viewportWidth <= 0) {
            viewportWidth = Math.max(400, getWidth() - connectedUsersPanel.getPreferredSize().width);
        }
        int horizontalPadding = getHorizontalChatPadding() * 2;
        return Math.max(180, (int) ((viewportWidth - horizontalPadding - 32) * 0.72));
    }

    private void layoutMessageBubble(JPanel wrapper, JTextArea messageArea, int maxBubbleWidth) {
        messageArea.setPreferredSize(null);
        messageArea.setSize(new Dimension(maxBubbleWidth, Short.MAX_VALUE));
        Dimension textPref = messageArea.getPreferredSize();
        messageArea.setPreferredSize(new Dimension(Math.min(textPref.width, maxBubbleWidth), textPref.height));
        wrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, wrapper.getPreferredSize().height));
    }

    private void updateResponsiveLayout() {
        int sidebarWidth = Math.max(150, Math.min(240, (int) (getWidth() * 0.22)));
        if (connectedUsersPanel.getPreferredSize().width != sidebarWidth) {
            connectedUsersPanel.setPreferredSize(new Dimension(sidebarWidth, getHeight()));
            connectedUsersPanel.revalidate();
        }

        int horizontalPadding = getHorizontalChatPadding();
        messagePanel.setBorder(Utilities.addPadding(12, horizontalPadding, 12, horizontalPadding));
        if (inputPanel != null) {
            inputPanel.setBorder(Utilities.addPadding(12, horizontalPadding, 12, horizontalPadding));
            inputPanel.revalidate();
        }

        int maxBubbleWidth = getMaxBubbleWidth();
        for (Component comp : messagePanel.getComponents()) {
            if (comp instanceof JPanel wrapper) {
                Object prop = wrapper.getClientProperty("messageArea");
                if (prop instanceof JTextArea messageArea) {
                    layoutMessageBubble(wrapper, messageArea, maxBubbleWidth);
                }
            }
        }
        messagePanel.revalidate();
        messagePanel.repaint();
        updateInputHeight();
    }

    private void updateInputHeight() {
        if (inputField == null || inputScrollPane == null) {
            return;
        }
        int lineHeight = inputField.getFontMetrics(inputField.getFont()).getHeight();
        Insets insets = inputField.getInsets();
        int padding = insets.top + insets.bottom;
        int minHeight = lineHeight + padding;
        int maxHeight = (lineHeight * 3) + padding;

        int preferredHeight = inputField.getPreferredSize().height;
        int targetHeight = Math.max(minHeight, Math.min(maxHeight, preferredHeight));

        if (inputScrollPane.getPreferredSize().height != targetHeight) {
            inputScrollPane.setPreferredSize(new Dimension(0, targetHeight));
            inputScrollPane.revalidate();
            if (inputScrollPane.getParent() != null) {
                inputScrollPane.getParent().revalidate();
            }
        }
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
                userRow.setOpaque(isSelf);
                if (isSelf) {
                    userRow.setBackground(Utilities.BG_MESSAGE_SELF_COLOR);
                }
                userRow.setBorder(Utilities.addPadding(6, 8, 6, 8));
                userRow.setAlignmentX(Component.LEFT_ALIGNMENT);
                userRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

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

                userListPanel.add(userRow);
            }

            connectedUsersPanel.add(userListPanel);
            connectedUsersPanel.revalidate();
            connectedUsersPanel.repaint();
        });
    }
}
