package com.ping.auth.config;

import org.junit.jupiter.api.Test;

import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class AuthAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(AuthAutoConfiguration.class));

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
}
