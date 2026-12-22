package com.ping.auth.security;

import java.util.Optional;
import java.util.Set;

import com.ping.auth.config.AuthProperties;
import com.ping.auth.core.GrantedAuthoritiesResolver;
import com.ping.auth.core.TokenService;
import com.ping.auth.exception.TokenException;
import com.ping.auth.jwt.JwtTokenValidator;
import com.ping.auth.model.AuthPrincipal;
import jakarta.servlet.FilterChain;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class JwtAuthenticationFilterTest {

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void loadsCurrentPermissionsAndRolesFromDatabase() throws Exception {
        StubTokenService tokenService = new StubTokenService(true, "1", 1L);
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(
                new JwtTokenValidator(tokenService, userId -> Optional.of(new AuthPrincipal("alice", 1L)),
                        userId -> Set.of("PERM_USER_READ", "ROLE_READER")),
                new AuthProperties().getJwt());
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer valid-token");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(request, response, chain);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        assertThat(authentication).isNotNull();
        assertThat(authentication.getName()).isEqualTo("1");
        assertThat(authentication.getAuthorities()).extracting(Object::toString)
                .containsExactlyInAnyOrder("PERM_USER_READ", "ROLE_READER");
        verify(chain).doFilter(request, response);
    }

    @Test
    void rejectsInvalidBearerToken() throws Exception {
        StubTokenService tokenService = new StubTokenService(false, "1", 1L);
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(
                new JwtTokenValidator(tokenService, userId -> Optional.of(new AuthPrincipal("alice", 1L)),
                        (GrantedAuthoritiesResolver) userId -> Set.of("PERM_USER_READ", "ROLE_READER")),
                new AuthProperties().getJwt());
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer invalid-token");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(request, response, chain);

        assertThat(response.getStatus()).isEqualTo(401);
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verifyNoInteractions(chain);
    }

    @Test
    void rejectsStaleTokenVersion() throws Exception {
        StubTokenService tokenService = new StubTokenService(true, "1", 1L);
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(
                new JwtTokenValidator(tokenService, userId -> Optional.of(new AuthPrincipal("alice", 2L)),
                        (GrantedAuthoritiesResolver) userId -> Set.of("PERM_USER_READ")),
                new AuthProperties().getJwt());
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer stale-token");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(request, response, chain);

        assertThat(response.getStatus()).isEqualTo(401);
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verifyNoInteractions(chain);
    }

    private static class StubTokenService implements com.ping.auth.core.TokenService {

        private final boolean valid;
        private final String subject;
        private final Long tokenVersion;

        StubTokenService(boolean valid, String subject, Long tokenVersion) {
            this.valid = valid;
            this.subject = subject;
            this.tokenVersion = tokenVersion;
        }

        @Override
        public String issue(AuthPrincipal principal) {
            return "token";
        }

        @Override
        public AuthPrincipal verify(String token) {
            if (!valid) {
                throw new TokenException("invalid");
            }
            return new AuthPrincipal(subject, tokenVersion);
        }
    }
}
