package com.ping.auth.core;

import com.ping.auth.exception.AuthException;
import com.ping.auth.model.AuthPrincipal;

/**
 * Contract for issuing and validating authentication tokens.
 */
public interface TokenService {

    String issue(AuthPrincipal principal) throws AuthException;

    AuthPrincipal verify(String token) throws AuthException;
}
