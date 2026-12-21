ping-auth
=========

ping-auth is a reusable Maven library for Spring Boot authentication.
It is a plain jar, not a web application and not executable.


BUILD
-----

    mvn clean install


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
        Reserved for JWT-specific implementations.


CONFIGURATION
-------------

    ping:
      auth:
        enabled: true
        issuer: ping-auth
        token-ttl: 2h
        secret: replace-me
