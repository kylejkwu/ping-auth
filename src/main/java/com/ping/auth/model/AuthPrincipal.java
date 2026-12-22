package com.ping.auth.model;

import java.util.Objects;
import java.util.Set;

public record AuthPrincipal(String subject, Long tokenVersion) {

    public AuthPrincipal {
        Objects.requireNonNull(subject, "subject must not be null");
    }
}
