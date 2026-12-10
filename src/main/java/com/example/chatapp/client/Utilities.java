package com.example.chatapp.client;

import javax.swing.border.EmptyBorder;
import java.awt.*;

public class Utilities {
    public static final Color TRANSPARENT_COLOR = new Color(0,0,0,0);
    public static final Color PRIMARY_COLOR = Color.decode("#DDDDDD");
    public static final Color SECONDARY_COLOR = Color.decode("#F3F3F3");
    public static final Color TEXT_COLOR = Color.decode("#000000");

    public static EmptyBorder addPadding(int top, int left, int bottom, int right){
        return new EmptyBorder(top, left, bottom, right);
    }
}
