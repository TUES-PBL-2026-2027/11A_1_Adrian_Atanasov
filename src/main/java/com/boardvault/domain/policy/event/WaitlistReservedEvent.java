package com.boardvault.domain.policy.event;

import com.boardvault.domain.model.value.InventoryCode;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Публикува се, когато освободено копие бъде автоматично запазено за чакащ член от опашката.
 */
public record WaitlistReservedEvent(
        UUID copyId,
        UUID gameId,
        UUID memberId,
        InventoryCode inventoryCode,
        Instant reservedUntil,
        Instant occurredAt
) implements DomainEvent {

    public WaitlistReservedEvent {
        Objects.requireNonNull(copyId, "Copy id cannot be null");
        Objects.requireNonNull(gameId, "Game id cannot be null");
        Objects.requireNonNull(memberId, "Member id cannot be null");
        Objects.requireNonNull(inventoryCode, "Inventory code cannot be null");
        Objects.requireNonNull(reservedUntil, "Reserved until timestamp cannot be null");
        Objects.requireNonNull(occurredAt, "Occurred timestamp cannot be null");
    }

    @Override
    public String eventType() {
        return "WAITLIST_RESERVED";
    }

    @Override
    public UUID entityId() {
        return copyId;
    }

    @Override
    public String description() {
        return "Copy " + inventoryCode.value() + " reserved for member " + memberId + " until " + reservedUntil;
    }
}
