package com.ping.auth.mybatis;

import java.util.List;
import java.util.Optional;

/**
 * Single host-provided contract for authentication, token state, and RBAC authorities.
 */
public interface AuthUserStore {

    Optional<StoredUser> findAuthUserByUsername(String username);

    Optional<StoredUser> findActiveAuthUserById(long userId);

    List<String> findUserPermissionCodes(long userId);

    List<String> findUserRoleCodes(long userId);

    void insertUser(String username, String passwordHash);
}
