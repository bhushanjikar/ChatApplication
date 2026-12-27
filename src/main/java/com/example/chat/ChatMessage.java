package com.example.chat;

// The JSON exchanged between browser and server
public record ChatMessage(String sender, String content) {
}
