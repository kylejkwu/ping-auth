package com.ping.auth.config;

import com.ping.auth.core.GrantedAuthoritiesResolver;
import com.ping.auth.core.UserLookupService;
import com.ping.auth.mybatis.DatabaseGrantedAuthoritiesResolver;
import com.ping.auth.mybatis.DatabaseUserLookupService;
import com.ping.auth.mybatis.RbacMapper;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;

/**
 * Adapts a host-provided RbacMapper bean to the core authorization contracts.
 */
@AutoConfiguration(before = AuthAutoConfiguration.class)
@ConditionalOnProperty(prefix = "ping.auth", name = "enabled", havingValue = "true", matchIfMissing = true)
@ConditionalOnBean(RbacMapper.class)
public class RbacMapperAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(UserLookupService.class)
    UserLookupService userLookupService(RbacMapper rbacMapper) {
        return new DatabaseUserLookupService(rbacMapper);
    }

    @Bean
    @ConditionalOnMissingBean(GrantedAuthoritiesResolver.class)
    GrantedAuthoritiesResolver grantedAuthoritiesResolver(RbacMapper rbacMapper) {
        return new DatabaseGrantedAuthoritiesResolver(rbacMapper);
    }
}
