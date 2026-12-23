package com.ping.auth.security;

import com.ping.auth.exception.UnsupportedAuthenticationException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Registers a stateless SecurityFilterChain backed by the JWT filter.
 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnClass(name = "org.springframework.web.context.WebApplicationContext")
public class PingSecurityFilterChainConfiguration {

    @Bean
    @ConditionalOnMissingBean(SecurityFilterChain.class)
    SecurityFilterChain pingSecurityFilterChain(HttpSecurity http,
                                                 JwtAuthenticationFilter jwtAuthenticationFilter) throws Exception {
        return http
                // CSRF protects cookie-based authentication from cross-site writes that
                // automatically carry ambient credentials. Here authentication comes from
                // an explicit Authorization: Bearer header, not from a cookie or JSESSIONID,
                // so cross-site forms cannot supply it. Re-enable CSRF if JWTs are moved
                // into cookies or URL parameters. If a client stores the JWT in localStorage,
                // XSS becomes the primary token-theft risk instead of CSRF.
                .csrf(csrf -> csrf.disable())
                // The JWT filter validates the token and populates the SecurityContext on
                // every request. No HttpSession is created or read, so login state is not
                // stored on the server and clustered deployments need no session replication
                // or sticky sessions. "Stateless" means no server-side HTTP session; the
                // per-request database lookups for user state, roles, and permissions still
                // happen so revocations take effect immediately.
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(exceptions -> exceptions.authenticationEntryPoint(new AuthenticationEntryPoint()))
                .authenticationManager(authentication -> {
                    throw new UnsupportedAuthenticationException();
                })
                .authorizeHttpRequests(requests -> requests.anyRequest().authenticated())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }
}
