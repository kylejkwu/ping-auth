package com.ping.auth.config;

import com.ping.auth.core.GrantedAuthoritiesResolver;
import com.ping.auth.core.UserLookupService;
import com.ping.auth.mybatis.DatabaseGrantedAuthoritiesResolver;
import com.ping.auth.mybatis.DatabaseUserLookupService;
import com.ping.auth.mybatis.RbacMapper;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;

/**
 * Registers the RBAC mapper and its database-backed authentication services.
 */
@AutoConfiguration(afterName = "org.mybatis.spring.boot.autoconfigure.MybatisAutoConfiguration",
        before = AuthAutoConfiguration.class)
@ConditionalOnProperty(prefix = "ping.auth", name = "enabled", havingValue = "true", matchIfMissing = true)
@ConditionalOnBean(SqlSessionFactory.class)
public class RbacMapperAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(SqlSessionTemplate.class)
    SqlSessionTemplate sqlSessionTemplate(SqlSessionFactory sqlSessionFactory) {
        return new SqlSessionTemplate(sqlSessionFactory);
    }

    @Bean
    @ConditionalOnMissingBean(RbacMapper.class)
    RbacMapper rbacMapper(SqlSessionTemplate sqlSessionTemplate) {
        return sqlSessionTemplate.getMapper(RbacMapper.class);
    }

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
