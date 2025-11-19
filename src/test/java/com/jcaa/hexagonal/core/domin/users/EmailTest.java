package com.jcaa.hexagonal.core.domin.users;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EmailTest {

    @Test
    void shouldNormalizeAndAcceptValidEmail() {
        Email email = new Email("  TEST@Example.COM  ");

        assertEquals("test@example.com", email.getValue());
    }

    @Test
    void shouldRejectNullEmail() {
        assertThrows(IllegalArgumentException.class, () -> new Email((String) null));
    }

    @Test
    void shouldRejectEmptyEmail() {
        assertThrows(IllegalArgumentException.class, () -> new Email("   "));
    }

    @Test
    void shouldRejectInvalidEmailFormat() {
        assertThrows(IllegalArgumentException.class, () -> new Email("invalid-email"));
        assertThrows(IllegalArgumentException.class, () -> new Email("missing-at-domain.com"));
        assertThrows(IllegalArgumentException.class, () -> new Email("user@domain"));
    }
}

