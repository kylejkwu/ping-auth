package com.ping.auth.config;

import com.ping.auth.security.PingSecurityFilterChainConfiguration;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.context.annotation.Import;

/**
 * Registers the Servlet security filter chain when Spring Security is available.
 */
@AutoConfiguration(before = SecurityAutoConfiguration.class, after = AuthAutoConfiguration.class)
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@ConditionalOnProperty(prefix = "ping.auth", name = "enabled", havingValue = "true", matchIfMissing = true)
@Import(PingSecurityFilterChainConfiguration.class)
public class PingWebSecurityAutoConfiguration {
}
