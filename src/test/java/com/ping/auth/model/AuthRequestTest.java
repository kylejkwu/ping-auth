package com.ping.auth.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AuthRequestTest {

    @Test
    void holdsPrincipalAndCredentials() {
        char[] credentials = "secret".toCharArray();

        AuthRequest request = new AuthRequest("alice", credentials);

        assertThat(request.principal()).isEqualTo("alice");
        assertThat(request.credentials()).isSameAs(credentials);
    }

    @Test
    void supportsNullCredentials() {
        AuthRequest request = new AuthRequest("alice", null);

        assertThat(request.principal()).isEqualTo("alice");
        assertThat(request.credentials()).isNull();
    }
}
