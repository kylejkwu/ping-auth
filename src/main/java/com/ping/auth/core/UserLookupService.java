package com.ping.auth.core;

import java.util.Optional;

import com.ping.auth.model.AuthPrincipal;

/**
 * Loads the current account state for a token subject.
 */
public interface UserLookupService {

    Optional<AuthPrincipal> findUserById(long userId);
}
