package com.ping.auth.mybatis;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.ping.auth.core.GrantedAuthoritiesResolver;

/**
 * MyBatis-backed lookup of currently effective permission and role authorities.
 */
public class DatabaseGrantedAuthoritiesResolver implements GrantedAuthoritiesResolver {

    private final RbacMapper rbacMapper;

    public DatabaseGrantedAuthoritiesResolver(RbacMapper rbacMapper) {
        this.rbacMapper = rbacMapper;
    }

    @Override
    public Set<String> resolveAuthorities(long userId) {
        Set<String> authorities = new LinkedHashSet<>();
        for (String code : rbacMapper.findUserPermissionCodes(userId)) {
            authorities.add("PERM_" + code);
        }
        for (String code : rbacMapper.findUserRoleCodes(userId)) {
            authorities.add("ROLE_" + code);
        }
        return authorities;
    }
}
