package com.ping.auth.config;

import com.ping.auth.core.TokenService;
import com.ping.auth.jwt.JwtTokenService;
import com.ping.auth.jwt.JwtTokenValidator;
import com.ping.auth.security.JwtAuthenticationFilter;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * Auto-configuration entry point for stateless JWT authentication.
 */
@AutoConfiguration
@EnableConfigurationProperties(AuthProperties.class)
@ConditionalOnProperty(prefix = "ping.auth", name = "enabled", havingValue = "true", matchIfMissing = true)
@ConditionalOnClass(name = "org.springframework.security.web.SecurityFilterChain")
public class AuthAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(TokenService.class)
    TokenService tokenService(AuthProperties properties) {
        return new JwtTokenService(properties);
    }

    @Bean
    @ConditionalOnMissingBean(JwtTokenValidator.class)
    JwtTokenValidator jwtTokenValidator(TokenService tokenService) {
        return new JwtTokenValidator(tokenService);
    }

    @Bean
    @ConditionalOnMissingBean(JwtAuthenticationFilter.class)
    JwtAuthenticationFilter jwtAuthenticationFilter(JwtTokenValidator tokenValidator,
                                                    AuthProperties properties) {
        return new JwtAuthenticationFilter(tokenValidator, properties.getJwt());
    }
}
