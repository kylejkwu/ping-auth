package com.ping.auth.core;

import java.util.Set;

/**
 * Loads the current effective authorities for a user.
 */
public interface GrantedAuthoritiesResolver {

    Set<String> resolveAuthorities(long userId);
}
