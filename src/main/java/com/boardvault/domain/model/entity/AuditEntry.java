package com.boardvault.domain.model.entity;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Неизменяем запис за одит дневника на клуба.
 */
public record AuditEntry(String eventType, UUID entityId, String details, Instant occurredAt) {

    private static final int MAX_EVENT_TYPE_LENGTH = 60;

    public AuditEntry {
        Objects.requireNonNull(eventType, "Event type cannot be null");
        eventType = eventType.trim();
        if (eventType.isEmpty() || eventType.length() > MAX_EVENT_TYPE_LENGTH) {
            throw new IllegalArgumentException(
                    "Event type must be between 1 and " + MAX_EVENT_TYPE_LENGTH + " characters");
        }
        Objects.requireNonNull(entityId, "Entity id cannot be null");
        Objects.requireNonNull(details, "Details cannot be null");
        details = details.trim();
        if (details.isEmpty()) {
            throw new IllegalArgumentException("Details cannot be empty");
        }
        Objects.requireNonNull(occurredAt, "Occurred timestamp cannot be null");
    }
}
