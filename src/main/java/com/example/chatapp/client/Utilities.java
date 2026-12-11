package com.example.chatapp.client;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class Utilities {
    public static final Color TRANSPARENT_COLOR = new Color(0, 0, 0, 0);
    public static final Color BG_CHATPANEL_COLOR = Color.decode("#202329");
    public static final Color BG_SIDEPANEL_COLOR = Color.decode("#282C34");
    public static final Color BG_INPUT_COLOR = Color.decode("#282C34");
    public static final Color BG_MESSAGE_SELF_COLOR = Color.decode("#323846");
    public static final Color BG_MESSAGE_OTHER_COLOR = Color.decode("#21252B");
    public static final Color ACCENT_COLOR = Color.decode("#4C8BF5");
    public static final Color ACCENT_HOVER_COLOR = Color.decode("#3B78E7");
    public static final Color BORDER_COLOR = Color.decode("#343A46");
    public static final Color ONLINE_DOT_COLOR = Color.decode("#3BA55D");

    public static final Color TEXT_MESSAGE_COLOR = Color.decode("#FFFFFF");
    public static final Color TEXT_INPUT_COLOR = Color.decode("#FFFFFF");
    public static final Color TEXT_USER_COLOR = Color.decode("#909090");
    public static final Color TEXT_MUTED_COLOR = Color.decode("#7A8291");
    public static final Color TEXT_COLOR = Color.decode("#FFFFFF");

    public static final String FONT_FAMILY = "Inter";
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    public static EmptyBorder addPadding(int top, int left, int bottom, int right) {
        return new EmptyBorder(top, left, bottom, right);
    }

    public static Font createFont(int style, int size) {
        return new Font(FONT_FAMILY, style, size);
    }

    public static JLabel createLabel(String text, int style, int size, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(createFont(style, size));
        label.setForeground(color);
        return label;
    }

    public static Border createInputBorder(int top, int left, int bottom, int right) {
        return new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                addPadding(top, left, bottom, right)
        );
    }

    public static JButton createPrimaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(createFont(Font.BOLD, 14));
        button.setForeground(TEXT_COLOR);
        button.setBackground(ACCENT_COLOR);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(addPadding(10, 20, 10, 20));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(ACCENT_HOVER_COLOR);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(ACCENT_COLOR);
            }
        });

        return button;
    }

    public static JButton createCircleSendButton() {
        JButton button = new JButton() {
            private boolean hovered = false;

            {
                setContentAreaFilled(false);
                setBorderPainted(false);
                setFocusPainted(false);
                setOpaque(false);
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                Dimension buttonSize = new Dimension(26, 26);
                setPreferredSize(buttonSize);
                setMinimumSize(buttonSize);
                setMaximumSize(buttonSize);
                setToolTipText("Send message");
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        hovered = true;
                        repaint();
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        hovered = false;
                        repaint();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int size = Math.min(getWidth(), getHeight());
                g2.setColor(hovered ? ACCENT_HOVER_COLOR : ACCENT_COLOR);
                g2.fillOval(0, 0, size, size);

                // Draw crisp arrow-up icon
                g2.setColor(TEXT_COLOR);
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int cx = size / 2;
                int cy = size / 2;
                int arrowHalf = 4;
                g2.drawLine(cx, cy - 4, cx, cy + 4);
                g2.drawLine(cx, cy - 4, cx - arrowHalf, cy);
                g2.drawLine(cx, cy - 4, cx + arrowHalf, cy);

                g2.dispose();
            }
        };
        return button;
    }

    public static JTextArea createWrappingMessageArea(String text) {
        JTextArea area = new JTextArea(text);
        area.setFont(createFont(Font.PLAIN, 15));
        area.setForeground(TEXT_MESSAGE_COLOR);
        area.setBackground(TRANSPARENT_COLOR);
        area.setOpaque(false);
        area.setEditable(false);
        area.setFocusable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(null);
        return area;
    }

    public static String getCurrentTimestamp() {
        return LocalTime.now().format(TIME_FORMATTER);
    }

    public static JLabel createBadge(String text, Color bg, Color fg) {
        JLabel badge = new JLabel(text);
        badge.setFont(createFont(Font.BOLD, 10));
        badge.setForeground(fg);
        badge.setBackground(bg);
        badge.setOpaque(true);
        badge.setBorder(addPadding(2, 6, 2, 6));
        return badge;
    }
}
