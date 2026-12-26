package com.boardvault.domain.policy.fine;

import com.boardvault.domain.constants.DomainRules;
import com.boardvault.domain.model.value.Money;

/**
 * Прогресивна политика с гратисен период, ниска начална ставка и по-висока ставка при дълго просрочие
 * (използва се по подразбиране за ниво PREMIUM).
 */
public final class ProgressiveFineStrategy implements FineCalculationStrategy {

    private final int gracePeriodDays;
    private final long initialBandDays;
    private final long initialDailyFineCents;
    private final long lateDailyFineCents;

    public ProgressiveFineStrategy() {
        this(
                DomainRules.PREMIUM_GRACE_PERIOD_DAYS,
                DomainRules.PREMIUM_INITIAL_FINE_DAYS,
                DomainRules.PREMIUM_INITIAL_DAILY_FINE_CENTS,
                DomainRules.PREMIUM_LATE_DAILY_FINE_CENTS
        );
    }

    public ProgressiveFineStrategy(
            int gracePeriodDays,
            long initialBandDays,
            long initialDailyFineCents,
            long lateDailyFineCents
    ) {
        if (gracePeriodDays < 0 || initialBandDays < 0L || initialDailyFineCents < 0L || lateDailyFineCents < 0L) {
            throw new IllegalArgumentException("Progressive fine parameters cannot be negative");
        }
        this.gracePeriodDays = gracePeriodDays;
        this.initialBandDays = initialBandDays;
        this.initialDailyFineCents = initialDailyFineCents;
        this.lateDailyFineCents = lateDailyFineCents;
    }

    @Override
    public Money calculateFine(long overdueDays) {
        if (overdueDays < 0L) {
            throw new IllegalArgumentException("Overdue days cannot be negative: " + overdueDays);
        }
        long chargeableDays = overdueDays - gracePeriodDays;
        if (chargeableDays <= 0L) {
            return Money.ZERO;
        }
        long initialDays = Math.min(chargeableDays, initialBandDays);
        long lateDays = Math.max(0L, chargeableDays - initialBandDays);
        long totalCents = Math.addExact(
                Math.multiplyExact(initialDays, initialDailyFineCents),
                Math.multiplyExact(lateDays, lateDailyFineCents)
        );
        return Money.ofCents(totalCents);
    }
}
