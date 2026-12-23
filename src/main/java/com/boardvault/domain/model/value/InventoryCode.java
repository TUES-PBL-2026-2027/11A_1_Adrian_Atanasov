package com.boardvault.domain.model.value;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Уникален инвентарен код на физическо копие във формат BV-0001.
 */
public record InventoryCode(String value) {

    private static final Pattern CODE_PATTERN = Pattern.compile("^BV-\\d{4}$");

    public InventoryCode {
        Objects.requireNonNull(value, "Inventory code cannot be null");
        value = value.trim().toUpperCase(Locale.ROOT);
        if (!CODE_PATTERN.matcher(value).matches()) {
            throw new IllegalArgumentException("Invalid inventory code format (expected BV-0001): " + value);
        }
    }
}
