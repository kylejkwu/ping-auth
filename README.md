# ping-auth

`ping-auth` is a reusable authentication library for Spring Boot applications.
It is packaged as a normal Maven JAR, not as a runnable web application.

## Build

```bash
mvn clean install
```

## Consume

```xml
<dependency>
    <groupId>com.ping</groupId>
    <artifactId>ping-auth</artifactId>
    <version>0.1.0-SNAPSHOT</version>
</dependency>
```

## Package layout

- `com.ping.auth.core`: authentication and token contracts
- `com.ping.auth.model`: request, principal, and result models
- `com.ping.auth.exception`: library exception hierarchy
- `com.ping.auth.config`: configuration properties and auto-configuration
- `com.ping.auth.jwt`: reserved for JWT-specific implementations

## Configuration

```yaml
ping:
  auth:
    enabled: true
    issuer: ping-auth
    token-ttl: 2h
    secret: replace-me
```
