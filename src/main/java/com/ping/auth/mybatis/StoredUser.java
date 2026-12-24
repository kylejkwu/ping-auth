package com.ping.auth.mybatis;

public record StoredUser(
        long id,
        String username,
        String passwordHash,
        boolean enabled,
        Long tokenVersion) {
}
