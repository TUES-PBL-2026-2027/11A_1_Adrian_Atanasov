package com.boardvault.domain.model.value;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EmailTest {

    @Test
    void shouldTrimAndLowercaseValidEmail() {
        Email email = new Email("  Ivan.Petrov@Club.BG  ");

        assertThat(email.value()).isEqualTo("ivan.petrov@club.bg");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "bad", "no-at.example.com", "user@domain", "@club.bg", "user@.bg"})
    void shouldRejectInvalidEmailFormats(String raw) {
        assertThatThrownBy(() -> new Email(raw))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectNullEmail() {
        assertThatThrownBy(() -> new Email(null))
                .isInstanceOf(NullPointerException.class);
    }
}
