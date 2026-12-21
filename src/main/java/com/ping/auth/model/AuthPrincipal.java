package com.ping.auth.model;

import java.util.Objects;
import java.util.Set;

public record AuthPrincipal(String subject, Set<String> authorities) {

    public AuthPrincipal {
        Objects.requireNonNull(subject, "subject must not be null");
        authorities = authorities == null ? Set.of() : Set.copyOf(authorities);
    }
}
