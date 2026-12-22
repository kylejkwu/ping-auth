package com.ping.auth.jwt;

import com.ping.auth.core.TokenService;
import com.ping.auth.exception.TokenException;
import com.ping.auth.model.AuthPrincipal;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

/**
 * Converts a verified token into a Spring Security authentication object.
 */
public class JwtTokenValidator {

    private final TokenService tokenService;

    public JwtTokenValidator(TokenService tokenService) {
        this.tokenService = tokenService;
    }

    public Authentication validate(String token) {
        AuthPrincipal principal = tokenService.verify(token);
        return UsernamePasswordAuthenticationToken.authenticated(
                principal.subject(), token, principal.grantedAuthorities());
    }

    public boolean isValid(String token) {
        try {
            tokenService.verify(token);
            return true;
        } catch (TokenException ex) {
            return false;
        }
    }
}
