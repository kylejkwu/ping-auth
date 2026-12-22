package com.ping.auth.security;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.ping.auth.config.AuthProperties;
import com.ping.auth.core.TokenService;
import com.ping.auth.jwt.JwtTokenValidator;
import com.ping.auth.model.AuthPrincipal;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerExecutionChain;
import org.springframework.web.servlet.HandlerMapping;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class RequiredPermissionAuthorizationFilterTest {

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void allowsMatchingMethodPermission() throws Exception {
        authenticate("PERM_USER_READ");
        RequiredPermissionAuthorizationFilter filter =
                newFilter(AnnotatedController.class, "read", "PERM_USER_READ");
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/users");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(request, response, chain);

        verify(chain).doFilter(request, response);
    }

    @Test
    void deniesMissingPermission() throws Exception {
        authenticate("PERM_USER_READ");
        RequiredPermissionAuthorizationFilter filter =
                newFilter(AnnotatedController.class, "write", "PERM_USER_WRITE");
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/users");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(request, response, chain);

        assertThat(response.getStatus()).isEqualTo(403);
        verifyNoInteractions(chain);
    }

    @Test
    void supportsClassLevelPermission() throws Exception {
        authenticate("PERM_ADMIN_ACCESS");
        RequiredPermissionAuthorizationFilter filter =
                newFilter(ClassAnnotatedController.class, "read", "PERM_ADMIN_ACCESS");
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/admin");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(request, response, chain);

        verify(chain).doFilter(request, response);
    }

    @Test
    void rejectsUnauthenticatedRequest() throws Exception {
        RequiredPermissionAuthorizationFilter filter =
                newFilter(AnnotatedController.class, "read", "PERM_USER_READ");
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/users");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(request, response, chain);

        assertThat(response.getStatus()).isEqualTo(401);
        verifyNoInteractions(chain);
    }

    @Test
    void worksWithJwtAuthenticationFilter() throws Exception {
        JwtAuthenticationFilter jwtFilter = new JwtAuthenticationFilter(
                new JwtTokenValidator(new StubTokenService(),
                        userId -> Optional.of(new AuthPrincipal("alice", 1L)),
                        userId -> Set.of("USER_READ")),
                new AuthProperties().getJwt());
        RequiredPermissionAuthorizationFilter permissionFilter =
                newFilter(AnnotatedController.class, "read", "PERM_USER_READ");
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/users");
        request.addHeader("Authorization", "Bearer valid-token");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = (req, res) -> permissionFilter.doFilter(req, res, mock(FilterChain.class));

        jwtFilter.doFilter(request, response, chain);

        assertThat(response.getStatus()).isEqualTo(200);
    }

    private static void authenticate(String authority) {
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(
                        "alice", "token", List.of(new SimpleGrantedAuthority(authority))));
    }

    private static RequiredPermissionAuthorizationFilter newFilter(
            Class<?> controllerType, String methodName, String requiredPermission) throws Exception {
        HandlerMethod handlerMethod = new HandlerMethod(
                controllerType.getDeclaredConstructor().newInstance(),
                controllerType.getDeclaredMethod(methodName));
        HandlerMapping mapping = request -> new HandlerExecutionChain(handlerMethod);
        return new RequiredPermissionAuthorizationFilter(List.of(mapping));
    }

    @RequiredPermission("PERM_ADMIN_ACCESS")
    static class ClassAnnotatedController {

        public void read() {
        }
    }

    static class AnnotatedController {

        @RequiredPermission("PERM_USER_READ")
        public void read() {
        }

        @RequiredPermission("PERM_USER_WRITE")
        public void write() {
        }
    }

    private static class StubTokenService implements TokenService {

        @Override
        public String issue(AuthPrincipal principal) {
            return "token";
        }

        @Override
        public AuthPrincipal verify(String token) {
            return new AuthPrincipal("1", 1L);
        }
    }
}
