package com.ping.auth.config;

import com.ping.auth.core.TokenService;
import com.ping.auth.core.GrantedAuthoritiesResolver;
import com.ping.auth.core.UserLookupService;
import com.ping.auth.core.AuthenticationService;
import com.ping.auth.core.RegistrationService;
import com.ping.auth.core.RegistrationStore;
import com.ping.auth.core.SpringSecurityAuthenticationService;
import com.ping.auth.core.SpringSecurityRegistrationService;
import com.ping.auth.mybatis.AuthUserStore;
import com.ping.auth.model.AuthPrincipal;
import com.ping.auth.jwt.JwtTokenService;
import com.ping.auth.jwt.JwtTokenValidator;
import com.ping.auth.security.JwtAuthenticationFilter;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Auto-configuration entry point for stateless JWT authentication.
 */
@AutoConfiguration
@EnableConfigurationProperties(AuthProperties.class)
@ConditionalOnProperty(prefix = "ping.auth", name = "enabled", havingValue = "true", matchIfMissing = true)
@ConditionalOnClass(name = {"org.springframework.security.web.SecurityFilterChain"})
public class AuthAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(TokenService.class)
    TokenService tokenService(AuthProperties properties) {
        return new JwtTokenService(properties);
    }

    @Bean
    @ConditionalOnMissingBean(PasswordEncoder.class)
    PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    @ConditionalOnMissingBean(AuthenticationService.class)
    @ConditionalOnBean({UserDetailsService.class, PasswordEncoder.class})
    AuthenticationService authenticationService(UserDetailsService userDetailsService,
                                                PasswordEncoder passwordEncoder,
                                                TokenService tokenService,
                                                org.springframework.beans.factory.ObjectProvider<RegistrationStore> registrationStore,
                                                org.springframework.beans.factory.ObjectProvider<AuthUserStore> authUserStore) {
        java.util.function.Function<String, AuthPrincipal> principalResolver = null;
        AuthUserStore store = authUserStore.getIfAvailable();
        if (store != null) {
            principalResolver = username -> store.findAuthUserByUsername(username)
                    .map(user -> new AuthPrincipal(String.valueOf(user.id()), user.tokenVersion()))
                    .orElse(null);
        }
        return new SpringSecurityAuthenticationService(userDetailsService, passwordEncoder, tokenService,
                registrationStore.getIfAvailable(), principalResolver);
    }

    @Bean
    @ConditionalOnMissingBean(RegistrationService.class)
    @ConditionalOnBean(RegistrationStore.class)
    RegistrationService registrationService(RegistrationStore registrationStore,
                                            PasswordEncoder passwordEncoder) {
        return new SpringSecurityRegistrationService(registrationStore, passwordEncoder);
    }

    @Bean
    @ConditionalOnBean({UserLookupService.class, GrantedAuthoritiesResolver.class})
    @ConditionalOnMissingBean(JwtTokenValidator.class)
    JwtTokenValidator jwtTokenValidator(TokenService tokenService,
                                        UserLookupService userLookupService,
                                        GrantedAuthoritiesResolver grantedAuthoritiesResolver,
                                        org.springframework.beans.factory.ObjectProvider<UserDetailsService> userDetailsService) {
        return new JwtTokenValidator(tokenService, userLookupService, grantedAuthoritiesResolver,
                userDetailsService.getIfAvailable());
    }

    @Bean
    @ConditionalOnMissingBean(JwtAuthenticationFilter.class)
    @ConditionalOnBean(JwtTokenValidator.class)
    JwtAuthenticationFilter jwtAuthenticationFilter(JwtTokenValidator tokenValidator,
                                                    AuthProperties properties) {
        return new JwtAuthenticationFilter(tokenValidator, properties.getJwt());
    }
}
