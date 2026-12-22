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
        MyBatis RBAC lookups for current user state and permissions.
    src/main/java/com/ping/auth/security
        Spring Security filter chain, bearer token filter,
        and @RequiredPermission authorization.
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


PERMISSION CHECKS
-----------------

    Annotate a Spring MVC controller class or method with
    @RequiredPermission("PERM_USER_READ"). The authorization filter
    checks the matching GrantedAuthority populated from the database
    on that request and returns 403 when missing. Revoking a permission
    takes effect immediately without reissuing the token.
