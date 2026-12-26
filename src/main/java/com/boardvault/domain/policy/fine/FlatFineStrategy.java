package com.boardvault.domain.policy.fine;

import com.boardvault.domain.constants.DomainRules;
import com.boardvault.domain.model.value.Money;

/**
 * Фиксирана дневна ставка за просрочие (използва се по подразбиране за ниво BASIC).
 */
public final class FlatFineStrategy implements FineCalculationStrategy {

    private final long dailyFineCents;

    public FlatFineStrategy() {
        this(DomainRules.BASIC_DAILY_FINE_CENTS);
    }

    public FlatFineStrategy(long dailyFineCents) {
        if (dailyFineCents < 0L) {
            throw new IllegalArgumentException("Daily fine cannot be negative: " + dailyFineCents);
        }
        this.dailyFineCents = dailyFineCents;
    }

    @Override
    public Money calculateFine(long overdueDays) {
        if (overdueDays < 0L) {
            throw new IllegalArgumentException("Overdue days cannot be negative: " + overdueDays);
        }
        if (overdueDays == 0L || dailyFineCents == 0L) {
            return Money.ZERO;
        }
        return Money.ofCents(Math.multiplyExact(overdueDays, dailyFineCents));
    }
}
