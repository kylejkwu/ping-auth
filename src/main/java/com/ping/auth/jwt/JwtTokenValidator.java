package com.ping.auth.jwt;

import com.ping.auth.core.PermissionResolver;
import com.ping.auth.core.TokenService;
import com.ping.auth.core.UserLookupService;
import com.ping.auth.exception.TokenException;
import com.ping.auth.model.AuthPrincipal;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Validates a token against the current database account state and loads
 * effective permissions into the security context.
 */
public class JwtTokenValidator {

    private final TokenService tokenService;
    private final UserLookupService userLookupService;
    private final PermissionResolver permissionResolver;

    public JwtTokenValidator(TokenService tokenService,
                             UserLookupService userLookupService,
                             PermissionResolver permissionResolver) {
        this.tokenService = tokenService;
        this.userLookupService = userLookupService;
        this.permissionResolver = permissionResolver;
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
        var authorities = permissionResolver.resolvePermissions(userId).stream()
                .map(permission -> "PERM_" + permission)
                .map(SimpleGrantedAuthority::new)
                .toList();
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(
                        principal.subject(), token, authorities));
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
