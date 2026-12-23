package com.ping.auth.jwt;

import com.ping.auth.core.GrantedAuthoritiesResolver;
import com.ping.auth.core.TokenService;
import com.ping.auth.core.UserLookupService;
import com.ping.auth.exception.TokenException;
import com.ping.auth.model.AuthPrincipal;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

/**
 * Validates a token on each request against the current database account state
 * and loads effective permissions and roles into the request-scoped security
 * context. Signature, issuer, expiration, and token version are checked, then
 * sys_user is queried so disabling a user, revoking a permission, or bumping the
 * token version takes effect immediately without reissuing the token.
 */
public class JwtTokenValidator {

    private final TokenService tokenService;
    private final UserLookupService userLookupService;
    private final GrantedAuthoritiesResolver grantedAuthoritiesResolver;
    private final UserDetailsService userDetailsService;

    public JwtTokenValidator(TokenService tokenService,
                             UserLookupService userLookupService,
                             GrantedAuthoritiesResolver grantedAuthoritiesResolver) {
        this(tokenService, userLookupService, grantedAuthoritiesResolver, null);
    }

    public JwtTokenValidator(TokenService tokenService,
                             UserLookupService userLookupService,
                             GrantedAuthoritiesResolver grantedAuthoritiesResolver,
                             UserDetailsService userDetailsService) {
        this.tokenService = tokenService;
        this.userLookupService = userLookupService;
        this.grantedAuthoritiesResolver = grantedAuthoritiesResolver;
        this.userDetailsService = userDetailsService;
    }

    public void authenticate(String token) {
        AuthPrincipal principal = tokenService.verify(token);
        long userId;
        try {
            userId = Long.parseLong(principal.subject());
        } catch (NumberFormatException ex) {
            throw new TokenException("Invalid authentication token", ex);
        }
        AuthPrincipal currentUser = userLookupService.findUserById(userId)
                .orElseThrow(() -> new TokenException("Invalid authentication token"));
        if (principal.tokenVersion() == null
                || !principal.tokenVersion().equals(currentUser.tokenVersion())) {
            throw new TokenException("Invalid authentication token");
        }
        var authorities = grantedAuthoritiesResolver.resolveAuthorities(userId).stream()
                .map(SimpleGrantedAuthority::new)
                .toList();
        Object authenticationPrincipal = principal.subject();
        if (userDetailsService != null) {
            UserDetails userDetails = userDetailsService.loadUserByUsername(currentUser.subject());
            if (userDetails == null || !userDetails.isEnabled()) {
                throw new TokenException("Invalid authentication token");
            }
            authenticationPrincipal = userDetails;
        }
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(
                        authenticationPrincipal, token, authorities));
    }

    public boolean isValid(String token) {
        try {
            authenticate(token);
            return true;
        } catch (TokenException ex) {
            return false;
        }
    }
}
