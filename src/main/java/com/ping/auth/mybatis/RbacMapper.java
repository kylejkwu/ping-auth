package com.ping.auth.mybatis;

/**
 * MyBatis mapper contract for RBAC permission lookups.
 */
public interface RbacMapper {

    String findActiveUserTokenVersion(long userId);

    java.util.List<String> findUserPermissionCodes(long userId);
}
