package com.boardvault.domain.model.value;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InventoryCodeTest {

    @Test
    void shouldNormalizeLowercaseCodeWithWhitespace() {
        InventoryCode code = new InventoryCode("  bv-0042 ");

        assertThat(code.value()).isEqualTo("BV-0042");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "BV-42", "BV-00001", "AB-0001", "BV0001", "BV-ABCD"})
    void shouldRejectInvalidInventoryCodeFormats(String raw) {
        assertThatThrownBy(() -> new InventoryCode(raw))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("BV-0001");
    }
}
