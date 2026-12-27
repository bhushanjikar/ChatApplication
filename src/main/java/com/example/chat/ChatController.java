package com.example.chat;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

@Controller
public class ChatController {

    @MessageMapping("/chat")     // receives from /app/chat
    @SendTo("/topic/messages")   // broadcasts the return value
    public ChatMessage send(ChatMessage message) {
        return message;
    }
}
