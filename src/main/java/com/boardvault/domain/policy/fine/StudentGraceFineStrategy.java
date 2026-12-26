package com.boardvault.domain.policy.fine;

import com.boardvault.domain.constants.DomainRules;
import com.boardvault.domain.model.value.Money;

/**
 * Политика с гратисен период и намалена дневна ставка (по подразбиране за STUDENT).
 */
public final class StudentGraceFineStrategy implements FineCalculationStrategy {

    private final int gracePeriodDays;
    private final long dailyFineCents;

    public StudentGraceFineStrategy() {
        this(DomainRules.STUDENT_GRACE_PERIOD_DAYS, DomainRules.STUDENT_DAILY_FINE_CENTS);
    }

    public StudentGraceFineStrategy(int gracePeriodDays, long dailyFineCents) {
        if (gracePeriodDays < 0) {
            throw new IllegalArgumentException("Grace period days cannot be negative: " + gracePeriodDays);
        }
        if (dailyFineCents < 0L) {
            throw new IllegalArgumentException("Daily fine cannot be negative: " + dailyFineCents);
        }
        this.gracePeriodDays = gracePeriodDays;
        this.dailyFineCents = dailyFineCents;
    }

    @Override
    public Money calculateFine(long overdueDays) {
        if (overdueDays < 0L) {
            throw new IllegalArgumentException("Overdue days cannot be negative: " + overdueDays);
        }
        long chargeableDays = overdueDays - gracePeriodDays;
        if (chargeableDays <= 0L || dailyFineCents == 0L) {
            return Money.ZERO;
        }
        return Money.ofCents(Math.multiplyExact(chargeableDays, dailyFineCents));
    }
}
