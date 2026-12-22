package com.ping.auth.jwt;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import javax.crypto.SecretKey;

import com.ping.auth.config.AuthProperties;
import com.ping.auth.core.TokenService;
import com.ping.auth.exception.TokenException;
import com.ping.auth.model.AuthPrincipal;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

/**
 * Default JJWT-based implementation of {@link TokenService}.
 */
public class JwtTokenService implements TokenService {

    private final AuthProperties properties;
    private final SecretKey signingKey;
    private final Clock clock;

    public JwtTokenService(AuthProperties properties) {
        this(properties, Clock.systemUTC());
    }

    JwtTokenService(AuthProperties properties, Clock clock) {
        this.properties = properties;
        this.clock = clock;
        this.signingKey = resolveSigningKey(properties.getSecret());
    }

    @Override
    public String issue(AuthPrincipal principal) {
        try {
            Instant now = clock.instant();
            Instant expiresAt = now.plus(properties.getTokenTtl());
            var builder = Jwts.builder()
                    .issuer(properties.getIssuer())
                    .subject(principal.subject())
                    .issuedAt(Date.from(now))
                    .expiration(Date.from(expiresAt))
                    .signWith(signingKey);
            if (principal.tokenVersion() != null) {
                builder.claim("tv", principal.tokenVersion());
            }
            return builder.compact();
        } catch (RuntimeException ex) {
            throw new TokenException("Unable to issue authentication token", ex);
        }
    }

    @Override
    public AuthPrincipal verify(String token) {
        try {
            var claims = Jwts.parser()
                    .verifyWith(signingKey)
                    .clock(() -> Date.from(clock.instant()))
                    .requireIssuer(properties.getIssuer())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            Object tokenVersion = claims.get("tv");
            Long version = tokenVersion instanceof Number number ? number.longValue() : null;
            return new AuthPrincipal(claims.getSubject(), version);
        } catch (JwtException | IllegalArgumentException ex) {
            throw new TokenException("Invalid authentication token", ex);
        }
    }

    private static SecretKey resolveSigningKey(String secret) {
        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException("ping.auth.secret must be configured");
        }
        try {
            return Keys.hmacShaKeyFor(Base64.getDecoder().decode(secret));
        } catch (IllegalArgumentException ex) {
            return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        }
    }
}
