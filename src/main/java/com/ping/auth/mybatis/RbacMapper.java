package com.ping.auth.mybatis;

/**
 * RBAC mapper contract implemented by the host application.
 */
public interface RbacMapper {

    String findActiveUserTokenVersion(long userId);

    java.util.List<String> findUserPermissionCodes(long userId);

    java.util.List<String> findUserRoleCodes(long userId);
}
