package com.ping.auth.core;

import com.ping.auth.exception.AuthException;
import com.ping.auth.model.AuthPrincipal;
import com.ping.auth.model.AuthRequest;

/**
 * Contract for registering a new account.
 */
public interface RegistrationService {

    AuthPrincipal register(AuthRequest request) throws AuthException;
}
