package com.ping.auth.config;

import org.springframework.aop.Pointcut;
import org.springframework.aop.support.Pointcuts;
import org.springframework.aop.support.annotation.AnnotationMatchingPointcut;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Role;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authorization.method.AuthorizationInterceptorsOrder;
import org.springframework.security.authorization.method.AuthorizationManagerBeforeMethodInterceptor;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import com.ping.auth.security.RequiredPermission;
import com.ping.auth.security.RequiredPermissionAuthorizationManager;

/**
 * Enables Spring Security method-level authorization annotations.
 */
@AutoConfiguration(after = AuthAutoConfiguration.class)
@ConditionalOnProperty(prefix = "ping.auth", name = "enabled", havingValue = "true", matchIfMissing = true)
@ConditionalOnClass(PreAuthorize.class)
public class PingMethodSecurityAutoConfiguration {

    @Configuration(proxyBeanMethods = false)
    @EnableMethodSecurity(securedEnabled = true, jsr250Enabled = true)
    static class MethodSecurityConfiguration {
    }

    @Bean
    @Role(BeanDefinition.ROLE_INFRASTRUCTURE)
    @ConditionalOnClass(RequiredPermission.class)
    AuthorizationManagerBeforeMethodInterceptor requiredPermissionAuthorizationInterceptor() {
        AuthorizationManagerBeforeMethodInterceptor interceptor = new AuthorizationManagerBeforeMethodInterceptor(
                classOrMethodPointcut(RequiredPermission.class), new RequiredPermissionAuthorizationManager());
        interceptor.setOrder(AuthorizationInterceptorsOrder.PRE_AUTHORIZE.getOrder() - 1);
        return interceptor;
    }

    private static Pointcut classOrMethodPointcut(Class<? extends java.lang.annotation.Annotation> annotation) {
        return Pointcuts.union(new AnnotationMatchingPointcut(null, annotation, false),
                new AnnotationMatchingPointcut(annotation, false));
    }
}
