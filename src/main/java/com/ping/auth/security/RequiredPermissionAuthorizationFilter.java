package com.ping.auth.security;

import java.io.IOException;
import java.util.List;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authorization.AuthorityAuthorizationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerExecutionChain;
import org.springframework.web.servlet.HandlerMapping;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Enforces {@link RequiredPermission} on the matched controller handler.
 */
public class RequiredPermissionAuthorizationFilter extends OncePerRequestFilter {

    private final List<HandlerMapping> handlerMappings;

    public RequiredPermissionAuthorizationFilter(List<HandlerMapping> handlerMappings) {
        this.handlerMappings = List.copyOf(handlerMappings);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        RequiredPermission permission = findPermission(request);
        if (permission != null) {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated()) {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Authentication required");
                return;
            }
            try {
                AuthorityAuthorizationManager.hasAuthority(permission.value()).verify(() -> authentication, request);
            } catch (AccessDeniedException ex) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Permission required");
                return;
            }
        }
        filterChain.doFilter(request, response);
    }

    private RequiredPermission findPermission(HttpServletRequest request) {
        for (HandlerMapping mapping : handlerMappings) {
            try {
                HandlerExecutionChain chain = mapping.getHandler(request);
                if (chain == null) {
                    continue;
                }
                Object handler = chain.getHandler();
                if (handler instanceof HandlerMethod handlerMethod) {
                    return resolvePermission(handlerMethod);
                }
                return AnnotatedElementUtils.findMergedAnnotation(handler.getClass(), RequiredPermission.class);
            } catch (Exception ex) {
                throw new IllegalStateException("Unable to resolve required permission for request", ex);
            }
        }
        return null;
    }

    private static RequiredPermission resolvePermission(HandlerMethod handlerMethod) {
        RequiredPermission permission = AnnotatedElementUtils.findMergedAnnotation(
                handlerMethod.getMethod(), RequiredPermission.class);
        if (permission != null) {
            return permission;
        }
        return AnnotatedElementUtils.findMergedAnnotation(
                handlerMethod.getBeanType(), RequiredPermission.class);
    }
}
