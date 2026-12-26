package com.boardvault.domain.policy.fine;

import com.boardvault.domain.model.value.MembershipTier;
import com.boardvault.domain.model.value.Money;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FineCalculationStrategyTest {

    @Test
    void shouldChargeFlatRateForBasicTier() {
        FineCalculationStrategy strategy = new FlatFineStrategy();

        assertThat(strategy.calculateFine(0)).isEqualTo(Money.ZERO);
        assertThat(strategy.calculateFine(3)).isEqualTo(Money.ofCents(300));
    }

    @Test
    void shouldRespectGracePeriodForStudentTier() {
        FineCalculationStrategy strategy = new StudentGraceFineStrategy();

        assertThat(strategy.calculateFine(0)).isEqualTo(Money.ZERO);
        assertThat(strategy.calculateFine(2)).isEqualTo(Money.ZERO);
        assertThat(strategy.calculateFine(3)).isEqualTo(Money.ofCents(50));
        assertThat(strategy.calculateFine(5)).isEqualTo(Money.ofCents(150));
    }

    @Test
    void shouldApplyGraceAndProgressiveBandsForPremiumTier() {
        FineCalculationStrategy strategy = new ProgressiveFineStrategy();

        // 3 дни гратис -> 0 EUR
        assertThat(strategy.calculateFine(3)).isEqualTo(Money.ZERO);
        // 3 дни в първия диапазон (3 * 50) -> 1.50 EUR
        assertThat(strategy.calculateFine(6)).isEqualTo(Money.ofCents(150));
        // 3 дни в първия диапазон + 2 дни във втория (3 * 50 + 2 * 150) -> 4.50 EUR
        assertThat(strategy.calculateFine(8)).isEqualTo(Money.ofCents(450));
    }

    @Test
    void shouldRejectNegativeOverdueDaysInAllStrategies() {
        assertThatThrownBy(() -> new FlatFineStrategy().calculateFine(-1))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new StudentGraceFineStrategy().calculateFine(-1))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new ProgressiveFineStrategy().calculateFine(-1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldSelectDefaultStrategyByMembershipTier() {
        FinePolicySelector selector = FinePolicySelector.withDefaults();

        assertThat(selector.forTier(MembershipTier.BASIC)).isInstanceOf(FlatFineStrategy.class);
        assertThat(selector.forTier(MembershipTier.STUDENT)).isInstanceOf(StudentGraceFineStrategy.class);
        assertThat(selector.forTier(MembershipTier.PREMIUM)).isInstanceOf(ProgressiveFineStrategy.class);
    }

    @Test
    void shouldRejectIncompleteStrategyMap() {
        Map<MembershipTier, FineCalculationStrategy> incomplete = new EnumMap<>(MembershipTier.class);
        incomplete.put(MembershipTier.BASIC, new FlatFineStrategy());

        assertThatThrownBy(() -> new FinePolicySelector(incomplete))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("STUDENT");
    }
}
