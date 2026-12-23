package com.ping.auth.core;

import java.util.Optional;

/**
 * Host-provided account storage contract for registration.
 */
public interface RegistrationStore {

    Optional<String> findUserIdByUsername(String username);

    void insertUser(String username, String passwordHash);
}
