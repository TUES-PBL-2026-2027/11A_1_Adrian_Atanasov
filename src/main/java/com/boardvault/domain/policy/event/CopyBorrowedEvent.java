package com.boardvault.domain.policy.event;

import com.boardvault.domain.model.value.InventoryCode;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Публикува се при успешно заемане на физическо копие.
 */
public record CopyBorrowedEvent(
        UUID loanId,
        UUID copyId,
        UUID memberId,
        InventoryCode inventoryCode,
        Instant dueAt,
        Instant occurredAt
) implements DomainEvent {

    public CopyBorrowedEvent {
        Objects.requireNonNull(loanId, "Loan id cannot be null");
        Objects.requireNonNull(copyId, "Copy id cannot be null");
        Objects.requireNonNull(memberId, "Member id cannot be null");
        Objects.requireNonNull(inventoryCode, "Inventory code cannot be null");
        Objects.requireNonNull(dueAt, "Due timestamp cannot be null");
        Objects.requireNonNull(occurredAt, "Occurred timestamp cannot be null");
    }

    @Override
    public String eventType() {
        return "COPY_BORROWED";
    }

    @Override
    public UUID entityId() {
        return loanId;
    }

    @Override
    public String description() {
        return "Member " + memberId + " borrowed " + inventoryCode.value() + " until " + dueAt;
    }
}
