package com.ping.auth.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class AuthPrincipalTest {

    @Test
    void rejectsNullSubject() {
        assertThatNullPointerException()
                .isThrownBy(() -> new AuthPrincipal(null, 1L))
                .withMessage("subject must not be null");
    }

    @Test
    void holdsIdentityAndTokenVersion() {
        AuthPrincipal principal = new AuthPrincipal("42", 3L);

        assertThat(principal.subject()).isEqualTo("42");
        assertThat(principal.tokenVersion()).isEqualTo(3L);
    }
}
