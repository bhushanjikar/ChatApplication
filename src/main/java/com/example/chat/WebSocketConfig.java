package com.example.chat;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.*;

@Configuration
@EnableWebSocketMessageBroker // turns on STOMP messaging over WebSocket
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // The URL the browser connects to: ws://localhost:8080/ws?name=...
        registry.addEndpoint("/ws").setHandshakeHandler(new UserHandshakeHandler());
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        // Messages sent to /app/... go to your @MessageMapping methods
        registry.setApplicationDestinationPrefixes("/app");
        // Messages sent to /topic/... are delivered to all subscribers, /queue/... to one user
        registry.enableSimpleBroker("/topic", "/queue");
        // Prefix for user-specific destinations, e.g. /user/queue/private -> @SendToUser
        registry.setUserDestinationPrefix("/user");
    }
}
