package com.boardvault.domain.model.entity;

import com.boardvault.domain.model.value.Money;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BoardGameTest {

    private static final Instant CREATED_AT = Instant.parse("2026-12-01T10:00:00Z");

    @Test
    void shouldTrimTitleAndCheckSupportedPlayerCounts() {
        BoardGame game = new BoardGame(
                UUID.randomUUID(),
                "  Catan  ",
                " Strategy ",
                3,
                4,
                Money.ofCents(2500),
                CREATED_AT
        );

        assertThat(game.title()).isEqualTo("Catan");
        assertThat(game.category()).isEqualTo("Strategy");
        assertThat(game.supportsPlayerCount(2)).isFalse();
        assertThat(game.supportsPlayerCount(3)).isTrue();
        assertThat(game.supportsPlayerCount(4)).isTrue();
        assertThat(game.supportsPlayerCount(5)).isFalse();
    }

    @Test
    void shouldRejectBlankTitleAndInvalidPlayerRange() {
        assertThatThrownBy(() -> new BoardGame(
                UUID.randomUUID(), "   ", "Strategy", 2, 4, Money.ofCents(1000), CREATED_AT))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> new BoardGame(
                UUID.randomUUID(), "Catan", "Strategy", 0, 4, Money.ofCents(1000), CREATED_AT))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> new BoardGame(
                UUID.randomUUID(), "Catan", "Strategy", 5, 3, Money.ofCents(1000), CREATED_AT))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
