package com.boardvault.domain.policy.event;

import com.boardvault.domain.model.value.InventoryCode;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Публикува се, когато повредено копие се върне успешно от сервиз.
 */
public record CopyRepairedEvent(
        UUID gameId,
        UUID copyId,
        InventoryCode inventoryCode,
        Instant occurredAt
) implements DomainEvent {

    public CopyRepairedEvent {
        Objects.requireNonNull(gameId, "Game id cannot be null");
        Objects.requireNonNull(copyId, "Copy id cannot be null");
        Objects.requireNonNull(inventoryCode, "Inventory code cannot be null");
        Objects.requireNonNull(occurredAt, "Occurred timestamp cannot be null");
    }

    @Override
    public String eventType() {
        return "COPY_REPAIRED";
    }

    @Override
    public UUID entityId() {
        return copyId;
    }

    @Override
    public String description() {
        return "Copy " + inventoryCode.value() + " returned from repair";
    }
}
