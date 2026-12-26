package com.boardvault.domain.policy.event;

import java.time.Instant;
import java.util.UUID;

/**
 * Базов интерфейс за всички домейн събития, разпращани от {@link DomainEventPublisher}.
 */
public sealed interface DomainEvent permits
        CopyBorrowedEvent,
        CopyReturnedEvent,
        CopyRepairedEvent,
        FinePaidEvent,
        WaitlistReservedEvent {

    String eventType();

    UUID entityId();

    Instant occurredAt();

    String description();
}
