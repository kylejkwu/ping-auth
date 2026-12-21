package com.ping.auth.core;

import com.ping.auth.exception.AuthException;
import com.ping.auth.model.AuthRequest;
import com.ping.auth.model.AuthResult;

/**
 * Contract for credential verification.
 */
public interface AuthenticationService {

    AuthResult authenticate(AuthRequest request) throws AuthException;
}
