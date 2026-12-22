package com.ping.auth.core;

import com.ping.auth.model.AuthPrincipal;

/**
 * Issues tokens for an authenticated principal.
 */
public interface AuthTokenGenerator {

    String generate(AuthPrincipal principal);
}
