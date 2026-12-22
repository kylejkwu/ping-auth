package com.ping.auth.model;

import java.util.List;
import java.util.Set;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class AuthPrincipalTest {

    @Test
    void rejectsNullSubject() {
        assertThatNullPointerException()
                .isThrownBy(() -> new AuthPrincipal(null, Set.of("PERM_USER_READ")))
                .withMessage("subject must not be null");
    }

    @Test
    void normalizesNullAuthoritiesToEmptySet() {
        AuthPrincipal principal = new AuthPrincipal("alice", null);

        assertThat(principal.subject()).isEqualTo("alice");
        assertThat(principal.authorities()).isEmpty();
        assertThat(principal.grantedAuthorities()).isEmpty();
    }

    @Test
    void mapsAuthoritiesToGrantedAuthorities() {
        AuthPrincipal principal = new AuthPrincipal("alice", Set.of("ROLE_ADMIN", "PERM_USER_READ"));

        assertThat(principal.grantedAuthorities())
                .extracting(Object::toString)
                .containsExactlyInAnyOrder("ROLE_ADMIN", "PERM_USER_READ");
    }

    @Test
    void buildsPrincipalFromTokenClaims() {
        Claims claims = Jwts.claims()
                .subject("42")
                .add("authorities", List.of("ROLE_ADMIN", "PERM_USER_READ"))
                .build();

        AuthPrincipal principal = AuthPrincipal.fromClaims(claims, "authorities");

        assertThat(principal.subject()).isEqualTo("42");
        assertThat(principal.authorities()).containsExactlyInAnyOrder("ROLE_ADMIN", "PERM_USER_READ");
    }

    @Test
    void buildsPrincipalWithoutAuthoritiesClaim() {
        Claims claims = Jwts.claims().subject("42").build();

        AuthPrincipal principal = AuthPrincipal.fromClaims(claims, "authorities");

        assertThat(principal.subject()).isEqualTo("42");
        assertThat(principal.authorities()).isEmpty();
    }
}
