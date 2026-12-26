package com.boardvault.domain.policy.event;

import com.boardvault.domain.model.value.Money;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Публикува се при успешно плащане на глоба от член на клуба.
 */
public record FinePaidEvent(
        UUID memberId,
        Money amountPaid,
        Money remainingBalance,
        Instant occurredAt
) implements DomainEvent {

    public FinePaidEvent {
        Objects.requireNonNull(memberId, "Member id cannot be null");
        Objects.requireNonNull(amountPaid, "Amount paid cannot be null");
        Objects.requireNonNull(remainingBalance, "Remaining balance cannot be null");
        Objects.requireNonNull(occurredAt, "Occurred timestamp cannot be null");
    }

    @Override
    public String eventType() {
        return "FINE_PAID";
    }

    @Override
    public UUID entityId() {
        return memberId;
    }

    @Override
    public String description() {
        return "Member " + memberId + " paid " + amountPaid.formatEur()
                + " (remaining=" + remainingBalance.formatEur() + ")";
    }
}
