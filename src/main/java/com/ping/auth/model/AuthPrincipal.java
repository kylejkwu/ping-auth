package com.ping.auth.model;

import java.util.Collection;
import java.util.stream.Collectors;
import java.util.Objects;
import java.util.Set;
import io.jsonwebtoken.Claims;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

public record AuthPrincipal(String subject, Set<String> authorities) {

    public AuthPrincipal {
        Objects.requireNonNull(subject, "subject must not be null");
        authorities = authorities == null ? Set.of() : Set.copyOf(authorities);
    }

    public Collection<GrantedAuthority> grantedAuthorities() {
        return authorities.stream()
                .map(SimpleGrantedAuthority::new)
                .map(GrantedAuthority.class::cast)
                .toList();
    }

    public static AuthPrincipal fromClaims(Claims claims, String authoritiesClaim) {
        Object value = claims.get(authoritiesClaim);
        Set<String> authorities;
        if (value instanceof Collection<?> collection) {
            authorities = collection.stream()
                    .map(String::valueOf)
                    .collect(Collectors.toUnmodifiableSet());
        } else {
            authorities = Set.of();
        }
        return new AuthPrincipal(claims.getSubject(), authorities);
    }
}
