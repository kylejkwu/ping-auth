package com.ping.auth.security;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;

import org.aopalliance.intercept.MethodInvocation;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

/**
 * Spring Security AuthorizationManager enforcing {@link RequiredPermission} on a method invocation.
 * Roles and permissions use AND semantics, and an empty required array denies access.
 */
public class RequiredPermissionAuthorizationManager implements AuthorizationManager<MethodInvocation> {

    static final String ROLE_PREFIX = "ROLE_";
    static final String PERMISSION_PREFIX = "PERM_";

    @Override
    public AuthorizationDecision check(Supplier<Authentication> authentication, MethodInvocation invocation) {
        RequiredPermission required = AnnotatedElementUtils.findMergedAnnotation(
                invocation.getMethod(), RequiredPermission.class);
        if (required == null) {
            required = AnnotatedElementUtils.findMergedAnnotation(
                    invocation.getThis().getClass(), RequiredPermission.class);
        }
        if (required == null || required.roles().length == 0 || required.perms().length == 0) {
            return new AuthorizationDecision(false);
        }

        Authentication current = authentication.get();
        if (current == null || !current.isAuthenticated()) {
            return new AuthorizationDecision(false);
        }

        Set<String> authorities = new HashSet<>();
        for (GrantedAuthority authority : current.getAuthorities()) {
            authorities.add(authority.getAuthority());
        }

        return new AuthorizationDecision(
                containsAll(authorities, required.roles(), ROLE_PREFIX)
                        && containsAll(authorities, required.perms(), PERMISSION_PREFIX));
    }

    private static boolean containsAll(Set<String> authorities, String[] requiredCodes, String prefix) {
        for (String code : requiredCodes) {
            if (code == null || code.isBlank() || !authorities.contains(prefix + code)) {
                return false;
            }
        }
        return true;
    }
}
