package com.example.chat;

import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

import java.time.Instant;

@Controller
public class ChatController {

    @MessageMapping("/chat/{roomId}")        // receives from /app/chat/{roomId}
    @SendTo("/topic/rooms/{roomId}")         // broadcasts to everyone in that room
    public ChatMessage send(@DestinationVariable String roomId, ChatMessage message) {
        // Timestamp is always set by the server, never trusted from the client
        return new ChatMessage(ChatMessage.MessageType.CHAT, message.sender(), message.content(), Instant.now());
    }

    @MessageMapping("/addUser/{roomId}")     // receives from /app/addUser/{roomId}, sent once on joining a room
    @SendTo("/topic/rooms/{roomId}")
    public ChatMessage addUser(@DestinationVariable String roomId, ChatMessage message) {
        return new ChatMessage(ChatMessage.MessageType.JOIN, message.sender(), null, Instant.now());
    }
}
