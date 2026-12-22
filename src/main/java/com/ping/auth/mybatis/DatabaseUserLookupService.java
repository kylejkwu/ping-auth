package com.ping.auth.mybatis;

import java.util.Optional;

import com.ping.auth.core.UserLookupService;
import com.ping.auth.model.AuthPrincipal;

/**
 * MyBatis-backed lookup of the current user account state.
 */
public class DatabaseUserLookupService implements UserLookupService {

    private final RbacMapper rbacMapper;

    public DatabaseUserLookupService(RbacMapper rbacMapper) {
        this.rbacMapper = rbacMapper;
    }

    @Override
    public Optional<AuthPrincipal> findUserById(long userId) {
        String row = rbacMapper.findActiveUserTokenVersion(userId);
        if (row == null) {
            return Optional.empty();
        }
        return Optional.of(new AuthPrincipal(String.valueOf(userId), Long.valueOf(row)));
    }
}
