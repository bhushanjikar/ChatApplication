package com.example.chat;

import org.springframework.http.server.ServerHttpRequest;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.support.DefaultHandshakeHandler;
import org.springframework.web.util.UriComponentsBuilder;

import java.security.Principal;
import java.util.Map;
import java.util.UUID;

// Assigns each session a Principal from the ?name= query param, so /user/** destinations
// (private messages) can be routed to a specific connected user.
public class UserHandshakeHandler extends DefaultHandshakeHandler {

    @Override
    protected Principal determineUser(ServerHttpRequest request, WebSocketHandler wsHandler,
                                       Map<String, Object> attributes) {
        String name = UriComponentsBuilder.fromUri(request.getURI()).build()
                .getQueryParams().getFirst("name");
        if (name == null || name.isBlank()) {
            name = "guest-" + UUID.randomUUID();
        }
        return new StompPrincipal(name);
    }
}
