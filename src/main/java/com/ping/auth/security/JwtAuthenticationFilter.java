package com.ping.auth.security;

import java.io.IOException;

import com.ping.auth.config.AuthProperties;
import com.ping.auth.jwt.JwtTokenValidator;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Reads a bearer token from the configured header and populates the security context.
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenValidator tokenValidator;
    private final AuthProperties.Jwt jwtProperties;

    public JwtAuthenticationFilter(JwtTokenValidator tokenValidator, AuthProperties.Jwt jwtProperties) {
        this.tokenValidator = tokenValidator;
        this.jwtProperties = jwtProperties;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader(jwtProperties.getHeader());
        String prefix = jwtProperties.getPrefix();
        if (header != null && header.startsWith(prefix)) {
            String token = header.substring(prefix.length()).trim();
            if (!token.isEmpty() && SecurityContextHolder.getContext().getAuthentication() == null) {
                try {
                    Authentication authentication = tokenValidator.validate(token);
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                } catch (RuntimeException ex) {
                    SecurityContextHolder.clearContext();
                    response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid authentication token");
                    return;
                }
            }
        }
        filterChain.doFilter(request, response);
    }
}
