package com.ping.auth.jwt;

import java.util.Optional;
import java.util.Set;

import com.ping.auth.exception.TokenException;
import com.ping.auth.model.AuthPrincipal;
import com.ping.auth.core.TokenService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtTokenValidatorTest {

    @BeforeEach
    void clearContextBefore() {
        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void putsUserDetailsIntoSecurityContext() {
        UserDetails userDetails = User.withUsername("alice")
                .password("{bcrypt}hash")
                .authorities("PERM_USER_READ", "ROLE_READER")
                .build();
        JwtTokenValidator validator = new JwtTokenValidator(
                fixedTokenService("1", 1L),
                userId -> {
                    assertThat(userId).isEqualTo(1L);
                    return Optional.of(new AuthPrincipal("alice", 1L));
                },
                userId -> Set.of("PERM_USER_READ", "ROLE_READER"),
                username -> "alice".equals(username) ? userDetails : null);

        validator.authenticate("token");

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        assertThat(authentication).isNotNull();
        assertThat(authentication.getPrincipal()).isSameAs(userDetails);
        assertThat(authentication.getName()).isEqualTo("alice");
        assertThat(authentication.getAuthorities()).extracting(Object::toString)
                .containsExactlyInAnyOrder("PERM_USER_READ", "ROLE_READER");
    }

    @Test
    void rejectsTokenWhenUserDetailsMissing() {
        JwtTokenValidator validator = new JwtTokenValidator(
                fixedTokenService("1", 1L),
                userId -> Optional.of(new AuthPrincipal("alice", 1L)),
                userId -> Set.of("PERM_USER_READ"),
                username -> null);

        assertThatThrownBy(() -> validator.authenticate("token"))
                .isInstanceOf(TokenException.class);
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    private static TokenService fixedTokenService(String subject, Long tokenVersion) {
        return new TokenService() {
            @Override
            public String issue(AuthPrincipal principal) {
                throw new UnsupportedOperationException();
            }

            @Override
            public AuthPrincipal verify(String token) {
                return new AuthPrincipal(subject, tokenVersion);
            }
        };
    }
}
