package com.ping.auth.exception;

/**
 * Raised when login authentication is attempted on this token-validation-only library.
 */
public class UnsupportedAuthenticationException extends AuthenticationException {

    public UnsupportedAuthenticationException() {
        super("This library validates bearer tokens and does not perform login authentication");
    }
}
