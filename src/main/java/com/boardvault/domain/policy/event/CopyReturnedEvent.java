package com.boardvault.domain.policy.event;

import com.boardvault.domain.model.value.InventoryCode;
import com.boardvault.domain.model.value.Money;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Публикува се при връщане на заето копие. Слушателите могат да запазят играта за опашката
 * и да запишат одит събитие, без LoanService да познава конкретните им имплементации.
 */
public record CopyReturnedEvent(
        UUID loanId,
        UUID gameId,
        UUID copyId,
        UUID memberId,
        InventoryCode inventoryCode,
        boolean damaged,
        Money fineCharged,
        Instant occurredAt
) implements DomainEvent {

    public CopyReturnedEvent {
        Objects.requireNonNull(loanId, "Loan id cannot be null");
        Objects.requireNonNull(gameId, "Game id cannot be null");
        Objects.requireNonNull(copyId, "Copy id cannot be null");
        Objects.requireNonNull(memberId, "Member id cannot be null");
        Objects.requireNonNull(inventoryCode, "Inventory code cannot be null");
        Objects.requireNonNull(fineCharged, "Fine charged cannot be null");
        Objects.requireNonNull(occurredAt, "Occurred timestamp cannot be null");
    }

    @Override
    public String eventType() {
        return "COPY_RETURNED";
    }

    @Override
    public UUID entityId() {
        return loanId;
    }

    @Override
    public String description() {
        return "Copy " + inventoryCode.value() + " returned by " + memberId
                + " (damaged=" + damaged + ", fine=" + fineCharged.formatEur() + ")";
    }
}
