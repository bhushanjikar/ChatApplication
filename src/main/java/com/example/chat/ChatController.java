package com.example.chat;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

import java.time.Instant;

@Controller
public class ChatController {

    @MessageMapping("/chat")     // receives from /app/chat
    @SendTo("/topic/messages")   // broadcasts the return value
    public ChatMessage send(ChatMessage message) {
        // Timestamp is always set by the server, never trusted from the client
        return new ChatMessage(ChatMessage.MessageType.CHAT, message.sender(), message.content(), Instant.now());
    }

    @MessageMapping("/addUser")  // receives from /app/addUser, sent once on connect
    @SendTo("/topic/messages")
    public ChatMessage addUser(ChatMessage message) {
        return new ChatMessage(ChatMessage.MessageType.JOIN, message.sender(), null, Instant.now());
    }
}
