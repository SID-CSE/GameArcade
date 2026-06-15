package com.example.gamearcade;
public class Message {
    private final String text;
    private final boolean isUser; // true for user, false for AI

    public Message(String text, boolean isUser) {
        this.text = text;
        this.isUser = isUser;
    }

    public String getText() {
        return text;
    }

    public boolean isUser() {
        return isUser;
    }
}