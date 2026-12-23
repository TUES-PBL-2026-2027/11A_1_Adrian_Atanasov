package com.boardvault.domain.model.value;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MoneyTest {

    @Test
    void shouldAddAndSubtractValidAmounts() {
        Money price = Money.ofCents(750);
        Money fee = Money.ofCents(250);

        assertThat(price.plus(fee)).isEqualTo(Money.ofCents(1000));
        assertThat(price.minus(fee)).isEqualTo(Money.ofCents(500));
        assertThat(fee.minus(fee)).isSameAs(Money.ZERO);
    }

    @Test
    void shouldRejectNegativeAmount() {
        assertThatThrownBy(() -> new Money(-1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("negative");
    }

    @Test
    void shouldRejectSubtractionResultingInNegativeAmount() {
        assertThatThrownBy(() -> Money.ofCents(100).minus(Money.ofCents(101)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldCompareThresholdsAndFormatEuroString() {
        Money debt = Money.ofCents(1005);

        assertThat(debt.isAtLeast(Money.ofCents(1000))).isTrue();
        assertThat(debt.isAtLeast(Money.ofCents(1006))).isFalse();
        assertThat(debt.isPositive()).isTrue();
        assertThat(Money.ZERO.isPositive()).isFalse();
        assertThat(debt.formatEur()).isEqualTo("10.05 EUR");
    }
}
