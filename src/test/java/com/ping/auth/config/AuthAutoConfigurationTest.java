package com.ping.auth.config;

import org.junit.jupiter.api.Test;

import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import com.ping.auth.core.TokenService;
import com.ping.auth.security.JwtAuthenticationFilter;
import com.ping.auth.jwt.JwtTokenValidator;
import org.springframework.security.web.SecurityFilterChain;
import com.ping.auth.core.PermissionResolver;
import com.ping.auth.core.UserLookupService;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class AuthAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withPropertyValues("ping.auth.secret=bXktc2VjcmV0LWtleS13aXRoLWF0LWxlYXN0LTMyLWJ5dGVz")
            .withConfiguration(AutoConfigurations.of(SecurityAutoConfiguration.class, AuthAutoConfiguration.class));

    private final WebApplicationContextRunner webContextRunner = new WebApplicationContextRunner()
            .withPropertyValues("ping.auth.secret=bXktc2VjcmV0LWtleS13aXRoLWF0LWxlYXN0LTMyLWJ5dGVz")
            .withUserConfiguration(TestDatabaseConfiguration.class)
            .withConfiguration(AutoConfigurations.of(
                    SecurityAutoConfiguration.class,
                    AuthAutoConfiguration.class,
                    PingWebSecurityAutoConfiguration.class));

    @Test
    void bindsConfigurationProperties() {
        contextRunner
                .withPropertyValues(
                        "ping.auth.issuer=test-issuer",
                        "ping.auth.token-ttl=30m")
                .run(context -> {
                    assertThat(context).hasSingleBean(AuthProperties.class);
                    AuthProperties properties = context.getBean(AuthProperties.class);
                    assertThat(properties.getIssuer()).isEqualTo("test-issuer");
                    assertThat(properties.getTokenTtl()).hasToString("PT30M");
                });
    }

    @Test
    void registersAuthenticationBeans() {
        webContextRunner.run(context -> {
            assertThat(context).hasSingleBean(TokenService.class);
            assertThat(context).hasSingleBean(JwtTokenValidator.class);
            assertThat(context).hasSingleBean(JwtAuthenticationFilter.class);
            assertThat(context).hasSingleBean(SecurityFilterChain.class);
        });
    }

    @Test
    void backsOffWhenDisabled() {
        contextRunner
                .withPropertyValues("ping.auth.enabled=false")
                .run(context -> assertThat(context).doesNotHaveBean(TokenService.class));
    }

    @Test
    void registersRequiredPermissionFilter() {
        webContextRunner.run(context -> assertThat(context).hasSingleBean(SecurityFilterChain.class));
    }

    @org.springframework.context.annotation.Configuration(proxyBeanMethods = false)
    static class TestDatabaseConfiguration {

        @org.springframework.context.annotation.Bean
        UserLookupService userLookupService() {
            return userId -> Optional.of(new com.ping.auth.model.AuthPrincipal(String.valueOf(userId), 1L));
        }

        @org.springframework.context.annotation.Bean
        PermissionResolver permissionResolver() {
            return userId -> Set.of("USER_READ");
        }
    }
}
