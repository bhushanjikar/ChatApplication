package com.example.chat;

import java.security.Principal;

// Identifies a connected user so Spring can route /user/** destinations (e.g. private messages)
public record StompPrincipal(String name) implements Principal {

    @Override
    public String getName() {
        return name;
    }
}
