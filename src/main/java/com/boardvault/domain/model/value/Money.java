package com.boardvault.domain.model.value;

import java.util.Locale;
import java.util.Objects;

/**
 * Неизменяем Value Object за парични стойности в центове (EUR).
 * Елиминира грешките от плаваща запетая.
 */
public record Money(long cents) {

    public static final Money ZERO = new Money(0L);

    public Money {
        if (cents < 0L) {
            throw new IllegalArgumentException("Money amount cannot be negative: " + cents);
        }
    }

    public static Money ofCents(long cents) {
        return cents == 0L ? ZERO : new Money(cents);
    }

    public Money plus(Money other) {
        Objects.requireNonNull(other, "Money operand cannot be null");
        return ofCents(Math.addExact(this.cents, other.cents));
    }

    public Money minus(Money other) {
        Objects.requireNonNull(other, "Money operand cannot be null");
        if (other.cents > this.cents) {
            throw new IllegalArgumentException(
                    "Resulting money amount cannot be negative: " + this.cents + " - " + other.cents);
        }
        return ofCents(this.cents - other.cents);
    }

    public boolean isAtLeast(Money threshold) {
        Objects.requireNonNull(threshold, "Threshold cannot be null");
        return this.cents >= threshold.cents;
    }

    public boolean isPositive() {
        return this.cents > 0L;
    }

    public String formatEur() {
        long euros = cents / 100L;
        long remainder = cents % 100L;
        return String.format(Locale.ROOT, "%d.%02d EUR", euros, remainder);
    }
}
