package com.ping.auth.jwt;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Base64;

import com.ping.auth.config.AuthProperties;
import com.ping.auth.exception.TokenException;
import com.ping.auth.model.AuthPrincipal;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtTokenServiceTest {

    private static final String SECRET = Base64.getEncoder().encodeToString(
            "ping-auth-test-secret-key-with-at-least-32-bytes".getBytes());

    @Test
    void issueAndVerifyToken() {
        JwtTokenService service = newService("2026-01-01T00:00:00Z");
        AuthPrincipal principal = new AuthPrincipal("42", 1L);

        String token = service.issue(principal);
        AuthPrincipal verified = service.verify(token);

        assertThat(verified).isEqualTo(principal);
        var claims = Jwts.parser()
                .verifyWith(io.jsonwebtoken.security.Keys.hmacShaKeyFor(Base64.getDecoder().decode(SECRET)))
                .clock(() -> java.util.Date.from(Instant.parse("2026-01-01T00:00:00Z")))
                .build()
                .parseSignedClaims(token)
                .getPayload();
        assertThat(claims.containsKey("authorities")).isFalse();
        assertThat(claims.get("tv", Number.class).longValue()).isEqualTo(1L);
    }

    @Test
    void rejectTamperedToken() {
        JwtTokenService service = newService("2026-01-01T00:00:00Z");
        String token = service.issue(new AuthPrincipal("42", 1L));
        String tampered = token.substring(0, token.length() - 2) + "aa";

        assertThatThrownBy(() -> service.verify(tampered))
                .isInstanceOf(TokenException.class);
    }

    @Test
    void rejectExpiredToken() {
        JwtTokenService issuingService = newService("2026-01-01T00:00:00Z");
        String token = issuingService.issue(new AuthPrincipal("42", 1L));
        JwtTokenService verifyingService = newService("2026-01-01T03:00:00Z");

        assertThatThrownBy(() -> verifyingService.verify(token))
                .isInstanceOf(TokenException.class);
    }

    @Test
    void rejectTokenIssuedByAnotherIssuer() {
        JwtTokenService service = newService("2026-01-01T00:00:00Z");
        AuthProperties properties = properties();
        properties.setIssuer("another-issuer");
        JwtTokenService otherService = new JwtTokenService(properties,
                Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC));

        String token = service.issue(new AuthPrincipal("42", 1L));

        assertThatThrownBy(() -> otherService.verify(token))
                .isInstanceOf(TokenException.class);
    }

    @Test
    void verifyWithoutTokenVersion() {
        JwtTokenService service = newService("2026-01-01T00:00:00Z");
        AuthPrincipal principal = new AuthPrincipal("42", null);

        assertThat(service.verify(service.issue(principal))).isEqualTo(principal);
    }

    private static JwtTokenService newService(String instant) {
        return new JwtTokenService(properties(),
                Clock.fixed(Instant.parse(instant), ZoneOffset.UTC));
    }

    private static AuthProperties properties() {
        AuthProperties properties = new AuthProperties();
        properties.setIssuer("ping-auth");
        properties.setTokenTtl(Duration.ofHours(2));
        properties.setSecret(SECRET);
        return properties;
    }
}
