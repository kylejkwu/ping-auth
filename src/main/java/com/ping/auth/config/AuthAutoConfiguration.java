package com.ping.auth.config;

import com.ping.auth.core.TokenService;
import com.ping.auth.core.GrantedAuthoritiesResolver;
import com.ping.auth.core.UserLookupService;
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

/**
 * Auto-configuration entry point for stateless JWT authentication.
 */
@AutoConfiguration(after = RbacMapperAutoConfiguration.class)
@EnableConfigurationProperties(AuthProperties.class)
@ConditionalOnProperty(prefix = "ping.auth", name = "enabled", havingValue = "true", matchIfMissing = true)
@ConditionalOnClass(name = {"org.springframework.security.web.SecurityFilterChain", "org.apache.ibatis.session.SqlSessionFactory"})
public class AuthAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(TokenService.class)
    TokenService tokenService(AuthProperties properties) {
        return new JwtTokenService(properties);
    }

    @Bean
    @ConditionalOnBean({UserLookupService.class, GrantedAuthoritiesResolver.class})
    @ConditionalOnMissingBean(JwtTokenValidator.class)
    JwtTokenValidator jwtTokenValidator(TokenService tokenService,
                                        UserLookupService userLookupService,
                                        GrantedAuthoritiesResolver grantedAuthoritiesResolver) {
        return new JwtTokenValidator(tokenService, userLookupService, grantedAuthoritiesResolver);
    }

    @Bean
    @ConditionalOnMissingBean(JwtAuthenticationFilter.class)
    @ConditionalOnBean(JwtTokenValidator.class)
    JwtAuthenticationFilter jwtAuthenticationFilter(JwtTokenValidator tokenValidator,
                                                    AuthProperties properties) {
        return new JwtAuthenticationFilter(tokenValidator, properties.getJwt());
    }
}
