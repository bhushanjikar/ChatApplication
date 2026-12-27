package com.example.chat;

import java.time.Instant;

// The JSON exchanged between browser and server
public record ChatMessage(String sender, String content, Instant timestamp) {
}
