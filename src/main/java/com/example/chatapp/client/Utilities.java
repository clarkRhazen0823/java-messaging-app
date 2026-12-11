package com.example.chatapp.client;

import javax.swing.border.EmptyBorder;
import java.awt.*;

public class Utilities {
    public static final Color TRANSPARENT_COLOR = new Color(0,0,0,0);
    public static final Color BG_CHATBOX_COLOR = Color.decode("#282C34");
    public static final Color BG_SIDEPANEL_COLOR = Color.decode("#202329");
    public static final Color TEXT_MESSAGE_COLOR = Color.decode("#FFFFFF");
    public static final Color TEXT_USER_COLOR = Color.decode("#909090");
    public static final Color TEXT_COLOR = Color.decode("#FFFFFF");

    public static EmptyBorder addPadding(int top, int left, int bottom, int right){
        return new EmptyBorder(top, left, bottom, right);
    }

}
