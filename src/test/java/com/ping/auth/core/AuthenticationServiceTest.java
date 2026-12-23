package com.ping.auth.core;

import java.util.Optional;

import com.ping.auth.exception.AuthException;
import com.ping.auth.model.AuthRequest;
import com.ping.auth.model.AuthResult;
import com.ping.auth.model.AuthPrincipal;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AuthenticationServiceTest {

    private final PasswordEncoder passwordEncoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
    private final TokenService tokenService = new TokenService() {
        @Override
        public String issue(AuthPrincipal principal) {
            return "token-for-" + principal.subject();
        }

        @Override
        public AuthPrincipal verify(String token) {
            throw new UnsupportedOperationException();
        }
    };

    @Test
    void loginReturnsTokenForMatchingCredentials() {
        String encodedPassword = passwordEncoder.encode("secret");
        UserDetails user = User.withUsername("1")
                .password(encodedPassword)
                .disabled(false)
                .authorities("ROLE_READER")
                .build();
        AuthenticationService service = new SpringSecurityAuthenticationService(
                username -> "1".equals(username) ? user : null,
                passwordEncoder,
                tokenService);

        AuthResult result = service.authenticate(new AuthRequest("1", "secret".toCharArray()));

        assertThat(result.principal().subject()).isEqualTo("1");
        assertThat(result.principal().tokenVersion()).isNull();
        assertThat(result.accessToken()).isEqualTo("token-for-1");
    }

    @Test
    void loginUsesHostUserIdWhenRegistrationStoreProvided() {
        UserDetails user = User.withUsername("alice")
                .password(passwordEncoder.encode("secret"))
                .build();
        AuthenticationService service = new SpringSecurityAuthenticationService(
                username -> user,
                passwordEncoder,
                tokenService,
                new StubRegistrationStore(Optional.of("42")));

        AuthResult result = service.authenticate(new AuthRequest("alice", "secret".toCharArray()));

        assertThat(result.principal().subject()).isEqualTo("42");
        assertThat(result.accessToken()).isEqualTo("token-for-42");
    }

    @Test
    void loginRejectsWrongPassword() {
        UserDetails user = User.withUsername("alice")
                .password(passwordEncoder.encode("secret"))
                .build();
        AuthenticationService service = new SpringSecurityAuthenticationService(
                username -> user, passwordEncoder, tokenService);

        assertThatThrownBy(() -> service.authenticate(new AuthRequest("alice", "wrong".toCharArray())))
                .isInstanceOf(AuthException.class);
    }

    @Test
    void loginRejectsDisabledUser() {
        UserDetails user = User.withUsername("alice")
                .password(passwordEncoder.encode("secret"))
                .disabled(true)
                .build();
        AuthenticationService service = new SpringSecurityAuthenticationService(
                username -> user, passwordEncoder, tokenService);

        assertThatThrownBy(() -> service.authenticate(new AuthRequest("alice", "secret".toCharArray())))
                .isInstanceOf(AuthException.class);
    }

    @Test
    void loginRejectsUnknownUser() {
        AuthenticationService service = new SpringSecurityAuthenticationService(
                username -> {
                    throw new org.springframework.security.core.userdetails.UsernameNotFoundException("User not found");
                }, passwordEncoder, tokenService);

        assertThatThrownBy(() -> service.authenticate(new AuthRequest("missing", "secret".toCharArray())))
                .isInstanceOf(AuthException.class);
    }

    @Test
    void loginRequiresCredentials() {
        UserDetails user = User.withUsername("alice")
                .password(passwordEncoder.encode("secret"))
                .build();
        AuthenticationService service = new SpringSecurityAuthenticationService(
                username -> user, passwordEncoder, tokenService);

        assertThatThrownBy(() -> service.authenticate(new AuthRequest("alice", null)))
                .isInstanceOf(AuthException.class);
    }

    @Test
    void registerHashesPasswordBeforeSaving() {
        StubRegistrationStore store = new StubRegistrationStore();
        RegistrationService service = new SpringSecurityRegistrationService(store, passwordEncoder);

        AuthPrincipal principal = service.register(new AuthRequest("alice", "secret".toCharArray()));

        assertThat(principal.subject()).isEqualTo("alice");
        assertThat(store.savedPasswordHash).startsWith("{bcrypt}");
        assertThat(passwordEncoder.matches("secret", store.savedPasswordHash)).isTrue();
        assertThat(store.savedPasswordHash).doesNotContain("secret");
    }

    @Test
    void registerRejectsExistingUsername() {
        StubRegistrationStore store = new StubRegistrationStore(Optional.of("42"));
        RegistrationService service = new SpringSecurityRegistrationService(store, passwordEncoder);

        assertThatThrownBy(() -> service.register(new AuthRequest("alice", "secret".toCharArray())))
                .isInstanceOf(AuthException.class);
        assertThat(store.savedPasswordHash).isNull();
    }

    @Test
    void registerRequiresNonBlankUsernameAndCredentials() {
        RegistrationService service = new SpringSecurityRegistrationService(new StubRegistrationStore(), passwordEncoder);

        assertThatThrownBy(() -> service.register(new AuthRequest(" ", "secret".toCharArray())))
                .isInstanceOf(AuthException.class);
        assertThatThrownBy(() -> service.register(new AuthRequest("alice", null)))
                .isInstanceOf(AuthException.class);
        assertThatThrownBy(() -> service.register(new AuthRequest("alice", new char[0])))
                .isInstanceOf(AuthException.class);
    }

    private static class StubRegistrationStore implements RegistrationStore {

        private final Optional<String> existingUserId;
        String savedUsername;
        String savedPasswordHash;

        StubRegistrationStore() {
            this(Optional.empty());
        }

        StubRegistrationStore(Optional<String> existingUserId) {
            this.existingUserId = existingUserId;
        }

        @Override
        public Optional<String> findUserIdByUsername(String username) {
            return existingUserId;
        }

        @Override
        public void insertUser(String username, String passwordHash) {
            savedUsername = username;
            savedPasswordHash = passwordHash;
        }
    }
}
