package com.boardvault.domain.model.value;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Нормализиран и валидиран имейл адрес (fail-fast).
 */
public record Email(String value) {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[a-z0-9._%+-]+@[a-z0-9.-]+\\.[a-z]{2,}$");
    private static final int MAX_LENGTH = 255;

    public Email {
        Objects.requireNonNull(value, "Email cannot be null");
        value = value.trim().toLowerCase(Locale.ROOT);
        if (value.isEmpty() || value.length() > MAX_LENGTH || !EMAIL_PATTERN.matcher(value).matches()) {
            throw new IllegalArgumentException("Invalid email format: " + value);
        }
    }
}
