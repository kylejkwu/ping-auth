package com.ping.auth.security;

import java.io.IOException;
import java.util.Set;

import com.ping.auth.config.AuthProperties;
import com.ping.auth.jwt.JwtTokenValidator;
import com.ping.auth.model.AuthPrincipal;
import jakarta.servlet.FilterChain;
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
    void authenticatesValidBearerToken() throws Exception {
        StubTokenService tokenService = new StubTokenService(true);
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(
                new JwtTokenValidator(tokenService), new AuthProperties().getJwt());
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer valid-token");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(request, response, chain);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        assertThat(authentication).isNotNull();
        assertThat(authentication.getName()).isEqualTo("alice");
        assertThat(authentication.getAuthorities()).extracting(Object::toString)
                .containsExactly("USER");
        verify(chain).doFilter(request, response);
    }

    @Test
    void rejectsInvalidBearerToken() throws Exception {
        StubTokenService tokenService = new StubTokenService(false);
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(
                new JwtTokenValidator(tokenService), new AuthProperties().getJwt());
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer invalid-token");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(request, response, chain);

        assertThat(response.getStatus()).isEqualTo(401);
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verifyNoInteractions(chain);
    }

    private static class StubTokenService implements com.ping.auth.core.TokenService {

        private final boolean valid;

        StubTokenService(boolean valid) {
            this.valid = valid;
        }

        @Override
        public String issue(AuthPrincipal principal) {
            return "token";
        }

        @Override
        public AuthPrincipal verify(String token) {
            if (!valid) {
                throw new com.ping.auth.exception.TokenException("invalid");
            }
            return new AuthPrincipal("alice", Set.of("USER"));
        }
    }
}
