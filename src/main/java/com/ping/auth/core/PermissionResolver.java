package com.ping.auth.core;

import java.util.Set;

/**
 * Loads the current effective permission codes for a user.
 */
public interface PermissionResolver {

    Set<String> resolvePermissions(long userId);
}
