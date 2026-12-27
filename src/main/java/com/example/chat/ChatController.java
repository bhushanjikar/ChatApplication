package com.example.chat;

import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.time.Instant;

@Controller
public class ChatController {

    @MessageMapping("/chat/{roomId}")        // receives from /app/chat/{roomId}
    @SendTo("/topic/rooms/{roomId}")         // broadcasts to everyone in that room
    public ChatMessage send(@DestinationVariable String roomId, ChatMessage message) {
        // Timestamp is always set by the server, never trusted from the client
        return new ChatMessage(ChatMessage.MessageType.CHAT, message.sender(), null, message.content(), Instant.now());
    }

    @MessageMapping("/addUser/{roomId}")     // receives from /app/addUser/{roomId}, sent once on joining a room
    @SendTo("/topic/rooms/{roomId}")
    public ChatMessage addUser(@DestinationVariable String roomId, ChatMessage message) {
        return new ChatMessage(ChatMessage.MessageType.JOIN, message.sender(), null, null, Instant.now());
    }

    @MessageMapping("/private")              // receives from /app/private
    @SendToUser("/queue/private")             // delivered only to message.to()'s private queue
    public ChatMessage sendPrivate(@Payload ChatMessage message, Principal principal,
                                    SimpMessageHeaderAccessor headerAccessor) {
        // The sender identity comes from the handshake principal, never trusted from the client
        String sender = principal.getName();
        // Redirect the @SendToUser destination to the recipient instead of the sender
        headerAccessor.setUser(new StompPrincipal(message.to()));
        return new ChatMessage(ChatMessage.MessageType.PRIVATE, sender, message.to(), message.content(), Instant.now());
    }
}
