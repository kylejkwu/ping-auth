ping-auth
=========

ping-auth is a reusable Maven library for Spring Boot authentication.
It uses Spring Security and JWT bearer tokens.
It is a plain jar, not a web application and not executable.


BUILD
-----

    mvn clean install


DEVELOPMENT
-----------

    This project follows TDD (test-driven development).
    Write a failing test first, implement the smallest change
    to make it pass, then refactor while keeping tests green.
    Run the full suite with:

        mvn test

    Authorization and request model tests:

        src/test/java/com/ping/auth/model/AuthPrincipalTest.java
        src/test/java/com/ping/auth/model/AuthRequestTest.java


USE
---

    <dependency>
        <groupId>com.ping</groupId>
        <artifactId>ping-auth</artifactId>
        <version>0.1.0-SNAPSHOT</version>
    </dependency>


LAYOUT
------

    src/main/java/com/ping/auth/core
        Authentication and token contracts.
    src/main/java/com/ping/auth/model
        Request, principal, and result models.
    src/main/java/com/ping/auth/exception
        Authentication exception hierarchy.
    src/main/java/com/ping/auth/config
        Configuration properties and auto-configuration.
    src/main/java/com/ping/auth/jwt
        JWT token issuance and validation.
    src/main/java/com/ping/auth/mybatis
        MyBatis RBAC mapper and lookups for current user state, permissions, and roles.
    src/main/java/com/ping/auth/security
        Spring Security filter chain and bearer token filter.
    sql
        Generic RBAC database schema.


CONFIGURATION
-------------

    ping:
      auth:
        enabled: true
        issuer: ping-auth
        token-ttl: 2h
        secret: replace-me
        jwt:
          header: Authorization
          prefix: "Bearer "


DATABASE
--------

    sql/rbac.sql contains the MySQL 8.0.16+ single-tenant RBAC schema.
    It includes users, roles, permissions, and assignments.
    sql/example.insert.sql provides sample data.
    JWT carries identity only, never roles or permissions:
      sub = sys_user.id as text
      tv  = sys_user.token_version
    On each request, the token signature and issuer are verified, then
    sys_user is queried to confirm the account is still active and the
    token version still matches. Effective permissions are loaded from
    sys_user_role -> sys_role -> sys_role_permission -> sys_permission
    for enabled roles and permissions, and exposed as PERM_ + code.
    Enabled roles are loaded from sys_user_role -> sys_role and exposed
    as ROLE_ + code.
    Mapper XML lives in src/main/resources/mapper/RbacMapper.xml.


PERMISSION AND ROLE CHECKS
--------------------------

    Method security is enabled automatically. Use Spring Security
    annotations on controller methods or classes:

        @PreAuthorize("hasAuthority('PERM_USER_READ')")
        @PreAuthorize("hasRole('ADMIN')")
        @PreAuthorize("hasAnyRole('ADMIN', 'READER')")
        @Secured("ROLE_ADMIN")
        @RolesAllowed("ADMIN")

    @RequiredPermission(roles = {"READER"}, perms = {"USER_READ"})
    is also available. It is enforced by a Spring Security
    AuthorizationManager method interceptor. Both roles and perms must
    be non-empty and every listed code must match the authorities loaded
    from the database; otherwise access is denied.

    Authorities are loaded from the database on each request, so
    revoking a permission or disabling a role takes effect immediately
    without reissuing the token.
