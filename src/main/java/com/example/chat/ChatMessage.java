package com.example.chat;

import java.time.Instant;

// The JSON exchanged between browser and server
public record ChatMessage(MessageType type, String sender, String content, Instant timestamp) {

    public enum MessageType {
        CHAT, JOIN
    }
}
