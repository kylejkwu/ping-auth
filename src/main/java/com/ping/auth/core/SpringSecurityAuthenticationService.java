package com.ping.auth.core;

import com.ping.auth.exception.AuthException;
import com.ping.auth.model.AuthPrincipal;
import com.ping.auth.model.AuthRequest;
import com.ping.auth.model.AuthResult;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.List;

/**
 * Verifies credentials using Spring Security's UserDetails and password encoder.
 */
public class SpringSecurityAuthenticationService implements AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;
    private final RegistrationStore registrationStore;

    public SpringSecurityAuthenticationService(UserDetailsService userDetailsService,
                                               PasswordEncoder passwordEncoder,
                                               TokenService tokenService) {
        this(userDetailsService, passwordEncoder, tokenService, null);
    }

    public SpringSecurityAuthenticationService(UserDetailsService userDetailsService,
                                               PasswordEncoder passwordEncoder,
                                               TokenService tokenService,
                                               RegistrationStore registrationStore) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        this.authenticationManager = new ProviderManager(List.of(provider));
        this.tokenService = tokenService;
        this.registrationStore = registrationStore;
    }

    @Override
    public AuthResult authenticate(AuthRequest request) throws AuthException {
        if (request == null || request.principal() == null || request.principal().isBlank()
                || request.credentials() == null || request.credentials().length == 0) {
            throw new AuthException("Invalid credentials");
        }
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.principal(), new String(request.credentials())));
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String userId = userDetails.getUsername();
            if (registrationStore != null) {
                userId = registrationStore.findUserIdByUsername(userDetails.getUsername())
                        .orElseThrow(() -> new AuthException("Invalid credentials"));
            }
            AuthPrincipal principal = new AuthPrincipal(userId, null);
            String token = tokenService.issue(principal);
            return new AuthResult(principal, token, null);
        } catch (UsernameNotFoundException | BadCredentialsException | DisabledException ex) {
            throw new AuthException("Invalid credentials", ex);
        }
    }

}
