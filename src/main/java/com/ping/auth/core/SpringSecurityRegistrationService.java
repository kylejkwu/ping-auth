package com.ping.auth.core;

import com.ping.auth.exception.AuthException;
import com.ping.auth.model.AuthPrincipal;
import com.ping.auth.model.AuthRequest;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Validates a registration request and delegates storage to the host application.
 */
public class SpringSecurityRegistrationService implements RegistrationService {

    private final RegistrationStore registrationStore;
    private final PasswordEncoder passwordEncoder;

    public SpringSecurityRegistrationService(RegistrationStore registrationStore,
                                             PasswordEncoder passwordEncoder) {
        this.registrationStore = registrationStore;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public AuthPrincipal register(AuthRequest request) throws AuthException {
        if (request == null || request.principal() == null || request.principal().isBlank()
                || request.credentials() == null || request.credentials().length == 0) {
            throw new AuthException("Invalid registration request");
        }
        String username = request.principal().trim();
        if (registrationStore.findUserIdByUsername(username).isPresent()) {
            throw new AuthException("Username already exists");
        }
        String passwordHash = passwordEncoder.encode(new String(request.credentials()));
        registrationStore.insertUser(username, passwordHash);
        return new AuthPrincipal(username, null);
    }
}
