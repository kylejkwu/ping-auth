package com.ping.auth.config;

import java.util.List;
import java.util.Optional;

import com.ping.auth.core.AuthenticationService;
import com.ping.auth.core.GrantedAuthoritiesResolver;
import com.ping.auth.core.RegistrationService;
import com.ping.auth.core.RegistrationStore;
import com.ping.auth.core.UserLookupService;
import com.ping.auth.core.TokenService;
import com.ping.auth.jwt.JwtTokenValidator;
import com.ping.auth.model.AuthRequest;
import com.ping.auth.mybatis.AuthUserStore;
import com.ping.auth.mybatis.StoredUser;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.security.core.userdetails.UserDetailsService;

import static org.assertj.core.api.Assertions.assertThat;

class AuthUserStoreAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withPropertyValues("ping.auth.secret=bXktc2VjcmV0LWtleS13aXRoLWF0LWxlYXN0LTMyLWJ5dGVz")
            .withBean(AuthUserStore.class, StubAuthUserStore::new)
            .withConfiguration(AutoConfigurations.of(
                    SecurityAutoConfiguration.class,
                    AuthAutoConfiguration.class,
                    AuthUserStoreAutoConfiguration.class));

    @Test
    void derivesAllAuthBeansFromOneHostStore() {
        contextRunner.run(context -> {
            assertThat(context).hasSingleBean(AuthUserStore.class);
            assertThat(context).hasSingleBean(UserDetailsService.class);
            assertThat(context).hasSingleBean(UserLookupService.class);
            assertThat(context).hasSingleBean(GrantedAuthoritiesResolver.class);
            assertThat(context).hasSingleBean(AuthenticationService.class);
            assertThat(context).hasSingleBean(RegistrationService.class);

            UserDetailsService userDetailsService = context.getBean(UserDetailsService.class);
            assertThat(userDetailsService.loadUserByUsername("alice").getUsername()).isEqualTo("7");
            assertThat(userDetailsService.loadUserByUsername("7").getUsername()).isEqualTo("7");
            assertThat(context.getBean(AuthUserStore.class).findAuthUserByUsername("alice")).isPresent();
            assertThat(context.getBean(RegistrationStore.class).findUserIdByUsername("alice")).contains("7");
            assertThat(context.getBean(UserLookupService.class).findUserById(7L))
                    .contains(new com.ping.auth.model.AuthPrincipal("7", 1L));
            assertThat(context.getBean(GrantedAuthoritiesResolver.class).resolveAuthorities(7L))
                    .containsExactlyInAnyOrder("PERM_USER_READ", "ROLE_READER");

            String token = context.getBean(AuthenticationService.class)
                    .authenticate(new AuthRequest("alice", "secret".toCharArray()))
                    .accessToken();
            assertThat(context.getBean(TokenService.class).verify(token).subject())
                    .isEqualTo("7");
            context.getBean(JwtTokenValidator.class).authenticate(token);

            context.getBean(RegistrationService.class)
                    .register(new AuthRequest("bob", "secret".toCharArray()));
            assertThat(context.getBean(AuthUserStore.class).findAuthUserByUsername("bob"))
                    .isPresent();
            assertThat(context.getBean(RegistrationStore.class).findUserIdByUsername("bob"))
                    .contains("9");
        });
    }

    private static class StubAuthUserStore implements AuthUserStore {

        private final java.util.Map<String, StoredUser> users = new java.util.HashMap<>();

        StubAuthUserStore() {
            users.put("alice", new StoredUser(7L, "alice", "{noop}secret", true, 1L));
        }

        @Override
        public Optional<StoredUser> findAuthUserByUsername(String username) {
            return Optional.ofNullable(users.get(username));
        }

        @Override
        public Optional<StoredUser> findActiveAuthUserById(long userId) {
            return users.values().stream()
                    .filter(user -> user.id() == userId && user.enabled())
                    .findFirst();
        }

        @Override
        public List<String> findUserPermissionCodes(long userId) {
            return userId == 7L ? List.of("USER_READ") : List.of();
        }

        @Override
        public List<String> findUserRoleCodes(long userId) {
            return userId == 7L ? List.of("READER") : List.of();
        }

        @Override
        public void insertUser(String username, String passwordHash) {
            users.put(username, new StoredUser(users.size() + 8L, username, passwordHash, true, 1L));
        }
    }
}
