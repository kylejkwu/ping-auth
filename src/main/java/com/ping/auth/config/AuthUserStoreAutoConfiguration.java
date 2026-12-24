package com.ping.auth.config;

import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;

import com.ping.auth.core.GrantedAuthoritiesResolver;
import com.ping.auth.core.RegistrationStore;
import com.ping.auth.core.UserLookupService;
import com.ping.auth.model.AuthPrincipal;
import com.ping.auth.mybatis.AuthUserStore;
import com.ping.auth.mybatis.StoredUser;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

/**
 * Derives Spring Security and authorization adapters from the host-provided AuthUserStore.
 */
@AutoConfiguration(before = AuthAutoConfiguration.class)
@ConditionalOnProperty(prefix = "ping.auth", name = "enabled", havingValue = "true", matchIfMissing = true)
@ConditionalOnBean(AuthUserStore.class)
public class AuthUserStoreAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(UserDetailsService.class)
    UserDetailsService userDetailsService(AuthUserStore authUserStore) {
        return username -> {
            StoredUser user = findUserByIdOrUsername(authUserStore, username)
                    .orElseThrow(() -> new UsernameNotFoundException("User not found"));
            return User.withUsername(String.valueOf(user.id()))
                    .password(user.passwordHash())
                    .disabled(!user.enabled())
                    .build();
        };
    }

    @Bean
    @ConditionalOnMissingBean(UserLookupService.class)
    UserLookupService userLookupService(AuthUserStore authUserStore) {
        return userId -> authUserStore.findActiveAuthUserById(userId)
                .map(user -> new AuthPrincipal(String.valueOf(user.id()), user.tokenVersion()));
    }

    @Bean
    @ConditionalOnMissingBean(GrantedAuthoritiesResolver.class)
    GrantedAuthoritiesResolver grantedAuthoritiesResolver(AuthUserStore authUserStore) {
        return userId -> {
            Set<String> authorities = new LinkedHashSet<>();
            for (String code : authUserStore.findUserPermissionCodes(userId)) {
                authorities.add(new SimpleGrantedAuthority("PERM_" + code).getAuthority());
            }
            for (String code : authUserStore.findUserRoleCodes(userId)) {
                authorities.add(new SimpleGrantedAuthority("ROLE_" + code).getAuthority());
            }
            return authorities;
        };
    }

    @Bean
    @ConditionalOnMissingBean(RegistrationStore.class)
    RegistrationStore registrationStore(AuthUserStore authUserStore) {
        return new RegistrationStore() {
            @Override
            public Optional<String> findUserIdByUsername(String username) {
                return authUserStore.findAuthUserByUsername(username)
                        .map(user -> String.valueOf(user.id()));
            }

            @Override
            public void insertUser(String username, String passwordHash) {
                authUserStore.insertUser(username, passwordHash);
            }
        };
    }

    private static Optional<StoredUser> findUserByIdOrUsername(AuthUserStore authUserStore, String username) {
        Optional<StoredUser> user = authUserStore.findAuthUserByUsername(username);
        if (user.isPresent()) {
            return user;
        }
        try {
            return authUserStore.findActiveAuthUserById(Long.parseLong(username));
        } catch (NumberFormatException ex) {
            return Optional.empty();
        }
    }
}
