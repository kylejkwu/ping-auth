package com.ping.auth.model;

import java.time.Instant;

public record AuthResult(AuthPrincipal principal, String accessToken, Instant expiresAt) {
}
